package com.example.bluemoon.service;

import com.example.bluemoon.dto.HouseholdDue;
import com.example.bluemoon.dto.ReceivableDueRow;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.repository.ReceivableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tổng hợp số phải đóng và dư nợ các khoản BẮT BUỘC theo hộ trong một kỳ thu.
 * Đây là nơi duy nhất tính "còn nợ" cho US-21/24/25.
 */
@Service
@RequiredArgsConstructor
public class HouseholdDueService {

    private final ReceivableRepository receivableRepository;
    private final Clock clock;

    /** Các hộ đang hoạt động có khoản bắt buộc trong kỳ, sắp theo mã hộ. */
    public List<HouseholdDue> getActiveHouseholdDues(Long billingPeriodId) {
        return aggregate(
                receivableRepository.findMandatoryDueRowsOfActiveHouseholds(billingPeriodId)
        );
    }

    /** Tổng hợp của một hộ trong kỳ; trả về số 0 nếu hộ không có khoản nào. */
    public HouseholdDue getHouseholdDue(Long billingPeriodId, Household household) {
        List<HouseholdDue> dues = aggregate(
                receivableRepository.findMandatoryDueRowsOfHousehold(
                        billingPeriodId,
                        household.getId()
                )
        );
        if (dues.isEmpty()) {
            return new HouseholdDue(
                    household.getId(),
                    household.getHouseholdCode(),
                    household.getApartmentNo(),
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    null
            );
        }
        return dues.get(0);
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    /*
     * Dư nợ của một khoản phải thu = số phải thu - số đã thu.
     * Backend hiện chưa có bảng ghi nhận thanh toán (US-15), nên số đã thu bằng 0.
     * Khi bổ sung thanh toán, chỉ cần trừ số đã thu tại đây.
     */
    private BigDecimal outstandingOf(ReceivableDueRow row) {
        return row.getAmountDue();
    }

    private List<HouseholdDue> aggregate(List<ReceivableDueRow> rows) {
        LocalDate today = today();
        Map<Long, Accumulator> byHousehold = new LinkedHashMap<>();

        for (ReceivableDueRow row : rows) {
            Accumulator acc = byHousehold.computeIfAbsent(
                    row.getHouseholdId(),
                    id -> new Accumulator(row)
            );
            BigDecimal outstanding = outstandingOf(row).max(BigDecimal.ZERO);

            acc.total = acc.total.add(row.getAmountDue());
            acc.outstanding = acc.outstanding.add(outstanding);
            acc.earliestDue = earlier(acc.earliestDue, row.getDueDate());

            if (outstanding.signum() > 0) {
                acc.earliestUnpaidDue = earlier(acc.earliestUnpaidDue, row.getDueDate());
                if (row.getDueDate() != null && row.getDueDate().isBefore(today)) {
                    acc.overdue = acc.overdue.add(outstanding);
                }
            }
        }

        List<HouseholdDue> result = new ArrayList<>(byHousehold.size());
        for (Accumulator acc : byHousehold.values()) {
            result.add(new HouseholdDue(
                    acc.householdId,
                    acc.householdCode,
                    acc.apartmentNo,
                    vnd(acc.total),
                    vnd(acc.outstanding),
                    vnd(acc.overdue),
                    acc.earliestUnpaidDue != null ? acc.earliestUnpaidDue : acc.earliestDue
            ));
        }
        return result;
    }

    private static LocalDate earlier(LocalDate current, LocalDate candidate) {
        if (candidate == null) {
            return current;
        }
        return current == null || candidate.isBefore(current) ? candidate : current;
    }

    private static BigDecimal vnd(BigDecimal value) {
        return value.setScale(0, RoundingMode.HALF_UP);
    }

    private static final class Accumulator {
        private final Long householdId;
        private final String householdCode;
        private final String apartmentNo;
        private BigDecimal total = BigDecimal.ZERO;
        private BigDecimal outstanding = BigDecimal.ZERO;
        private BigDecimal overdue = BigDecimal.ZERO;
        private LocalDate earliestDue;
        private LocalDate earliestUnpaidDue;

        private Accumulator(ReceivableDueRow row) {
            this.householdId = row.getHouseholdId();
            this.householdCode = row.getHouseholdCode();
            this.apartmentNo = row.getApartmentNo();
        }
    }
}
