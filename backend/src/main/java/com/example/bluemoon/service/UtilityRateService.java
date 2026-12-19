package com.example.bluemoon.service;

import com.example.bluemoon.dto.UtilityRateRequest;
import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.PricingModel;
import com.example.bluemoon.model.enums.UtilityInputMode;
import com.example.bluemoon.model.enums.UtilityServiceType;
import com.example.bluemoon.support.Db;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** US-29: cấu hình các loại dịch vụ thu hộ (danh mục phí, cách nhập, đơn giá, bậc thang). */
@Service
@RequiredArgsConstructor
public class UtilityRateService {

    private static final String SELECT_RATE = """
            SELECT ur.id AS "id",
                   ur.service_type AS "serviceType",
                   ur.input_mode AS "inputMode",
                   ur.fee_category_id AS "feeCategoryId",
                   fc.name AS "feeCategoryName",
                   fc.due_day AS "feeDueDay",
                   ur.provider_name AS "providerName",
                   ur.pricing_model AS "pricingModel",
                   ur.unit_price AS "unitPrice",
                   ur.unit_label AS "unitLabel",
                   ur.vat_rate AS "vatRate",
                   ur.is_active AS "isActive",
                   ur.updated_at AS "updatedAt"
            FROM utility_rate ur
            JOIN fee_category fc ON fc.id = ur.fee_category_id
            """;

    private final Db db;

