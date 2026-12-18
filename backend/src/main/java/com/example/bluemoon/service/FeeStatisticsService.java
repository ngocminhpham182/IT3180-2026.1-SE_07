package com.example.bluemoon.service;

import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.enums.StatisticGranularity;
import com.example.bluemoon.support.Db;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * US-34: số liệu tổng quan thu phí, dùng chung quy tắc với báo cáo US-35.
 * <p>
 * Quy tắc số liệu: chỉ tính khoản bắt buộc ({@code fee_kind = 'MANDATORY'}, gồm khoản thu hộ US-29);
 * phải thu = Σ amount_due, đã thu = Σ paid_amount, còn nợ = phải thu − đã thu. Mọi phép tổng hợp
 * thực hiện bằng GROUP BY trong CSDL và đọc trực tiếp bảng gốc (không cache) nên luôn khớp dữ liệu thu.
 */
@Service
@RequiredArgsConstructor
public class FeeStatisticsService {

    /** Khoản phải thu bắt buộc kèm danh mục phí; mọi truy vấn thống kê đều bắt đầu từ đây. */
    static final String MANDATORY_RECEIVABLES = """
            FROM receivable r
            JOIN fee_category fc ON fc.id = r.fee_category_id AND fc.fee_kind = 'MANDATORY'
            """;

    static final String PAID = "COALESCE(r.paid_amount, 0)";

    static final String HEAD_NAME = """
            (SELECT MAX(hr.full_name) FROM resident hr
              WHERE hr.household_id = h.id AND hr.is_head = TRUE AND hr.deleted_at IS NULL)""";

    static final String HEAD_PHONE = """
            (SELECT MAX(hr.phone) FROM resident hr
              WHERE hr.household_id = h.id AND hr.is_head = TRUE AND hr.deleted_at IS NULL)""";

    private final Db db;
    private final Clock clock;

    // =====================================================================
    // GET /dashboard/fee-overview
    // =====================================================================

    @Transactional(readOnly = true)
    public Map<String, Object> overview(Long billingPeriodId, Integer year, Integer month) {
        LocalDate today = LocalDate.now(clock);
        Scope scope = resolveScope(billingPeriodId, year, month, today);

        Map<String, Object> kpi = kpi(scope.periodIds(), today);
        boolean hasData = Db.longValue(kpi.remove("receivableCount")) > 0;

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("asOfDate", today);
        data.put("scope", scope.toMap());
        data.put("hasData", hasData);
        data.put("kpi", kpi);
        data.put("comparisonWithPrevious", hasData ? comparison(scope, kpi, today) : null);
        data.put("byFeeCategory", byFeeCategory(scope.periodIds()));
        data.put("collectionsThisMonth", collectionsOfMonth(YearMonth.from(today)));
        data.put("debtAging", debtAging(today, null, null));
        return data;
    }

    /** Phạm vi thống kê: một kỳ thu, một tháng, một năm hoặc (mặc định) kỳ gần nhất đã bắt đầu. */
    private Scope resolveScope(Long billingPeriodId, Integer year, Integer month, LocalDate today) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (billingPeriodId != null && year != null) {
            errors.put("year", "Chỉ chọn một trong hai: kỳ thu hoặc tháng/năm");
        }
        if (month != null && year == null) {
            errors.put("year", "Vui lòng chọn năm khi thống kê theo tháng");
        }
        if (month != null && (month < 1 || month > 12)) {
            errors.put("month", "Tháng phải từ 1 đến 12");
        }
        if (year != null && (year < 2000 || year > 2100)) {
            errors.put("year", "Năm không hợp lệ");
        }
        if (!errors.isEmpty()) {
            throw new AppValidationException("Phạm vi thống kê không hợp lệ", errors);
        }

        if (year != null) {
            LocalDate from = month != null ? LocalDate.of(year, month, 1) : LocalDate.of(year, 1, 1);
            LocalDate to = month != null ? YearMonth.of(year, month).atEndOfMonth() : LocalDate.of(year, 12, 31);
            String label = month != null ? "Tháng %02d/%d".formatted(month, year) : "Năm " + year;
            return new Scope(month != null ? "MONTH" : "YEAR", label, from, to, periodsBetween(from, to));
        }

