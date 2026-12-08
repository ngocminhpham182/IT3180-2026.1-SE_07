package com.example.bluemoon.service;

import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.dto.UtilityChargeBatchRequest;
import com.example.bluemoon.exception.ApiBusinessException;
import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.exception.HouseholdInactiveException;
import com.example.bluemoon.exception.PeriodClosedException;
import com.example.bluemoon.exception.PeriodNotOpenException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.exception.UtilityChargeLockedException;
import com.example.bluemoon.exception.UtilityRateNotConfiguredException;
import com.example.bluemoon.exception.VersionConflictException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.UtilityInputMode;
import com.example.bluemoon.model.enums.UtilityServiceType;
import com.example.bluemoon.support.Db;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * US-29: nhập khoản thu hộ (điện, nước, internet, gửi xe) theo kỳ và cộng ngay vào phần thu của hộ.
 * <p>
 * Mỗi khoản thu hộ có số tiền lớn hơn 0 gắn với đúng một dòng {@code receivable} của chính hộ đó,
 * được tạo/cập nhật trong cùng transaction lưu (AC1, AC4). Nhờ vậy các chức năng công nợ, mã QR,
 * thông báo phí và nhắc nợ đã có tự động bao gồm khoản thu hộ.
 */
@Service
@RequiredArgsConstructor
public class UtilityChargeService {

    static final String HEAD_NAME_SQL = """
            (SELECT MAX(hr.full_name) FROM resident hr
              WHERE hr.household_id = h.id AND hr.is_head = TRUE AND hr.deleted_at IS NULL)""";

    private final Db db;
    private final UtilityRateService utilityRateService;
    private final ObjectMapper objectMapper;

    // =====================================================================
    // Đọc dữ liệu
    // =====================================================================

    /** Bảng nhập liệu của kỳ: mọi hộ ACTIVE, kể cả hộ chưa nhập. Xem được ở mọi trạng thái kỳ. */
    @Transactional(readOnly = true)
    public Map<String, Object> list(
            Long periodId,
            UtilityServiceType serviceType,
            String entryStatus,
            Integer floor,
            String keyword,
            Integer page,
            Integer size
    ) {
        if (serviceType == null) {
            throw new AppValidationException(Map.of("serviceType", "Vui lòng chọn loại dịch vụ"));
        }
        String entry = entryStatus == null || entryStatus.isBlank() ? "ALL" : entryStatus.trim().toUpperCase();
        if (!Set.of("ALL", "ENTERED", "NOT_ENTERED").contains(entry)) {
            throw new AppValidationException(Map.of("entryStatus", "Giá trị không hợp lệ"));
        }

        Map<String, Object> period = loadPeriod(periodId, false);
        Map<String, Object> rate = utilityRateService.find(serviceType)
                .orElseThrow(() -> notConfigured(serviceType));

        Map<String, Object> params = new LinkedHashMap<>();
        params.put("periodId", periodId);
        params.put("serviceType", serviceType.name());
        params.put("periodStart", period.get("startDate"));

        StringBuilder sql = new StringBuilder("""
                SELECT uc.id AS "chargeId",
                       h.id AS "householdId",
                       h.household_code AS "householdCode",
                       h.apartment_no AS "apartmentNo",
                       h.floor AS "floor",
                       %s AS "headFullName",
                       CASE WHEN uc.id IS NULL THEN 'NOT_ENTERED' ELSE 'ENTERED' END AS "entryStatus",
                       uc.previous_index AS "previousIndex",
                       uc.current_index AS "currentIndex",
                       %s AS "suggestedPreviousIndex",
                       uc.quantity AS "quantity",
                       uc.amount AS "amount",
                       uc.provider_reference AS "providerReference",
                       uc.receivable_id AS "receivableId",
                       COALESCE(rv.paid_amount, 0) AS "paidAmount",
                       CASE WHEN COALESCE(rv.paid_amount, 0) > 0 THEN TRUE ELSE FALSE END AS "locked",
                       uc.note AS "note",
                       uc.version AS "version",
                       uc.updated_at AS "updatedAt"
                FROM household h
                LEFT JOIN utility_charge uc
                       ON uc.household_id = h.id
                      AND uc.billing_period_id = :periodId
                      AND uc.service_type = :serviceType
                LEFT JOIN receivable rv ON rv.id = uc.receivable_id
                WHERE h.status = 'ACTIVE' AND h.deleted_at IS NULL
                """.formatted(HEAD_NAME_SQL, suggestedIndexSql()));

        if ("ENTERED".equals(entry)) {
            sql.append(" AND uc.id IS NOT NULL");
        } else if ("NOT_ENTERED".equals(entry)) {
            sql.append(" AND uc.id IS NULL");
        }
        if (floor != null) {
            sql.append(" AND h.floor = :floor");
            params.put("floor", floor);
        }
        if (Db.hasText(keyword)) {
            sql.append(" AND (LOWER(h.household_code) LIKE :kw OR LOWER(h.apartment_no) LIKE :kw")
                    .append(" OR LOWER(COALESCE(").append(HEAD_NAME_SQL).append(", '')) LIKE :kw)");
            params.put("kw", Db.like(keyword));
        }

        PageResponse<Map<String, Object>> charges =
                db.page(sql.toString(), "h.household_code, h.id", params, page, size);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("billingPeriodId", periodId);
        data.put("billingPeriodCode", period.get("code"));
        data.put("billingPeriodStatus", period.get("status"));
        data.put("editable", "OPEN".equals(period.get("status")));
        data.put("serviceType", serviceType.name());
        data.put("inputMode", rate.get("inputMode"));
        data.put("charges", charges);
        return data;
    }

