package com.example.bluemoon.service;

import com.example.bluemoon.dto.UtilityChargeBatchRequest;
import com.example.bluemoon.exception.ApiBusinessException;
import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.UtilityInputMode;
import com.example.bluemoon.model.enums.UtilityServiceType;
import com.example.bluemoon.model.enums.VehicleType;
import com.example.bluemoon.support.Db;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * US-28: tự động đưa phí gửi xe hằng tháng vào kỳ thu.
 * <p>
 * Với mỗi loại xe có đơn giá gửi xe đang bật (nhập theo số lượng), đếm số xe {@code ACTIVE} của
 * từng hộ đang hoạt động rồi lưu thành khoản thu hộ của kỳ, dùng chung đường tính tiền và lập
 * khoản phải thu với nhập tay (US-29). Chạy lại nhiều lần cho cùng một kỳ không sinh trùng:
 * khoản đã đúng số lượng thì giữ nguyên, khoản đã có tiền nộp thì không sửa.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ParkingBillingService {

    static final String AUTO_NOTE = "Tự động từ danh sách xe đăng ký gửi";

    private final Db db;
    private final UtilityChargeService utilityChargeService;

    @Transactional
    public Map<String, Object> generate(Long periodId, AppUser actor) {
        return generate(periodId, actor, false, null);
    }

    /**
     * Dùng trong tác vụ đầu tháng, chạy chung transaction với việc lập kỳ thu: lỗi nghiệp vụ của
     * một hộ (ví dụ khoản đã có tiền nộp) chỉ bị bỏ qua và ghi log, không làm hỏng cả kỳ.
     */
    @Transactional
    public Map<String, Object> generateLenient(Long periodId, AppUser actor) {
        return generate(periodId, actor, true, null);
    }

    /** Tính thử phần phí gửi xe mà {@link #generateLenient} sẽ lập cho kỳ, không ghi CSDL. */
    @Transactional
    public Preview preview(Long periodId, AppUser actor) {
        Preview preview = new Preview();
        generate(periodId, actor, true, preview);
        return preview;
    }

    /** @param preview khác {@code null} thì chỉ tính và cộng kết quả vào đây, không lưu */
    private Map<String, Object> generate(Long periodId, AppUser actor, boolean lenient, Preview preview) {
        // Kiểm tra kỳ thu tồn tại và đang mở trước, kể cả khi chưa loại xe nào có đơn giá.
        Map<String, Object> period = utilityChargeService.loadPeriod(periodId, true);
        utilityChargeService.requireOpen(period);

        int created = 0;
        int updated = 0;
        int unchanged = 0;
        int skippedPaid = 0;
        int failed = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<String> skippedServiceTypes = new ArrayList<>();
        Map<String, String> errors = new LinkedHashMap<>();

        for (VehicleType type : VehicleType.values()) {
            UtilityServiceType serviceType = UtilityServiceType.valueOf(type.rateServiceType());
            Map<String, Object> rate = utilityChargeService.findRate(serviceType)
                    .filter(r -> Boolean.TRUE.equals(r.get("isActive")))
                    .filter(r -> UtilityInputMode.QUANTITY.name().equals(r.get("inputMode")))
                    .filter(r -> r.get("unitPrice") != null)
                    .orElse(null);
            if (rate == null) {
                skippedServiceTypes.add(serviceType.name());
                continue;
            }
            UtilityChargeService.Context ctx = utilityChargeService.openContext(periodId, serviceType, actor);

            List<Map<String, Object>> rows = db.list("""
                    SELECT v.household_id AS "householdId", COUNT(*) AS "vehicleCount",
                           MAX(uc.quantity) AS "currentQuantity", MAX(COALESCE(rv.paid_amount, 0)) AS "paidAmount",
                           MAX(uc.id) AS "chargeId"
                    FROM vehicle v
                    JOIN household h ON h.id = v.household_id AND h.status = 'ACTIVE'
                    LEFT JOIN utility_charge uc ON uc.household_id = v.household_id
                         AND uc.billing_period_id = :periodId AND uc.service_type = :serviceType
                    LEFT JOIN receivable rv ON rv.id = uc.receivable_id
                    WHERE v.status = 'ACTIVE' AND v.vehicle_type = :vehicleType
                    GROUP BY v.household_id
                    ORDER BY v.household_id
                    """, Map.of(
                    "periodId", periodId,
                    "serviceType", serviceType.name(),
                    "vehicleType", type.name()
            ));

            for (Map<String, Object> row : rows) {
                BigDecimal count = Db.decimal(row.get("vehicleCount"));
                boolean exists = row.get("chargeId") != null;
                if (exists && row.get("currentQuantity") != null
                        && Db.decimal(row.get("currentQuantity")).compareTo(count) == 0) {
                    unchanged++;
                    continue;
                }
                if (exists && Db.decimal(row.get("paidAmount")).signum() > 0) {
                    skippedPaid++;
                    continue;
                }
                Long householdId = Db.longValue(row.get("householdId"));
                UtilityChargeBatchRequest.Item item = new UtilityChargeBatchRequest.Item(
                        householdId, null, count, null, null, null, AUTO_NOTE, null);
                Map<String, Object> saved;
                try {
                    UtilityChargeService.Computed computed = utilityChargeService.compute(
                            ctx, item, serviceType.name() + "[" + householdId + "].", errors, false);
                    if (computed == null) {
                        continue;
                    }
                    if (preview != null) {
                        preview.add(Db.longValue(rate.get("feeCategoryId")), computed);
                        continue;
                    }
                    saved = utilityChargeService.persist(ctx, computed);
                } catch (ApiBusinessException | AppValidationException e) {
                    if (!lenient) {
                        throw e;
                    }
                    failed++;
                    log.warn("Bỏ qua phí gửi xe {} của hộ {}: {}", serviceType, householdId, e.getMessage());
                    continue;
                }
                totalAmount = totalAmount.add(Db.decimal(saved.get("amount")));
                if (exists) {
                    updated++;
                } else {
                    created++;
                }
            }
        }
        if (!errors.isEmpty()) {
            if (!lenient) {
                throw new AppValidationException(errors);
            }
            failed += errors.size();
            log.warn("Bỏ qua {} dòng phí gửi xe không hợp lệ: {}", errors.size(), errors);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("billingPeriodId", periodId);
        data.put("billingPeriodCode", period.get("code"));
        data.put("createdCount", created);
        data.put("updatedCount", updated);
        data.put("unchangedCount", unchanged);
        data.put("skippedPaidCount", skippedPaid);
        data.put("failedCount", failed);
        data.put("skippedServiceTypes", skippedServiceTypes);
        data.put("totalAmount", totalAmount);
        return data;
    }

    /** Phần thay đổi so với các khoản phải thu đang có của kỳ, gộp theo khoản thu. */
    public static final class Preview {
        private final Map<Long, Long> countByFee = new LinkedHashMap<>();
        private final Map<Long, BigDecimal> amountByFee = new LinkedHashMap<>();
        private final Set<Long> householdIds = new HashSet<>();

        void add(Long feeCategoryId, UtilityChargeService.Computed computed) {
            boolean hadReceivable = computed.existing != null && computed.existing.get("receivableId") != null;
            boolean hasReceivable = computed.amount.signum() > 0;
            BigDecimal oldAmount = hadReceivable ? Db.decimal(computed.existing.get("amount")) : BigDecimal.ZERO;

            countByFee.merge(feeCategoryId, (hasReceivable ? 1L : 0L) - (hadReceivable ? 1L : 0L), Long::sum);
            amountByFee.merge(feeCategoryId, computed.amount.subtract(oldAmount), BigDecimal::add);
            if (hasReceivable) {
                householdIds.add(computed.householdId);
            }
        }

        public long count(Long feeCategoryId) {
            return countByFee.getOrDefault(feeCategoryId, 0L);
        }

        public BigDecimal amount(Long feeCategoryId) {
            return amountByFee.getOrDefault(feeCategoryId, BigDecimal.ZERO);
        }

        public Set<Long> householdIds() {
            return householdIds;
        }
    }
}