        List<Map<String, Object>> periods;
        if (billingPeriodId != null) {
            periods = periods("WHERE bp.id = :id", Map.of("id", billingPeriodId));
            if (periods.isEmpty()) {
                throw new ResourceNotFoundException("Không tìm thấy kỳ thu");
            }
        } else {
            periods = periods("""
                    WHERE bp.id = (SELECT b2.id FROM billing_period b2
                                    WHERE b2.start_date <= :today
                                    ORDER BY b2.start_date DESC, b2.id DESC LIMIT 1)
                    """, Map.of("today", today));
            if (periods.isEmpty()) {
                return new Scope("PERIOD", "Chưa có kỳ thu", null, null, List.of());
            }
        }
        Map<String, Object> period = periods.get(0);
        return new Scope(
                "PERIOD",
                (String) period.get("name"),
                (LocalDate) period.remove("startDate"),
                (LocalDate) period.remove("endDate"),
                periods
        );
    }

    List<Map<String, Object>> periodsBetween(LocalDate from, LocalDate to) {
        List<Map<String, Object>> periods = periods(
                "WHERE bp.start_date >= :from AND bp.start_date <= :to",
                Map.of("from", from, "to", to)
        );
        periods.forEach(period -> {
            period.remove("startDate");
            period.remove("endDate");
        });
        return periods;
    }

    private List<Map<String, Object>> periods(String where, Map<String, ?> params) {
        return db.list("""
                SELECT bp.id AS "id", bp.code AS "code", bp.name AS "name",
                       (SELECT MIN(r.due_date) %s WHERE r.billing_period_id = bp.id) AS "dueDate",
                       bp.status AS "status", bp.start_date AS "startDate", bp.end_date AS "endDate"
                FROM billing_period bp
                %s
                ORDER BY bp.start_date, bp.id
                """.formatted(MANDATORY_RECEIVABLES, where), params);
    }

    /** Chỉ số chính của phạm vi; phạm vi chưa có khoản phải thu trả toàn số 0 (AC2). */
    Map<String, Object> kpi(List<Long> periodIds, LocalDate today) {
        Map<String, Object> row = periodIds.isEmpty() ? Map.of() : db.single("""
                SELECT COUNT(*) AS "totalHouseholds",
                       COALESCE(SUM(CASE WHEN t.paid >= t.due THEN 1 ELSE 0 END), 0) AS "paidHouseholdsCount",
                       COALESCE(SUM(CASE WHEN t.paid > 0 AND t.paid < t.due THEN 1 ELSE 0 END), 0)
                           AS "partiallyPaidHouseholdsCount",
                       COALESCE(SUM(CASE WHEN t.paid <= 0 AND t.due > 0 THEN 1 ELSE 0 END), 0)
                           AS "unpaidHouseholdsCount",
                       COALESCE(SUM(CASE WHEN t.overdue_items > 0 THEN 1 ELSE 0 END), 0) AS "overdueHouseholdsCount",
                       COALESCE(SUM(t.due), 0) AS "totalAmountDue",
                       COALESCE(SUM(t.paid), 0) AS "totalAmountPaid",
                       COALESCE(SUM(t.items), 0) AS "receivableCount"
                FROM (
                    SELECT r.household_id,
                           SUM(r.amount_due) AS due,
                           SUM(%s) AS paid,
                           COUNT(*) AS items,
                           SUM(CASE WHEN r.amount_due > %s AND r.due_date < :today THEN 1 ELSE 0 END) AS overdue_items
                    %s
                    WHERE r.billing_period_id IN (:periodIds)
                    GROUP BY r.household_id
                ) t
                """.formatted(PAID, PAID, MANDATORY_RECEIVABLES), Map.of("periodIds", periodIds, "today", today));

        long total = Db.longValue(row.get("totalHouseholds"));
        long paidCount = Db.longValue(row.get("paidHouseholdsCount"));
        BigDecimal due = Db.vnd(row.get("totalAmountDue"));
        BigDecimal paid = Db.vnd(row.get("totalAmountPaid"));

        Map<String, Object> kpi = new LinkedHashMap<>();
        kpi.put("totalHouseholds", total);
        kpi.put("paidHouseholdsCount", paidCount);
        kpi.put("partiallyPaidHouseholdsCount", Db.longValue(row.get("partiallyPaidHouseholdsCount")));
        kpi.put("unpaidHouseholdsCount", Db.longValue(row.get("unpaidHouseholdsCount")));
        kpi.put("overdueHouseholdsCount", Db.longValue(row.get("overdueHouseholdsCount")));
        kpi.put("totalAmountDue", due);
        kpi.put("totalAmountPaid", paid);
        kpi.put("totalOutstandingAmount", due.subtract(paid));
        kpi.put("completionRate", Db.rate(paid, due));
        kpi.put("householdCompletionRate", Db.rate(paidCount, total));
        kpi.put("receivableCount", Db.longValue(row.get("receivableCount")));
        return kpi;
    }

    /** So sánh tỷ lệ hoàn thành với phạm vi liền trước (kỳ trước / tháng trước / năm trước). */
    private Map<String, Object> comparison(Scope scope, Map<String, Object> kpi, LocalDate today) {
        if (scope.from() == null) {
            return null;
        }
        String label;
        List<Map<String, Object>> previous;
        switch (scope.type()) {
            case "MONTH" -> {
                YearMonth month = YearMonth.from(scope.from()).minusMonths(1);
                label = "Tháng %02d/%d".formatted(month.getMonthValue(), month.getYear());
                previous = periodsBetween(month.atDay(1), month.atEndOfMonth());
            }
            case "YEAR" -> {
                int year = scope.from().getYear() - 1;
                label = "Năm " + year;
                previous = periodsBetween(LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
            }
            default -> {
                previous = periods("""
                        WHERE bp.id = (SELECT b2.id FROM billing_period b2
                                        WHERE b2.start_date < :start
                                        ORDER BY b2.start_date DESC, b2.id DESC LIMIT 1)
                        """, Map.of("start", scope.from()));
                label = previous.isEmpty() ? null : (String) previous.get(0).get("name");
            }
        }
        if (previous.isEmpty()) {
            return null;
        }
        Map<String, Object> previousKpi = kpi(ids(previous), today);
        if (Db.longValue(previousKpi.get("receivableCount")) == 0) {
            return null;
        }
        BigDecimal previousRate = (BigDecimal) previousKpi.get("completionRate");
        Map<String, Object> comparison = new LinkedHashMap<>();
        comparison.put("label", label);
        comparison.put("completionRate", previousRate);
        comparison.put("completionRateChange", ((BigDecimal) kpi.get("completionRate")).subtract(previousRate));
        return comparison;
    }

    private List<Map<String, Object>> byFeeCategory(List<Long> periodIds) {
        if (periodIds.isEmpty()) {
            return List.of();
        }
        List<Map<String, Object>> rows = db.list("""
                SELECT fc.id AS "feeCategoryId", fc.name AS "feeCategoryName",
                       CASE WHEN EXISTS (SELECT 1 FROM utility_rate ur WHERE ur.fee_category_id = fc.id)
                            THEN TRUE ELSE FALSE END AS "isCollectionOnBehalf",
                       SUM(r.amount_due) AS "totalDue",
                       SUM(%s) AS "totalPaid"
                %s
                WHERE r.billing_period_id IN (:periodIds)
                GROUP BY fc.id, fc.name
                ORDER BY SUM(r.amount_due) DESC, fc.id
                """.formatted(PAID, MANDATORY_RECEIVABLES), Map.of("periodIds", periodIds));
        rows.forEach(FeeStatisticsService::completeAmounts);
        return rows;
    }

    /** Dòng tiền thực thu trong một tháng dương lịch, theo hình thức thu. */
    private Map<String, Object> collectionsOfMonth(YearMonth month) {
        List<Map<String, Object>> byMethod = db.list("""
                SELECT pr.payment_method AS "paymentMethod",
                       SUM(pr.total_amount) AS "amount",
                       COUNT(*) AS "receiptCount"
                FROM payment_receipt pr
                WHERE pr.payment_date >= :from AND pr.payment_date <= :to
                GROUP BY pr.payment_method
                ORDER BY pr.payment_method
                """, Map.of("from", month.atDay(1), "to", month.atEndOfMonth()));

        BigDecimal total = BigDecimal.ZERO;
        long count = 0;
        for (Map<String, Object> row : byMethod) {
            row.put("amount", Db.vnd(row.get("amount")));
            total = total.add((BigDecimal) row.get("amount"));
            count += Db.longValue(row.get("receiptCount"));
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("month", month.toString());
        data.put("totalCollected", total);
        data.put("receiptCount", count);
        data.put("byPaymentMethod", byMethod);
        return data;
    }

    // =====================================================================
    // Nợ tồn đọng (dùng chung cho dashboard và báo cáo DEBT_LIST)
    // =====================================================================

    /**
     * Biểu thức "đã thu" của một khoản tại ngày {@code asOf}: ngày hiện tại dùng {@code paid_amount};
     * ngày trong quá khứ tính lại từ các phiếu thu có ngày nộp không muộn hơn ngày đó.
     */
    String paidAsOf(LocalDate asOf, LocalDate today) {
        if (asOf == null || !asOf.isBefore(today)) {
            return PAID;
        }
        return """
                COALESCE((SELECT SUM(d.amount_paid)
                            FROM payment_receipt_detail d
                            JOIN payment_receipt p ON p.id = d.receipt_id
                           WHERE d.receivable_id = r.id AND p.payment_date <= :asOf), 0)""";
    }

    /** Điều kiện lọc các khoản còn nợ tại ngày asOf, kèm bộ lọc loại phí và tầng. */
    String debtFilter(LocalDate asOf, LocalDate today, Long feeCategoryId, Integer floor, Map<String, Object> params) {
        String paid = paidAsOf(asOf, today);
        params.put("asOf", asOf == null ? today : asOf);
        StringBuilder where = new StringBuilder(" WHERE r.amount_due > ").append(paid)
                .append(" AND bp.start_date <= :asOf");
        if (feeCategoryId != null) {
            where.append(" AND r.fee_category_id = :feeCategoryId");
            params.put("feeCategoryId", feeCategoryId);
        }
        if (floor != null) {
            where.append(" AND a.floor = :floor");
            params.put("floor", floor);
        }
        return where.toString();
    }

    /** Tuổi nợ của toàn bộ khoản bắt buộc còn nợ (mọi kỳ) tại ngày asOf. */
    Map<String, Object> debtAging(LocalDate asOf, Long feeCategoryId, Integer floor) {
        LocalDate today = LocalDate.now(clock);
        LocalDate date = asOf == null ? today : asOf;
        Map<String, Object> params = new LinkedHashMap<>();
        String where = debtFilter(date, today, feeCategoryId, floor, params);
        params.put("d30", date.minusDays(30));
        params.put("d60", date.minusDays(60));
        params.put("d90", date.minusDays(90));

        List<Map<String, Object>> rows = db.list("""
                SELECT t.bucket AS "bucket", SUM(t.outstanding) AS "amount",
                       COUNT(DISTINCT t.household_id) AS "householdCount"
                FROM (
                    SELECT r.household_id,
                           r.amount_due - %s AS outstanding,
                           CASE WHEN r.due_date >= :asOf THEN 'NOT_DUE'
                                WHEN r.due_date >= :d30 THEN 'DAYS_1_30'
                                WHEN r.due_date >= :d60 THEN 'DAYS_31_60'
                                WHEN r.due_date >= :d90 THEN 'DAYS_61_90'
                                ELSE 'OVER_90' END AS bucket
                    %s
                    JOIN household h ON h.id = r.household_id
                    LEFT JOIN apartment a ON a.id = h.apartment_id
                    JOIN billing_period bp ON bp.id = r.billing_period_id
                    %s
                ) t
                GROUP BY t.bucket
                """.formatted(paidAsOf(date, today), MANDATORY_RECEIVABLES, where), params);

        Map<String, Map<String, Object>> byBucket = new LinkedHashMap<>();
        rows.forEach(row -> byBucket.put((String) row.get("bucket"), row));

        List<Map<String, Object>> buckets = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (String name : List.of("NOT_DUE", "DAYS_1_30", "DAYS_31_60", "DAYS_61_90", "OVER_90")) {
            Map<String, Object> row = byBucket.get(name);
            Map<String, Object> bucket = new LinkedHashMap<>();
            bucket.put("bucket", name);
            bucket.put("amount", row == null ? BigDecimal.ZERO : Db.vnd(row.get("amount")));
            bucket.put("householdCount", row == null ? 0L : Db.longValue(row.get("householdCount")));
            total = total.add((BigDecimal) bucket.get("amount"));
            buckets.add(bucket);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalOutstanding", total);
        data.put("buckets", buckets);
        return data;
    }

    /** Các hộ còn nợ khoản bắt buộc, cộng dồn mọi kỳ, nợ nhiều nhất trước. */
    List<Map<String, Object>> debtors(LocalDate asOf, Long feeCategoryId, Integer floor, Integer limit) {
        LocalDate today = LocalDate.now(clock);
        LocalDate date = asOf == null ? today : asOf;
        Map<String, Object> params = new LinkedHashMap<>();
        String where = debtFilter(date, today, feeCategoryId, floor, params);
        String outstanding = "r.amount_due - " + paidAsOf(date, today);

        String sql = """
                SELECT h.id AS "householdId", h.household_code AS "householdCode",
                       a.apartment_no AS "apartmentNo", a.floor AS "floor",
                       %s AS "headFullName", %s AS "phone",
                       SUM(%s) AS "totalOutstanding",
                       COUNT(DISTINCT CASE WHEN r.due_date < :asOf THEN r.billing_period_id END)
                           AS "overduePeriodsCount",
                       MIN(r.due_date) AS "oldestDueDate"
                %s
                JOIN household h ON h.id = r.household_id
                LEFT JOIN apartment a ON a.id = h.apartment_id
                JOIN billing_period bp ON bp.id = r.billing_period_id
                %s
                GROUP BY h.id, h.household_code, a.apartment_no, a.floor
                ORDER BY SUM(%s) DESC, h.household_code
                """.formatted(HEAD_NAME, HEAD_PHONE, outstanding, MANDATORY_RECEIVABLES, where, outstanding);
        if (limit != null) {
            sql += " LIMIT :limit";
            params.put("limit", limit);
        }

        List<Map<String, Object>> rows = db.list(sql, params);
        for (Map<String, Object> row : rows) {
            row.put("totalOutstanding", Db.vnd(row.get("totalOutstanding")));
            LocalDate oldest = (LocalDate) row.get("oldestDueDate");
            row.put("maxOverdueDays", oldest == null ? 0 : Math.max(ChronoUnit.DAYS.between(oldest, date), 0));
        }
        return rows;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> topDebtors(Integer limit) {
        int effective = limit == null ? 10 : limit;
        if (effective < 1 || effective > 50) {
            throw new AppValidationException(Map.of("limit", "Số lượng phải từ 1 đến 50"));
        }
        List<Map<String, Object>> rows = debtors(null, null, null, effective);
        rows.forEach(row -> row.remove("floor"));
        return rows;
    }

    // =====================================================================
    // GET /dashboard/fee-statistics
    // =====================================================================

    /** Thống kê theo tháng (đủ 12 tháng của năm) hoặc theo năm; điểm không có dữ liệu vẫn có mặt với số 0. */
    @Transactional(readOnly = true)
    public Map<String, Object> statistics(
            StatisticGranularity granularity,
            Integer year,
            Integer fromYear,
            Integer toYear
    ) {
        if (granularity == null) {
            throw new AppValidationException(Map.of("granularity", "Vui lòng chọn thống kê theo tháng hoặc năm"));
        }
        LocalDate today = LocalDate.now(clock);
        List<Map<String, Object>> items = new ArrayList<>();
        LocalDate from;
        LocalDate to;

        if (granularity == StatisticGranularity.MONTH) {
            int y = year == null ? today.getYear() : year;
            if (y < 2000 || y > 2100) {
                throw new AppValidationException(Map.of("year", "Năm không hợp lệ"));
            }
            from = LocalDate.of(y, 1, 1);
            to = LocalDate.of(y, 12, 31);
            for (int m = 1; m <= 12; m++) {
                items.add(point("%02d/%d".formatted(m, y), y, m));
            }
        } else {
            int end = toYear == null ? today.getYear() : toYear;
            int start = fromYear == null ? end - 4 : fromYear;
            Map<String, String> errors = new LinkedHashMap<>();
            if (start > end) {
                errors.put("fromYear", "Năm bắt đầu phải nhỏ hơn hoặc bằng năm kết thúc");
            } else if (end - start + 1 > 10) {
                errors.put("toYear", "Khoảng thống kê tối đa 10 năm");
            }
            if (start < 2000 || end > 2100) {
                errors.put("fromYear", "Năm không hợp lệ");
            }
            if (!errors.isEmpty()) {
                throw new AppValidationException("Khoảng năm không hợp lệ", errors);
            }
            from = LocalDate.of(start, 1, 1);
            to = LocalDate.of(end, 12, 31);
            for (int y = start; y <= end; y++) {
                items.add(point(String.valueOf(y), y, null));
            }
        }

        BigDecimal totalDue = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;
        for (Map<String, Object> period : periodTotals(from, to, null)) {
            LocalDate start = (LocalDate) period.get("startDate");
            int index = granularity == StatisticGranularity.MONTH
                    ? start.getMonthValue() - 1
                    : start.getYear() - from.getYear();
            Map<String, Object> item = items.get(index);
            item.put("periodCount", (int) item.get("periodCount") + 1);
            item.put("totalAmountDue", ((BigDecimal) item.get("totalAmountDue")).add(Db.vnd(period.get("due"))));
            item.put("totalAmountPaid", ((BigDecimal) item.get("totalAmountPaid")).add(Db.vnd(period.get("paid"))));
            totalDue = totalDue.add(Db.vnd(period.get("due")));
            totalPaid = totalPaid.add(Db.vnd(period.get("paid")));
        }
        items.forEach(FeeStatisticsService::completeTotals);

        Map<String, Object> totals = new LinkedHashMap<>();
        totals.put("totalAmountDue", totalDue);
        totals.put("totalAmountPaid", totalPaid);
        completeTotals(totals);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("granularity", granularity.name());
        data.put("asOfDate", today);
        data.put("items", items);
        data.put("totals", totals);
        return data;
    }

    /** Phải thu và đã thu (khoản bắt buộc) của từng kỳ có ngày bắt đầu trong khoảng. */
    List<Map<String, Object>> periodTotals(LocalDate from, LocalDate to, Long feeCategoryId) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("from", from);
        params.put("to", to);
        String feeFilter = "";
        if (feeCategoryId != null) {
            feeFilter = " AND r.fee_category_id = :feeCategoryId";
            params.put("feeCategoryId", feeCategoryId);
        }
        return db.list("""
                SELECT bp.id AS "id", bp.code AS "code", bp.name AS "name", bp.start_date AS "startDate",
                       COALESCE(SUM(CASE WHEN fc.id IS NOT NULL THEN r.amount_due ELSE 0 END), 0) AS "due",
                       COALESCE(SUM(CASE WHEN fc.id IS NOT NULL THEN %s ELSE 0 END), 0) AS "paid"
                FROM billing_period bp
                LEFT JOIN receivable r ON r.billing_period_id = bp.id %s
                LEFT JOIN fee_category fc ON fc.id = r.fee_category_id AND fc.fee_kind = 'MANDATORY'
                WHERE bp.start_date >= :from AND bp.start_date <= :to
                GROUP BY bp.id, bp.code, bp.name, bp.start_date
                ORDER BY bp.start_date, bp.id
                """.formatted(PAID, feeFilter), params);
    }

    private static Map<String, Object> point(String label, int year, Integer month) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("label", label);
        item.put("year", year);
        if (month != null) {
            item.put("month", month);
        }
        item.put("periodCount", 0);
        item.put("totalAmountDue", BigDecimal.ZERO);
        item.put("totalAmountPaid", BigDecimal.ZERO);
        return item;
    }

    /** Bổ sung còn nợ và tỷ lệ hoàn thành cho một dòng có totalAmountDue/totalAmountPaid. */
    static void completeTotals(Map<String, Object> row) {
        BigDecimal due = Db.vnd(row.get("totalAmountDue"));
        BigDecimal paid = Db.vnd(row.get("totalAmountPaid"));
        row.put("totalAmountDue", due);
        row.put("totalAmountPaid", paid);
        row.put("totalOutstandingAmount", due.subtract(paid));
        row.put("completionRate", Db.rate(paid, due));
    }

    /** Bổ sung còn nợ và tỷ lệ hoàn thành cho một dòng có totalDue/totalPaid. */
    static void completeAmounts(Map<String, Object> row) {
        BigDecimal due = Db.vnd(row.get("totalDue"));
        BigDecimal paid = Db.vnd(row.get("totalPaid"));
        row.put("totalDue", due);
        row.put("totalPaid", paid);
        row.put("outstanding", due.subtract(paid));
        row.put("completionRate", Db.rate(paid, due));
    }

    static List<Long> ids(List<Map<String, Object>> rows) {
        return rows.stream().map(row -> Db.longValue(row.get("id"))).toList();
    }

    /** Phạm vi thống kê đã xác định. */
    record Scope(String type, String label, LocalDate from, LocalDate to, List<Map<String, Object>> periods) {

        List<Long> periodIds() {
            return ids(periods);
        }

        Map<String, Object> toMap() {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("type", type);
            map.put("label", label);
            map.put("fromDate", from);
            map.put("toDate", to);
            map.put("billingPeriods", periods);
            return map;
        }
    }
}
