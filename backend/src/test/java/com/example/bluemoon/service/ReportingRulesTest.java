package com.example.bluemoon.service;

import com.example.bluemoon.model.enums.FeedbackStatus;
import com.example.bluemoon.service.export.VndNumberToWords;
import com.example.bluemoon.support.Db;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Các quy tắc tính toán thuần của US-29, 33, 36 và quy ước số liệu chung (không cần CSDL). */
class ReportingRulesTest {

    @Test
    void tieredAmountChargesEachTierOnItsOwnRange() {
        List<Map<String, Object>> tiers = List.of(
                tier(0, 50, 1_800),
                tier(50, 100, 2_000),
                tier(100, null, 2_500)
        );
        assertThat(UtilityChargeService.tieredAmount(new BigDecimal("0"), tiers)).isEqualByComparingTo("0");
        assertThat(UtilityChargeService.tieredAmount(new BigDecimal("30"), tiers)).isEqualByComparingTo("54000");
        assertThat(UtilityChargeService.tieredAmount(new BigDecimal("50"), tiers)).isEqualByComparingTo("90000");
        // 50 × 1.800 + 50 × 2.000 + 20 × 2.500
        assertThat(UtilityChargeService.tieredAmount(new BigDecimal("120"), tiers)).isEqualByComparingTo("240000");
    }

    @Test
    void amountInWordsReadsVietnameseNumbers() {
        assertThat(VndNumberToWords.convert(new BigDecimal("12500000"))).isEqualTo("Mười hai triệu năm trăm nghìn đồng");
        assertThat(VndNumberToWords.convert(new BigDecimal("700000"))).isEqualTo("Bảy trăm nghìn đồng");
        assertThat(VndNumberToWords.convert(BigDecimal.ZERO)).isEqualTo("Không đồng");
    }

    @Test
    void feedbackStatusFollowsAllowedTransitions() {
        assertThat(FeedbackService.canTransition(FeedbackStatus.NEW, FeedbackStatus.IN_PROGRESS)).isTrue();
        assertThat(FeedbackService.canTransition(FeedbackStatus.IN_PROGRESS, FeedbackStatus.RESOLVED)).isTrue();
        assertThat(FeedbackService.canTransition(FeedbackStatus.RESOLVED, FeedbackStatus.IN_PROGRESS)).isTrue();
        assertThat(FeedbackService.canTransition(FeedbackStatus.RESOLVED, FeedbackStatus.NEW)).isFalse();
        assertThat(FeedbackService.canTransition(FeedbackStatus.REJECTED, FeedbackStatus.RESOLVED)).isFalse();
    }

    @Test
    void rateIsOneDecimalAndZeroWhenDenominatorIsZero() {
        assertThat(Db.rate(400_000, 700_000)).isEqualByComparingTo("57.1");
        assertThat(Db.rate(5, 0)).isEqualByComparingTo("0.0");
        assertThat(Db.rate(1, null)).isEqualByComparingTo("0.0");
    }

    private static Map<String, Object> tier(int from, Integer to, int price) {
        Map<String, Object> tier = new LinkedHashMap<>();
        tier.put("fromUnit", from);
        tier.put("toUnit", to);
        tier.put("unitPrice", price);
        return tier;
    }
}
