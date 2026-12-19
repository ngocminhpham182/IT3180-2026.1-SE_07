package com.example.bluemoon.service;

import com.example.bluemoon.dto.CreateVehicleRequest;
import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.dto.VehicleReviewRequest;
import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.exception.DuplicateException;
import com.example.bluemoon.exception.ForbiddenException;
import com.example.bluemoon.exception.InvalidStatusTransitionException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.model.enums.NotificationPriority;
import com.example.bluemoon.model.enums.NotificationType;
import com.example.bluemoon.model.enums.VehicleStatus;
import com.example.bluemoon.model.enums.VehicleType;
import com.example.bluemoon.support.Db;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * US-30 (và danh mục phương tiện của US-28): đăng ký gửi xe.
 * <p>
 * Cư dân đăng ký xe cho hộ của mình, đăng ký ở trạng thái {@code PENDING} cho tới khi Ban quản
 * trị / Kế toán duyệt (AC4). Mức phí tháng lấy từ biểu phí gửi xe ở cấu hình thu hộ (US-29);
 * chỉ xe {@code ACTIVE} được tính vào tổng phí tháng của hộ.
 */
@Service
@RequiredArgsConstructor
public class VehicleService {

    private static final Map<VehicleStatus, Set<VehicleStatus>> TRANSITIONS = new EnumMap<>(Map.of(
            VehicleStatus.PENDING, EnumSet.of(VehicleStatus.ACTIVE, VehicleStatus.REJECTED, VehicleStatus.CANCELLED),
            VehicleStatus.ACTIVE, EnumSet.of(VehicleStatus.CANCELLED),
            VehicleStatus.REJECTED, EnumSet.noneOf(VehicleStatus.class),
            VehicleStatus.CANCELLED, EnumSet.noneOf(VehicleStatus.class)
    ));

    private static final Map<VehicleType, String> TYPE_LABELS = Map.of(
            VehicleType.MOTORBIKE, "xe máy",
            VehicleType.CAR, "ô tô",
            VehicleType.BICYCLE, "xe đạp"
    );

    private static final String SELECT_VEHICLE = """
            SELECT v.id AS "id", v.vehicle_type AS "vehicleType", v.license_plate AS "licensePlate",
                   v.brand AS "brand", v.color AS "color", v.note AS "note", v.parking_slot AS "parkingSlot",
                   v.status AS "status", v.review_note AS "reviewNote",
                   v.household_id AS "householdId", h.household_code AS "householdCode",
                   a.apartment_no AS "apartmentNo",
                   ru.full_name AS "requestedByName", vu.full_name AS "reviewedByName",
                   v.reviewed_at AS "reviewedAt", v.created_at AS "createdAt", v.updated_at AS "updatedAt"
            FROM vehicle v
            JOIN household h ON h.id = v.household_id
            LEFT JOIN apartment a ON a.id = h.apartment_id
            JOIN app_user ru ON ru.id = v.requested_by
            LEFT JOIN app_user vu ON vu.id = v.reviewed_by
            """;

    private final Db db;
    private final Clock clock;
    private final CurrentHouseholdResolver currentHouseholdResolver;
    private final NotificationService notificationService;

    public static boolean canTransition(VehicleStatus from, VehicleStatus to) {
        return TRANSITIONS.getOrDefault(from, Set.of()).contains(to);
    }

    /** Biển số lưu ở dạng chuẩn hóa (in hoa, bỏ khoảng trắng) để so trùng. */
    public static String normalizePlate(String raw) {
        return raw == null ? "" : raw.replaceAll("\\s+", "").toUpperCase();
    }

    // =====================================================================
    // Cư dân
    // =====================================================================