    /** Cách nhập hợp lệ của từng loại dịch vụ (bảng "Cách nhập và tính tiền" trong contract). */
    public static Set<UtilityInputMode> allowedInputModes(UtilityServiceType serviceType) {
        return switch (serviceType) {
            case ELECTRICITY, WATER -> EnumSet.of(UtilityInputMode.FIXED_AMOUNT, UtilityInputMode.METER_READING);
            case INTERNET -> EnumSet.of(UtilityInputMode.FIXED_AMOUNT);
            case PARKING_CAR, PARKING_MOTORBIKE, PARKING_BICYCLE -> EnumSet.of(UtilityInputMode.QUANTITY);
        };
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> list() {
        List<Map<String, Object>> rates = db.list(SELECT_RATE + " ORDER BY ur.id", Map.of());
        rates.forEach(this::decorate);
        return rates;
    }

    /** Cấu hình của một loại dịch vụ, kèm bậc thang; rỗng nếu chưa cấu hình. */
    @Transactional(readOnly = true)
    public Optional<Map<String, Object>> find(UtilityServiceType serviceType) {
        Optional<Map<String, Object>> rate = db.one(
                SELECT_RATE + " WHERE ur.service_type = :serviceType",
                Map.of("serviceType", serviceType.name())
        );
        rate.ifPresent(this::decorate);
        return rate;
    }

    @Transactional
    public Map<String, Object> upsert(UtilityServiceType serviceType, UtilityRateRequest request, AppUser currentUser) {
        Map<String, Object> feeCategory = db.one(
                "SELECT id AS \"id\", fee_kind AS \"feeKind\", calculation_method AS \"calculationMethod\" "
                        + "FROM fee_category WHERE id = :id",
                Map.of("id", request.feeCategoryId())
        ).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục phí"));

        Map<String, String> errors = new LinkedHashMap<>();
        if (!"MANDATORY".equals(feeCategory.get("feeKind"))) {
            errors.put("feeCategoryId", "Danh mục thu hộ phải là khoản bắt buộc");
        } else if (!"MANUAL".equals(feeCategory.get("calculationMethod"))) {
            // Khoản PER_AREA/FIXED được lập tự động theo kỳ, dùng cho thu hộ sẽ sinh trùng khoản phải thu.
            errors.put("feeCategoryId", "Danh mục thu hộ phải có cách tính nhập tay (MANUAL)");
        }

        UtilityInputMode inputMode = request.inputMode();
        if (!allowedInputModes(serviceType).contains(inputMode)) {
            errors.put("inputMode", "Cách nhập không phù hợp với loại dịch vụ này");
        }

        PricingModel pricingModel = null;
        BigDecimal unitPrice = null;
        List<UtilityRateRequest.Tier> tiers = List.of();

        if (inputMode != UtilityInputMode.FIXED_AMOUNT) {
            pricingModel = request.pricingModel();
            if (pricingModel == null) {
                errors.put("pricingModel", "Vui lòng chọn cách tính đơn giá");
            } else if (pricingModel == PricingModel.FLAT) {
                unitPrice = request.unitPrice();
                if (unitPrice == null) {
                    errors.put("unitPrice", "Vui lòng nhập đơn giá");
                }
            } else if (inputMode != UtilityInputMode.METER_READING) {
                errors.put("pricingModel", "Đơn giá bậc thang chỉ áp dụng khi nhập theo chỉ số công tơ");
            } else {
                tiers = request.tiers() == null ? List.of() : request.tiers();
                validateTiers(tiers, errors);
            }
        }

        // Khoản phải thu là duy nhất theo (hộ, danh mục phí, kỳ): hai dịch vụ chung một danh mục thì
        // khoản lưu sau ghi đè số tiền của khoản lưu trước, nên mỗi dịch vụ phải có danh mục riêng.
        if (request.feeCategoryId() != null && db.count("""
                SELECT COUNT(*) FROM utility_rate
                WHERE fee_category_id = :feeCategoryId AND service_type <> :serviceType
                """, Map.of("feeCategoryId", request.feeCategoryId(), "serviceType", serviceType.name())) > 0) {
            errors.putIfAbsent("feeCategoryId",
                    "Danh mục này đã dùng cho dịch vụ thu hộ khác, hãy chọn danh mục riêng cho từng dịch vụ");
        }
        if (!errors.isEmpty()) {
            throw new AppValidationException(errors);
        }

        Map<String, Object> params = new LinkedHashMap<>();
        params.put("serviceType", serviceType.name());
        params.put("feeCategoryId", request.feeCategoryId());
        params.put("providerName", blankToNull(request.providerName()));
        params.put("inputMode", inputMode.name());
        params.put("pricingModel", pricingModel == null ? null : pricingModel.name());
        params.put("unitPrice", unitPrice);
        params.put("unitLabel", blankToNull(request.unitLabel()));
        params.put("vatRate", request.vatRate() == null ? BigDecimal.ZERO : request.vatRate());
        params.put("isActive", request.isActive() == null || request.isActive());
        params.put("updatedBy", currentUser.getId());
        params.put("updatedAt", Instant.now());

        Optional<Map<String, Object>> existing = db.one(
                "SELECT id AS \"id\" FROM utility_rate WHERE service_type = :serviceType",
                Map.of("serviceType", serviceType.name())
        );

        long rateId;
        if (existing.isPresent()) {
            rateId = Db.longValue(existing.get().get("id"));
            db.update("""
                    UPDATE utility_rate
                    SET fee_category_id = :feeCategoryId, provider_name = :providerName,
                        input_mode = :inputMode, pricing_model = :pricingModel, unit_price = :unitPrice,
                        unit_label = :unitLabel, vat_rate = :vatRate, is_active = :isActive,
                        updated_by = :updatedBy, updated_at = :updatedAt
                    WHERE service_type = :serviceType
                    """, params);
            db.update("DELETE FROM utility_rate_tier WHERE utility_rate_id = :id", Map.of("id", rateId));
        } else {
            rateId = db.insert("""
                    INSERT INTO utility_rate (service_type, fee_category_id, provider_name, input_mode, pricing_model,
                                              unit_price, unit_label, vat_rate, is_active, updated_by, updated_at)
                    VALUES (:serviceType, :feeCategoryId, :providerName, :inputMode, :pricingModel,
                            :unitPrice, :unitLabel, :vatRate, :isActive, :updatedBy, :updatedAt)
                    """, params);
        }

        int tierNo = 1;
        for (UtilityRateRequest.Tier tier : tiers) {
            Map<String, Object> tierParams = new LinkedHashMap<>();
            tierParams.put("rateId", rateId);
            tierParams.put("tierNo", tierNo++);
            tierParams.put("fromUnit", tier.fromUnit());
            tierParams.put("toUnit", tier.toUnit());
            tierParams.put("unitPrice", tier.unitPrice());
            db.update("""
                    INSERT INTO utility_rate_tier (utility_rate_id, tier_no, from_unit, to_unit, unit_price)
                    VALUES (:rateId, :tierNo, :fromUnit, :toUnit, :unitPrice)
                    """, tierParams);
        }

        return find(serviceType).orElseThrow();
    }

    /** Bậc đầu bắt đầu từ 0, các bậc nối tiếp nhau, chỉ bậc cuối không có cận trên. */
    private void validateTiers(List<UtilityRateRequest.Tier> tiers, Map<String, String> errors) {
        if (tiers.isEmpty()) {
            errors.put("tiers", "Vui lòng khai báo ít nhất một bậc giá");
            return;
        }
        BigDecimal expectedFrom = BigDecimal.ZERO;
        for (int i = 0; i < tiers.size(); i++) {
            UtilityRateRequest.Tier tier = tiers.get(i);
            boolean last = i == tiers.size() - 1;
            String key = "tiers[" + i + "]";
            if (tier.fromUnit() == null || tier.fromUnit().compareTo(expectedFrom) != 0) {
                errors.put(key + ".fromUnit", i == 0
                        ? "Bậc đầu tiên phải bắt đầu từ 0"
                        : "Các bậc phải liên tục: bậc này phải bắt đầu từ " + expectedFrom.toPlainString());
                return;
            }
            if (tier.unitPrice() == null || tier.unitPrice().signum() < 0) {
                errors.put(key + ".unitPrice", "Đơn giá bậc không hợp lệ");
                return;
            }
            if (last) {
                if (tier.toUnit() != null) {
                    errors.put(key + ".toUnit", "Bậc cuối cùng không có giới hạn trên");
                }
            } else if (tier.toUnit() == null || tier.toUnit().compareTo(tier.fromUnit()) <= 0) {
                errors.put(key + ".toUnit", "Giới hạn trên phải lớn hơn giới hạn dưới");
                return;
            } else {
                expectedFrom = tier.toUnit();
            }
        }
    }

    private void decorate(Map<String, Object> rate) {
        List<Map<String, Object>> tiers = new ArrayList<>();
        if ("TIERED".equals(rate.get("pricingModel"))) {
            tiers = db.list("""
                    SELECT from_unit AS "fromUnit", to_unit AS "toUnit", unit_price AS "unitPrice"
                    FROM utility_rate_tier
                    WHERE utility_rate_id = :id
                    ORDER BY tier_no
                    """, Map.of("id", rate.get("id")));
        }
        rate.put("tiers", tiers);
    }

    /** Bỏ các trường nội bộ trước khi trả về client. */
    public static Map<String, Object> toResponse(Map<String, Object> rate) {
        Map<String, Object> response = new LinkedHashMap<>(rate);
        response.remove("id");
        response.remove("feeDueDay");
        return response;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