    /** Tổng hợp nhập liệu và thu tiền thu hộ trong kỳ để đối soát với nhà cung cấp. */
    @Transactional(readOnly = true)
    public Map<String, Object> summary(Long periodId) {
        Map<String, Object> period = loadPeriod(periodId, false);
        long activeHouseholds = db.count(
                "SELECT COUNT(*) FROM household h WHERE h.status = 'ACTIVE' AND h.deleted_at IS NULL",
                Map.of()
        );

        List<Map<String, Object>> services = db.list("""
                SELECT ur.service_type AS "serviceType",
                       ur.provider_name AS "providerName",
                       COUNT(uc.id) AS "enteredCount",
                       COALESCE(SUM(uc.amount), 0) AS "totalAmount",
                       COALESCE(SUM(rv.paid_amount), 0) AS "totalPaid"
                FROM utility_rate ur
                LEFT JOIN utility_charge uc
                       ON uc.service_type = ur.service_type AND uc.billing_period_id = :periodId
                      AND uc.household_id IN (SELECT h.id FROM household h
                                               WHERE h.status = 'ACTIVE' AND h.deleted_at IS NULL)
                LEFT JOIN receivable rv ON rv.id = uc.receivable_id
                WHERE ur.is_active = TRUE
                GROUP BY ur.id, ur.service_type, ur.provider_name
                ORDER BY ur.id
                """, Map.of("periodId", periodId));

        for (Map<String, Object> service : services) {
            long entered = Db.longValue(service.get("enteredCount"));
            BigDecimal total = Db.vnd(service.get("totalAmount"));
            BigDecimal paid = Db.vnd(service.get("totalPaid"));
            service.put("notEnteredCount", Math.max(activeHouseholds - entered, 0));
            service.put("totalAmount", total);
            service.put("totalPaid", paid);
            service.put("totalOutstanding", total.subtract(paid).max(BigDecimal.ZERO));
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("billingPeriodId", periodId);
        data.put("billingPeriodCode", period.get("code"));
        data.put("billingPeriodStatus", period.get("status"));
        data.put("totalActiveHouseholds", activeHouseholds);
        data.put("services", services);
        return data;
    }

    // =====================================================================
    // Lưu theo lô (AC1, AC2, AC3, AC4)
    // =====================================================================

    /** Toàn bộ lô chạy trong một transaction: một item lỗi thì không lưu item nào. */
    @Transactional
    public Map<String, Object> saveBatch(Long periodId, UtilityChargeBatchRequest request, AppUser currentUser) {
        Context ctx = openContext(periodId, request.serviceType(), currentUser);

        List<UtilityChargeBatchRequest.Item> items = request.items();
        Map<String, String> errors = new LinkedHashMap<>();
        Set<Long> seen = new HashSet<>();
        List<Computed> computed = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {
            UtilityChargeBatchRequest.Item item = items.get(i);
            String prefix = "items[" + i + "].";
            if (item == null || item.householdId() == null) {
                errors.put(prefix + "householdId", "Vui lòng chọn hộ gia đình");
                continue;
            }
            if (!seen.add(item.householdId())) {
                errors.put(prefix + "householdId", "Hộ gia đình bị trùng trong danh sách");
                continue;
            }
            Computed result = compute(ctx, item, prefix, errors, true);
            if (result != null) {
                computed.add(result);
            }
        }
        if (!errors.isEmpty()) {
            throw new AppValidationException(errors);
        }

        List<Map<String, Object>> saved = new ArrayList<>();
        for (Computed c : computed) {
            saved.add(persist(ctx, c));
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("billingPeriodId", periodId);
        data.put("billingPeriodCode", ctx.period.get("code"));
        data.put("serviceType", request.serviceType().name());
        data.put("savedCount", saved.size());
        data.put("items", saved);
        return data;
    }

    @Transactional
    public void delete(Long periodId, Long chargeId) {
        Map<String, Object> period = loadPeriod(periodId, true);
        requireOpen(period);

        Map<String, Object> charge = db.one("""
                SELECT uc.id AS "id", uc.receivable_id AS "receivableId",
                       COALESCE(rv.paid_amount, 0) AS "paidAmount"
                FROM utility_charge uc
                LEFT JOIN receivable rv ON rv.id = uc.receivable_id
                WHERE uc.id = :id AND uc.billing_period_id = :periodId
                """, Map.of("id", chargeId, "periodId", periodId)
        ).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khoản thu hộ"));

        if (Db.decimal(charge.get("paidAmount")).signum() > 0) {
            throw locked(chargeId, charge.get("receivableId"), charge.get("paidAmount"));
        }
        db.update("DELETE FROM utility_charge WHERE id = :id", Map.of("id", chargeId));
        if (charge.get("receivableId") != null) {
            db.update("DELETE FROM receivable WHERE id = :id", Map.of("id", charge.get("receivableId")));
        }
    }

    // =====================================================================
    // Dùng chung với import Excel
    // =====================================================================

    /** Ngữ cảnh của một lần lưu: kỳ thu đã khóa và đang mở, cấu hình dịch vụ đang hiệu lực. */
    Context openContext(Long periodId, UtilityServiceType serviceType, AppUser currentUser) {
        Map<String, Object> period = loadPeriod(periodId, true);
        requireOpen(period);
        Map<String, Object> rate = utilityRateService.find(serviceType)
                .filter(r -> Boolean.TRUE.equals(r.get("isActive")))
                .orElseThrow(() -> notConfigured(serviceType));
        return new Context(period, rate, serviceType, currentUser);
    }

    /**
     * Kiểm tra và tính tiền một dòng. Lỗi dữ liệu nhập được ghi vào {@code errors} theo khóa
     * {@code prefix + field}; lỗi nghiệp vụ (hộ ngừng hoạt động, lệch phiên bản, đã thanh toán)
     * được ném ra dưới dạng exception.
     *
     * @param requireVersion {@code true} với API lưu theo lô (bắt buộc expectedVersion khi đã tồn tại)
     * @return kết quả tính toán, hoặc {@code null} nếu dòng có lỗi dữ liệu
     */
    Computed compute(
            Context ctx,
            UtilityChargeBatchRequest.Item item,
            String prefix,
            Map<String, String> errors,
            boolean requireVersion
    ) {
        int errorsBefore = errors.size();

        Map<String, Object> household = db.one("""
                SELECT h.id AS "id", h.household_code AS "householdCode", h.status AS "status"
                FROM household h
                WHERE h.id = :id AND h.deleted_at IS NULL
                """, Map.of("id", item.householdId())).orElse(null);
        if (household == null) {
            errors.put(prefix + "householdId", "Hộ gia đình không tồn tại");
            return null;
        }
        if (!"ACTIVE".equals(household.get("status"))) {
            throw new HouseholdInactiveException(item.householdId());
        }

        Map<String, Object> existing = db.one("""
                SELECT id AS "id", version AS "version", amount AS "amount", receivable_id AS "receivableId"
                FROM utility_charge
                WHERE billing_period_id = :periodId AND household_id = :householdId AND service_type = :serviceType
                """, Map.of(
                "periodId", ctx.period.get("id"),
                "householdId", item.householdId(),
                "serviceType", ctx.serviceType.name()
        )).orElse(null);

        if (existing != null && requireVersion) {
            long currentVersion = Db.longValue(existing.get("version"));
            if (item.expectedVersion() == null) {
                errors.put(prefix + "expectedVersion", "Khoản thu hộ đã tồn tại, cần gửi kèm phiên bản hiện tại");
            } else if (item.expectedVersion() != currentVersion) {
                Map<String, Object> details = new LinkedHashMap<>();
                details.put("chargeId", existing.get("id"));
                details.put("currentVersion", currentVersion);
                details.put("expectedVersion", item.expectedVersion());
                throw new VersionConflictException(
                        "Khoản thu hộ của hộ " + household.get("householdCode") + " vừa được người khác cập nhật",
                        details
                );
            }
        }

        if (item.providerReference() != null && item.providerReference().length() > 100) {
            errors.put(prefix + "providerReference", "Số thông báo tối đa 100 ký tự");
        }
        if (item.note() != null && item.note().length() > 500) {
            errors.put(prefix + "note", "Ghi chú tối đa 500 ký tự");
        }

        UtilityInputMode mode = UtilityInputMode.valueOf((String) ctx.rate.get("inputMode"));
        Computed c = new Computed();
        c.householdId = item.householdId();
        c.householdCode = (String) household.get("householdCode");
        c.existing = existing;
        c.inputMode = mode;
        c.providerReference = blankToNull(item.providerReference());
        c.note = blankToNull(item.note());
        c.vatAmount = BigDecimal.ZERO;

        switch (mode) {
            case FIXED_AMOUNT -> {
                BigDecimal amount = number(item.amount(), prefix + "amount", "Số tiền", true, errors);
                if (amount != null) {
                    c.subtotal = amount.setScale(0, RoundingMode.HALF_UP);
                    c.unitPriceApplied = c.subtotal;
                }
            }
            case METER_READING -> computeMeterReading(ctx, item, prefix, errors, c);
            case QUANTITY -> {
                BigDecimal quantity = number(item.quantity(), prefix + "quantity", "Số lượng", true, errors);
                if (quantity != null) {
                    if (quantity.stripTrailingZeros().scale() > 0) {
                        errors.put(prefix + "quantity", "Số lượng phải là số nguyên");
                    } else {
                        BigDecimal unitPrice = Db.decimal(ctx.rate.get("unitPrice"));
                        c.quantity = quantity;
                        c.unitPriceApplied = unitPrice;
                        c.subtotal = quantity.multiply(unitPrice).setScale(0, RoundingMode.HALF_UP);
                        c.vatAmount = vat(c.subtotal, ctx.rate);
                    }
                }
            }
        }

        if (errors.size() > errorsBefore) {
            return null;
        }
        c.amount = c.subtotal.add(c.vatAmount);
        return c;
    }

    private void computeMeterReading(
            Context ctx,
            UtilityChargeBatchRequest.Item item,
            String prefix,
            Map<String, String> errors,
            Computed c
    ) {
        BigDecimal current = number(item.currentIndex(), prefix + "currentIndex", "Chỉ số mới", true, errors);
        BigDecimal previous = number(item.previousIndex(), prefix + "previousIndex", "Chỉ số cũ", false, errors);
        BigDecimal suggested = suggestedPreviousIndex(ctx, item.householdId());

        if (previous == null && !errors.containsKey(prefix + "previousIndex")) {
            if (suggested == null) {
                errors.put(prefix + "previousIndex", "Hộ nhập chỉ số lần đầu, vui lòng nhập chỉ số cũ");
            } else {
                previous = suggested;
            }
        } else if (previous != null && suggested != null
                && previous.compareTo(suggested) != 0 && blankToNull(item.note()) == null) {
            errors.put(prefix + "note", "Chỉ số cũ khác chỉ số kỳ trước ("
                    + suggested.toPlainString() + "), vui lòng ghi chú lý do");
        }
        if (current == null || previous == null) {
            return;
        }
        if (current.compareTo(previous) < 0) {
            errors.put(prefix + "currentIndex", "Chỉ số mới (" + current.toPlainString()
                    + ") không được nhỏ hơn chỉ số cũ (" + previous.toPlainString() + ")");
            return;
        }

        c.previousIndex = previous;
        c.currentIndex = current;
        c.quantity = current.subtract(previous);
        if ("TIERED".equals(ctx.rate.get("pricingModel"))) {
            c.subtotal = tieredAmount(c.quantity, tiersOf(ctx.rate));
            c.unitPriceApplied = BigDecimal.ZERO;
        } else {
            BigDecimal unitPrice = Db.decimal(ctx.rate.get("unitPrice"));
            c.subtotal = c.quantity.multiply(unitPrice).setScale(0, RoundingMode.HALF_UP);
            c.unitPriceApplied = unitPrice;
        }
        c.vatAmount = vat(c.subtotal, ctx.rate);
    }

    /** Lưu khoản thu hộ và đồng bộ dòng phải thu của chính hộ đó theo bảng quy tắc của contract. */
    Map<String, Object> persist(Context ctx, Computed c) {
        Instant now = Instant.now();
        Long periodId = Db.longValue(ctx.period.get("id"));
        Long feeCategoryId = Db.longValue(ctx.rate.get("feeCategoryId"));

        // Dòng phải thu của (hộ, danh mục phí thu hộ, kỳ) - duy nhất theo uq_receivable_period.
        Map<String, Object> receivable = db.one("""
                SELECT id AS "id", amount_due AS "amountDue", COALESCE(paid_amount, 0) AS "paidAmount"
                FROM receivable
                WHERE household_id = :householdId AND fee_category_id = :feeCategoryId
                  AND billing_period_id = :periodId
                FOR UPDATE
                """, Map.of("householdId", c.householdId, "feeCategoryId", feeCategoryId, "periodId", periodId)
        ).orElse(null);

        Long receivableId = receivable == null ? null : Db.longValue(receivable.get("id"));
        String action;

        if (receivable == null) {
            if (c.amount.signum() > 0) {
                receivableId = insertReceivable(ctx, c, feeCategoryId, periodId, now);
                action = "CREATED";
            } else {
                action = "NONE";
            }
        } else {
            BigDecimal paid = Db.decimal(receivable.get("paidAmount"));
            BigDecimal currentDue = Db.decimal(receivable.get("amountDue"));
            if (paid.signum() > 0) {
                if (currentDue.compareTo(c.amount) != 0) {
                    throw locked(c.existing == null ? null : c.existing.get("id"), receivableId, paid);
                }
                action = "NONE";
            } else if (c.amount.signum() > 0) {
                Map<String, Object> params = new LinkedHashMap<>();
                params.put("id", receivableId);
                params.put("amountDue", c.amount);
                params.put("quantity", c.quantity);
                params.put("unitPrice", c.unitPriceApplied);
                params.put("description", describe(ctx, c));
                db.update("""
                        UPDATE receivable
                        SET amount_due = :amountDue, quantity = :quantity, unit_price_applied = :unitPrice,
                            description = :description, version = version + 1
                        WHERE id = :id
                        """, params);
                action = "UPDATED";
            } else {
                if (c.existing != null) {
                    db.update("UPDATE utility_charge SET receivable_id = NULL WHERE id = :id",
                            Map.of("id", c.existing.get("id")));
                }
                db.update("DELETE FROM receivable WHERE id = :id", Map.of("id", receivableId));
                receivableId = null;
                action = "REMOVED";
            }
        }

        Map<String, Object> params = new LinkedHashMap<>();
        params.put("periodId", periodId);
        params.put("householdId", c.householdId);
        params.put("serviceType", ctx.serviceType.name());
        params.put("inputMode", c.inputMode.name());
        params.put("previousIndex", c.previousIndex);
        params.put("currentIndex", c.currentIndex);
        params.put("quantity", c.quantity);
        params.put("subtotal", c.subtotal);
        params.put("vatAmount", c.vatAmount);
        params.put("amount", c.amount);
        params.put("providerReference", c.providerReference);
        params.put("snapshot", snapshot(ctx));
        params.put("receivableId", receivableId);
        params.put("note", c.note);
        params.put("userId", ctx.currentUser.getId());
        params.put("now", now);

        long chargeId;
        long version;
        if (c.existing == null) {
            chargeId = db.insert("""
                    INSERT INTO utility_charge (billing_period_id, household_id, service_type, input_mode,
                        previous_index, current_index, quantity, subtotal, vat_amount, amount,
                        provider_reference, pricing_snapshot, receivable_id, note, version,
                        created_by, updated_by, created_at, updated_at)
                    VALUES (:periodId, :householdId, :serviceType, :inputMode,
                        :previousIndex, :currentIndex, :quantity, :subtotal, :vatAmount, :amount,
                        :providerReference, %s, :receivableId, :note, 0,
                        :userId, :userId, :now, :now)
                    """.formatted(db.json("snapshot")), params);
            version = 0;
        } else {
            chargeId = Db.longValue(c.existing.get("id"));
            version = Db.longValue(c.existing.get("version")) + 1;
            params.put("id", chargeId);
            db.update("""
                    UPDATE utility_charge
                    SET input_mode = :inputMode, previous_index = :previousIndex, current_index = :currentIndex,
                        quantity = :quantity, subtotal = :subtotal, vat_amount = :vatAmount, amount = :amount,
                        provider_reference = :providerReference, pricing_snapshot = %s,
                        receivable_id = :receivableId, note = :note, version = version + 1,
                        updated_by = :userId, updated_at = :now
                    WHERE id = :id
                    """.formatted(db.json("snapshot")), params);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("chargeId", chargeId);
        result.put("householdId", c.householdId);
        result.put("householdCode", c.householdCode);
        result.put("amount", c.amount);
        result.put("receivableId", receivableId);
        result.put("receivableAction", action);
        result.put("version", version);
        return result;
    }

    private Long insertReceivable(Context ctx, Computed c, Long feeCategoryId, Long periodId, Instant now) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("householdId", c.householdId);
        params.put("feeCategoryId", feeCategoryId);
        params.put("periodId", periodId);
        params.put("quantity", c.quantity);
        params.put("unitPrice", c.unitPriceApplied);
        params.put("amountDue", c.amount);
        params.put("dueDate", dueDate(ctx));
        params.put("description", describe(ctx, c));
        params.put("createdBy", ctx.currentUser.getId());
        params.put("createdAt", now);
        return db.insert("""
                INSERT INTO receivable (household_id, fee_category_id, billing_period_id, quantity,
                    unit_price_applied, amount_due, due_date, description, created_by, created_at,
                    version, paid_amount, payment_status)
                VALUES (:householdId, :feeCategoryId, :periodId, :quantity,
                    :unitPrice, :amountDue, :dueDate, :description, :createdBy, :createdAt,
                    0, 0, 'UNPAID')
                """, params);
    }

    /** Hạn nộp của khoản thu hộ: ngày đến hạn của danh mục phí trong tháng của kỳ (như các khoản khác). */
    private LocalDate dueDate(Context ctx) {
        LocalDate start = (LocalDate) ctx.period.get("startDate");
        Object dueDay = ctx.rate.get("feeDueDay");
        if (dueDay == null) {
            return (LocalDate) ctx.period.get("endDate");
        }
        int day = Math.min(((Number) dueDay).intValue(), start.lengthOfMonth());
        return start.withDayOfMonth(day);
    }

    private String describe(Context ctx, Computed c) {
        StringBuilder text = new StringBuilder("Thu hộ");
        if (ctx.rate.get("providerName") != null) {
            text.append(" ").append(ctx.rate.get("providerName"));
        }
        if (c.providerReference != null) {
            text.append(" - TB ").append(c.providerReference);
        }
        if (c.inputMode == UtilityInputMode.METER_READING) {
            text.append(" - chỉ số ").append(c.previousIndex.toPlainString())
                    .append(" → ").append(c.currentIndex.toPlainString());
        }
        return text.toString();
    }

    /** Cấu hình giá tại thời điểm lưu, để đổi cấu hình về sau không làm sai khoản đã nhập. */
    private String snapshot(Context ctx) {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        for (String key : List.of("inputMode", "pricingModel", "unitPrice", "unitLabel", "vatRate", "tiers")) {
            snapshot.put(key, ctx.rate.get(key));
        }
        return objectMapper.writeValueAsString(snapshot);
    }

    // =====================================================================
    // Tính tiền
    // =====================================================================

    /** Tiền theo bậc thang: mỗi bậc tính trên phần tiêu thụ nằm trong khoảng [fromUnit, toUnit). */
    static BigDecimal tieredAmount(BigDecimal quantity, List<Map<String, Object>> tiers) {
        BigDecimal total = BigDecimal.ZERO;
        for (Map<String, Object> tier : tiers) {
            BigDecimal from = Db.decimal(tier.get("fromUnit"));
            if (quantity.compareTo(from) <= 0) {
                break;
            }
            BigDecimal upper = tier.get("toUnit") == null
                    ? quantity
                    : quantity.min(Db.decimal(tier.get("toUnit")));
            total = total.add(upper.subtract(from).multiply(Db.decimal(tier.get("unitPrice"))));
        }
        return total.setScale(0, RoundingMode.HALF_UP);
    }

    private static BigDecimal vat(BigDecimal subtotal, Map<String, Object> rate) {
        return subtotal.multiply(Db.decimal(rate.get("vatRate")))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> tiersOf(Map<String, Object> rate) {
        Object tiers = rate.get("tiers");
        return tiers == null ? List.of() : (List<Map<String, Object>>) tiers;
    }

    /** Chỉ số mới gần nhất cùng loại dịch vụ của hộ ở các kỳ trước. */
    BigDecimal suggestedPreviousIndex(Context ctx, Long householdId) {
        return db.one("""
                SELECT uc2.current_index AS "value"
                FROM utility_charge uc2
                JOIN billing_period bp2 ON bp2.id = uc2.billing_period_id
                WHERE uc2.household_id = :householdId AND uc2.service_type = :serviceType
                  AND bp2.start_date < :periodStart AND uc2.current_index IS NOT NULL
                ORDER BY bp2.start_date DESC
                LIMIT 1
                """, Map.of(
                "householdId", householdId,
                "serviceType", ctx.serviceType.name(),
                "periodStart", ctx.period.get("startDate")
        )).map(row -> Db.decimal(row.get("value"))).orElse(null);
    }

    private static String suggestedIndexSql() {
        return """
                (SELECT uc2.current_index
                   FROM utility_charge uc2
                   JOIN billing_period bp2 ON bp2.id = uc2.billing_period_id
                  WHERE uc2.household_id = h.id AND uc2.service_type = :serviceType
                    AND bp2.start_date < :periodStart AND uc2.current_index IS NOT NULL
                  ORDER BY bp2.start_date DESC
                  LIMIT 1)""";
    }

    /**
     * Đọc một giá trị số do người dùng nhập (AC2): chấp nhận số hoặc chuỗi số; từ chối ký tự và số âm.
     */
    static BigDecimal number(Object raw, String key, String label, boolean required, Map<String, String> errors) {
        if (raw == null || (raw instanceof String s && s.isBlank())) {
            if (required) {
                errors.put(key, "Vui lòng nhập " + label.toLowerCase());
            }
            return null;
        }
        BigDecimal value;
        try {
            if (raw instanceof Number || raw instanceof String) {
                value = new BigDecimal(raw.toString().trim());
            } else {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            errors.put(key, label + " phải là số");
            return null;
        }
        if (value.signum() < 0) {
            errors.put(key, label + " không được âm");
            return null;
        }
        if (value.precision() - value.scale() > 10) {
            errors.put(key, label + " quá lớn");
            return null;
        }
        return value;
    }

    // =====================================================================
    // Kỳ thu
    // =====================================================================

    Map<String, Object> loadPeriod(Long periodId, boolean forUpdate) {
        return db.one("""
                SELECT id AS "id", code AS "code", name AS "name", status AS "status",
                       start_date AS "startDate", end_date AS "endDate", closed_at AS "closedAt"
                FROM billing_period
                WHERE id = :id
                """ + (forUpdate ? " FOR UPDATE" : ""), Map.of("id", periodId)
        ).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kỳ thu"));
    }

    /** AC3: chỉ nhập khi kỳ đang mở; báo rõ trạng thái hiện tại của kỳ. */
    void requireOpen(Map<String, Object> period) {
        String status = (String) period.get("status");
        if ("OPEN".equals(status)) {
            return;
        }
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("billingPeriodId", period.get("id"));
        details.put("status", status);
        if ("CLOSED".equals(status)) {
            details.put("closedAt", period.get("closedAt"));
            throw new PeriodClosedException("Kỳ thu đã đóng, không thể nhập khoản thu hộ", details);
        }
        throw new PeriodNotOpenException("Kỳ thu chưa mở, không thể nhập khoản thu hộ", details);
    }

    private static UtilityRateNotConfiguredException notConfigured(UtilityServiceType serviceType) {
        return new UtilityRateNotConfiguredException(
                "Chưa cấu hình dịch vụ thu hộ này",
                Map.of("serviceType", serviceType.name())
        );
    }

    private static ApiBusinessException locked(Object chargeId, Object receivableId, Object paidAmount) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("chargeId", chargeId);
        details.put("receivableId", receivableId);
        details.put("paidAmount", Db.vnd(paidAmount));
        return new UtilityChargeLockedException(
                "Khoản thu hộ đã phát sinh thanh toán, không thể sửa hoặc xóa",
                details
        );
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    /** Ngữ cảnh lưu: kỳ thu, cấu hình dịch vụ và người thao tác. */
    record Context(
            Map<String, Object> period,
            Map<String, Object> rate,
            UtilityServiceType serviceType,
            AppUser currentUser
    ) {
    }

    /** Kết quả kiểm tra và tính tiền của một dòng nhập. */
    static final class Computed {
        Long householdId;
        String householdCode;
        Map<String, Object> existing;
        UtilityInputMode inputMode;
        BigDecimal previousIndex;
        BigDecimal currentIndex;
        BigDecimal quantity;
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal vatAmount = BigDecimal.ZERO;
        BigDecimal amount = BigDecimal.ZERO;
        BigDecimal unitPriceApplied = BigDecimal.ZERO;
        String providerReference;
        String note;
    }

    Optional<Map<String, Object>> findRate(UtilityServiceType serviceType) {
        return utilityRateService.find(serviceType);
    }
}