    /** US-30 AC1, AC3: phương tiện, chỗ để xe và mức phí của đúng hộ đang đăng nhập. */
    @Transactional(readOnly = true)
    public Map<String, Object> getMine(AppUser currentUser) {
        Household household = currentHouseholdResolver.resolve(currentUser);
        Map<VehicleType, BigDecimal> rates = rates();
        List<Map<String, Object>> vehicles = db.list(
                SELECT_VEHICLE + " WHERE v.household_id = :householdId ORDER BY v.created_at DESC, v.id DESC",
                Map.of("householdId", household.getId())
        ).stream().map(row -> toResponse(row, rates)).toList();

        BigDecimal total = BigDecimal.ZERO;
        for (Map<String, Object> vehicle : vehicles) {
            if (VehicleStatus.ACTIVE.name().equals(vehicle.get("status")) && vehicle.get("monthlyFee") != null) {
                total = total.add((BigDecimal) vehicle.get("monthlyFee"));
            }
        }

        Map<String, Object> ratesByType = new LinkedHashMap<>();
        for (VehicleType type : VehicleType.values()) {
            ratesByType.put(type.name(), rates.get(type));
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("householdId", household.getId());
        data.put("householdCode", household.getHouseholdCode());
        data.put("vehicles", vehicles);
        data.put("rates", ratesByType);
        data.put("monthlyFeeTotal", total);
        return data;
    }

    @Transactional
    public Map<String, Object> register(CreateVehicleRequest request, AppUser currentUser) {
        Household household = currentHouseholdResolver.resolve(currentUser);
        String plate = normalizePlate(request.licensePlate());
        VehicleType type = request.vehicleType();

        if (type != VehicleType.BICYCLE && plate.isEmpty()) {
            throw new AppValidationException(Map.of("licensePlate", "Vui lòng nhập biển số xe"));
        }
        if (!plate.isEmpty() && !plate.matches("[0-9A-ZĐ.\\-]{4,20}")) {
            throw new AppValidationException(
                    Map.of("licensePlate", "Biển số chỉ gồm chữ, số, dấu chấm và gạch nối (4 đến 20 ký tự)"));
        }
        // US-30 AC2: biển số đang chờ duyệt hoặc đang gửi thì không đăng ký lại được.
        if (!plate.isEmpty() && db.count("""
                SELECT COUNT(*) FROM vehicle
                WHERE license_plate = :plate AND status IN ('PENDING', 'ACTIVE')
                """, Map.of("plate", plate)) > 0) {
            throw new DuplicateException("licensePlate", "Biển số này đã được đăng ký gửi xe");
        }

        Instant now = Instant.now(clock);
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("householdId", household.getId());
        params.put("vehicleType", type.name());
        params.put("plate", plate.isEmpty() ? null : plate);
        params.put("brand", blankToNull(request.brand()));
        params.put("color", blankToNull(request.color()));
        params.put("note", blankToNull(request.note()));
        params.put("requestedBy", currentUser.getId());
        params.put("now", now);
        long id = db.insert("""
                INSERT INTO vehicle (household_id, vehicle_type, license_plate, brand, color, note, status,
                                     requested_by, created_at, updated_at)
                VALUES (:householdId, :vehicleType, :plate, :brand, :color, :note, 'PENDING',
                        :requestedBy, :now, :now)
                """, params);
        return detail(id);
    }

    /** Cư dân tự hủy đăng ký đang chờ duyệt hoặc ngừng gửi xe đang hoạt động của hộ mình. */
    @Transactional
    public Map<String, Object> cancelMine(Long id, AppUser currentUser) {
        Household household = currentHouseholdResolver.resolve(currentUser);
        Map<String, Object> row = lock(id);
        if (Db.longValue(row.get("householdId")) != household.getId()) {
            throw new ForbiddenException("Bạn không có quyền thao tác trên phương tiện của hộ khác");
        }
        VehicleStatus from = VehicleStatus.valueOf((String) row.get("status"));
        requireTransition(from, VehicleStatus.CANCELLED);
        // Cư dân tự hủy: không ghi đè người duyệt, thời điểm duyệt và ghi chú duyệt trước đó.
        db.update("""
                UPDATE vehicle SET status = 'CANCELLED', parking_slot = NULL, updated_at = :now WHERE id = :id
                """, Map.of("id", id, "now", Instant.now(clock)));
        return detail(id);
    }

    // =====================================================================
    // Ban quản trị / Kế toán
    // =====================================================================

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> listAll(
            VehicleStatus status, VehicleType vehicleType, Long householdId, String keyword,
            Integer page, Integer size
    ) {
        Map<String, Object> params = new LinkedHashMap<>();
        StringBuilder sql = new StringBuilder(SELECT_VEHICLE).append(" WHERE 1 = 1");
        if (status != null) {
            sql.append(" AND v.status = :status");
            params.put("status", status.name());
        }
        if (vehicleType != null) {
            sql.append(" AND v.vehicle_type = :vehicleType");
            params.put("vehicleType", vehicleType.name());
        }
        if (householdId != null) {
            sql.append(" AND v.household_id = :householdId");
            params.put("householdId", householdId);
        }
        if (Db.hasText(keyword)) {
            sql.append("""
                     AND (LOWER(COALESCE(v.license_plate, '')) LIKE :kw OR LOWER(h.household_code) LIKE :kw
                          OR LOWER(COALESCE(a.apartment_no, '')) LIKE :kw
                          OR LOWER(COALESCE(v.parking_slot, '')) LIKE :kw
                          OR LOWER(COALESCE(v.brand, '')) LIKE :kw)
                    """);
            params.put("kw", Db.like(keyword));
        }
        Map<VehicleType, BigDecimal> rates = rates();
        PageResponse<Map<String, Object>> rows =
                db.page(sql.toString(), "v.created_at DESC, v.id DESC", params, page, size);
        List<Map<String, Object>> content = rows.content().stream().map(row -> toResponse(row, rates)).toList();
        return new PageResponse<>(content, rows.page(), rows.size(), rows.totalElements(), rows.totalPages());
    }

    /** US-30 AC4: duyệt (xếp chỗ), từ chối hoặc ngừng gửi xe. */
    @Transactional
    public Map<String, Object> review(Long id, VehicleReviewRequest request, AppUser currentUser) {
        Map<String, Object> row = lock(id);
        VehicleStatus from = VehicleStatus.valueOf((String) row.get("status"));
        VehicleStatus to = request.status();
        String reason = blankToNull(request.reason());
        String slot = blankToNull(request.parkingSlot());

        if (to == VehicleStatus.REJECTED && reason == null) {
            throw new AppValidationException(Map.of("reason", "Vui lòng nhập lý do từ chối"));
        }
        if (to == VehicleStatus.ACTIVE && slot != null && db.count("""
                SELECT COUNT(*) FROM vehicle
                WHERE status = 'ACTIVE' AND id <> :id AND LOWER(parking_slot) = LOWER(:slot)
                """, Map.of("id", id, "slot", slot)) > 0) {
            throw slotTaken();
        }
        try {
            if (from == VehicleStatus.ACTIVE && to == VehicleStatus.ACTIVE) {
                // Xe đang gửi: gửi lại ACTIVE nghĩa là đổi (hoặc bỏ) chỗ để xe, không phải duyệt lại.
                Map<String, Object> params = new LinkedHashMap<>();
                params.put("id", id);
                params.put("slot", slot);
                params.put("now", Instant.now(clock));
                db.update("UPDATE vehicle SET parking_slot = :slot, updated_at = :now WHERE id = :id", params);
                notifySlotChange(id, currentUser);
                return detail(id);
            }
            changeStatus(id, from, to, to == VehicleStatus.ACTIVE ? slot : null, reason, currentUser);
        } catch (DuplicateKeyException e) {
            // Hai người duyệt cùng lúc: chỉ mục duy nhất uq_vehicle_slot_active chặn ở CSDL.
            throw slotTaken();
        }
        notifyHousehold(id, to, reason, currentUser);
        return detail(id);
    }

    // =====================================================================
    // Nội bộ
    // =====================================================================

    private Map<String, Object> lock(Long id) {
        return db.one("""
                SELECT status AS "status", household_id AS "householdId"
                FROM vehicle WHERE id = :id FOR UPDATE
                """, Map.of("id", id)
        ).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phương tiện"));
    }

    private void changeStatus(
            Long id, VehicleStatus from, VehicleStatus to, String slot, String reviewNote, AppUser actor
    ) {
        requireTransition(from, to);
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("id", id);
        params.put("status", to.name());
        params.put("slot", slot);
        params.put("reviewNote", reviewNote);
        params.put("reviewedBy", actor.getId());
        params.put("now", Instant.now(clock));
        // Xe không còn gửi thì trả chỗ; khi duyệt thì ghi chỗ được xếp (có thể để trống).
        db.update("""
                UPDATE vehicle
                SET status = :status, parking_slot = :slot, review_note = :reviewNote,
                    reviewed_by = :reviewedBy, reviewed_at = :now, updated_at = :now
                WHERE id = :id
                """, params);
    }

    private static void requireTransition(VehicleStatus from, VehicleStatus to) {
        if (!canTransition(from, to)) {
            throw new InvalidStatusTransitionException(
                    "Không thể chuyển sang trạng thái này",
                    Map.of("from", from.name(), "to", to.name())
            );
        }
    }

    private static DuplicateException slotTaken() {
        return new DuplicateException("parkingSlot", "Chỗ để xe này đã xếp cho xe khác");
    }

    private void notifySlotChange(Long id, AppUser actor) {
        Map<String, Object> row = db.one("""
                SELECT household_id AS "householdId", vehicle_type AS "vehicleType",
                       license_plate AS "licensePlate", parking_slot AS "parkingSlot"
                FROM vehicle WHERE id = :id
                """, Map.of("id", id)).orElse(null);
        if (row == null) {
            return;
        }
        String label = TYPE_LABELS.get(VehicleType.valueOf((String) row.get("vehicleType")));
        String plate = row.get("licensePlate") == null ? "" : " biển số " + row.get("licensePlate");
        String content = row.get("parkingSlot") == null
                ? "Chỗ để xe của " + label + plate + " đã được bỏ xếp."
                : "Chỗ để xe của " + label + plate + " đã đổi thành: " + row.get("parkingSlot") + ".";
        notificationService.notifyHousehold(
                Db.longValue(row.get("householdId")),
                NotificationType.GENERAL,
                NotificationPriority.NORMAL,
                "Đổi chỗ để xe",
                content,
                actor
        );
    }

    private void notifyHousehold(Long id, VehicleStatus to, String reason, AppUser actor) {
        Map<String, Object> row = db.one("""
                SELECT household_id AS "householdId", vehicle_type AS "vehicleType",
                       license_plate AS "licensePlate", parking_slot AS "parkingSlot"
                FROM vehicle WHERE id = :id
                """, Map.of("id", id)).orElse(null);
        if (row == null) {
            return;
        }
        String label = TYPE_LABELS.get(VehicleType.valueOf((String) row.get("vehicleType")));
        String plate = row.get("licensePlate") == null ? "" : " biển số " + row.get("licensePlate");
        StringBuilder content = new StringBuilder("Đăng ký gửi ").append(label).append(plate);
        switch (to) {
            case ACTIVE -> {
                content.append(" đã được duyệt.");
                if (row.get("parkingSlot") != null) {
                    content.append(" Chỗ để xe: ").append(row.get("parkingSlot")).append('.');
                }
                content.append(" Phí gửi xe hằng tháng được đưa vào kỳ thu theo biểu phí hiện hành.");
            }
            case REJECTED -> content.append(" đã bị từ chối. Lý do: ").append(reason);
            default -> {
                content.append(" đã được ngừng.");
                if (reason != null) {
                    content.append(" Lý do: ").append(reason);
                }
            }
        }
        notificationService.notifyHousehold(
                Db.longValue(row.get("householdId")),
                NotificationType.GENERAL,
                NotificationPriority.IMPORTANT,
                "Cập nhật đăng ký gửi xe",
                content.toString(),
                actor
        );
    }

    private Map<String, Object> detail(Long id) {
        Map<String, Object> row = db.one(SELECT_VEHICLE + " WHERE v.id = :id", Map.of("id", id))
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phương tiện"));
        return toResponse(row, rates());
    }

    /** Đơn giá gửi xe theo tháng của từng loại xe; loại chưa cấu hình (hoặc đang tắt) không có giá. */
    private Map<VehicleType, BigDecimal> rates() {
        Map<VehicleType, BigDecimal> rates = new EnumMap<>(VehicleType.class);
        List<Map<String, Object>> rows = db.list("""
                SELECT service_type AS "serviceType", unit_price AS "unitPrice", vat_rate AS "vatRate"
                FROM utility_rate
                WHERE is_active = TRUE AND service_type LIKE 'PARKING_%' AND unit_price IS NOT NULL
                """, Map.of());
        for (Map<String, Object> row : rows) {
            for (VehicleType type : VehicleType.values()) {
                if (type.rateServiceType().equals(row.get("serviceType"))) {
                    BigDecimal price = Db.decimal(row.get("unitPrice"));
                    BigDecimal vat = Db.decimal(row.get("vatRate"));
                    rates.put(type, Db.vnd(price.add(price.multiply(vat).movePointLeft(2))));
                }
            }
        }
        return rates;
    }

    private static Map<String, Object> toResponse(Map<String, Object> row, Map<VehicleType, BigDecimal> rates) {
        Map<String, Object> data = new LinkedHashMap<>();
        for (String key : List.of("id", "vehicleType", "licensePlate", "brand", "color", "note",
                "parkingSlot", "status", "reviewNote")) {
            data.put(key, row.get(key));
        }
        data.put("monthlyFee", rates.get(VehicleType.valueOf((String) row.get("vehicleType"))));
        Map<String, Object> household = new LinkedHashMap<>();
        household.put("id", row.get("householdId"));
        household.put("householdCode", row.get("householdCode"));
        household.put("apartmentNo", row.get("apartmentNo"));
        data.put("household", household);
        data.put("requestedByName", row.get("requestedByName"));
        data.put("reviewedByName", row.get("reviewedByName"));
        data.put("reviewedAt", row.get("reviewedAt"));
        data.put("createdAt", row.get("createdAt"));
        data.put("updatedAt", row.get("updatedAt"));
        return data;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
