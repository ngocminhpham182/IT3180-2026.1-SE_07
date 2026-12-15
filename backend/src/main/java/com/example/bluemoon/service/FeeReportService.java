package com.example.bluemoon.service;

import com.example.bluemoon.exception.ApiBusinessException;
import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.ExportFormat;
import com.example.bluemoon.model.enums.FeeReportType;
import com.example.bluemoon.service.export.ExportFile;
import com.example.bluemoon.service.export.ExportService;
import com.example.bluemoon.service.export.ReportDocument;
import com.example.bluemoon.support.Db;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * US-35: lập báo cáo thu phí và xuất Excel/PDF.
 * <p>
 * Số liệu tính trực tiếp từ bảng gốc tại thời điểm lập, dùng chung quy tắc với US-34. Trước khi trả
 * kết quả, báo cáo được đối soát với giao dịch gốc (AC5); nếu lệch thì ghi log lỗi và từ chối trả số liệu.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeeReportService {

    private static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Set<String> PAYMENT_STATUSES =
            Set.of("ALL", "PAID", "PARTIALLY_PAID", "UNPAID", "OVERDUE");
    private static final Set<String> PAYMENT_METHODS = Set.of("CASH", "TRANSFER");

    private final Db db;
    private final Clock clock;
    private final FeeStatisticsService statistics;
    private final ExportService exportService;
    private final ReportAccessLogService accessLogService;

    /** Bộ tham số của một lần lập báo cáo (màn hình và file xuất dùng chung để khớp nhau). */
    public record Query(
            FeeReportType reportType,
            LocalDate fromDate,
            LocalDate toDate,
            LocalDate asOfDate,
            Long feeCategoryId,
            String paymentStatus,
            String paymentMethod,
            Integer floor
    ) {
    }

    /** Báo cáo đã lập: phần đầu, tổng hợp và toàn bộ dòng chi tiết. */
    private record Report(Map<String, Object> head, List<Map<String, Object>> rows, Query query) {
    }

    // =====================================================================
    // API
    // =====================================================================

    @Transactional(readOnly = true)
    public Map<String, Object> generate(Query raw, Integer page, Integer size, AppUser currentUser) {
        Report report = build(raw, currentUser);
        Map<String, Object> data = new LinkedHashMap<>(report.head());
        data.put("rows", Db.pageOf(report.rows(), page, size));
        return data;
    }

    @Transactional
    public ExportFile export(Query raw, ExportFormat format, AppUser currentUser) {
        if (format != ExportFormat.XLSX && format != ExportFormat.PDF) {
            throw new AppValidationException(Map.of("format", "Định dạng xuất phải là XLSX hoặc PDF"));
        }
        Report report = build(raw, currentUser);
        exportService.checkRowLimit(report.rows().size());

        ReportDocument document = toDocument(report);
        byte[] content = exportService.render(document, format);

        Query query = report.query();
        Map<String, Object> params = new LinkedHashMap<>((Map<String, Object>) filtersOf(query));
        params.put("reportType", query.reportType().name());
        long logId = accessLogService.log(
                "FEE_" + query.reportType().name(), "EXPORT", format, null,
                params, report.rows().size(), null, null, currentUser
        );

        LocalDate today = LocalDate.now(clock);
        String range = query.reportType() == FeeReportType.DEBT_LIST
                ? ""
                : ExportService.stamp(query.fromDate()) + "-" + ExportService.stamp(query.toDate()) + "_";
        String base = switch (query.reportType()) {
            case FEE_SUMMARY -> "BaoCaoTongHopThuPhi_";
            case HOUSEHOLD_DETAIL -> "BaoCaoChiTietTheoHo_";
            case RECEIPT_LIST -> "BangKePhieuThu_";
            case DEBT_LIST -> "DanhSachNoDong_";
        };
        String filename = base + range + ExportService.stamp(today) + "." + format.name().toLowerCase();
        return new ExportFile(content, filename, format, logId, null);
    }

    // =====================================================================
    // Lập báo cáo
    // =====================================================================

    private Report build(Query raw, AppUser currentUser) {
        Query query = validate(raw);
        Map<String, Object> head = new LinkedHashMap<>();
        head.put("reportType", query.reportType().name());
        head.put("title", title(query));
        head.put("generatedAt", Instant.now(clock));
        head.put("generatedBy", currentUser.getFullName());
        head.put("filters", filtersOf(query));

        List<Map<String, Object>> rows = switch (query.reportType()) {
            case FEE_SUMMARY -> feeSummary(query, head);
            case HOUSEHOLD_DETAIL -> householdDetail(query, head);
            case RECEIPT_LIST -> receiptList(query, head);
            case DEBT_LIST -> debtList(query, head);
        };

        @SuppressWarnings("unchecked")
        Map<String, Object> reconciliation = (Map<String, Object>) head.get("reconciliation");
        if (reconciliation != null && !Boolean.TRUE.equals(reconciliation.get("matched"))) {
            log.error("Fee report reconciliation mismatch: type={}, filters={}, reconciliation={}",
                    query.reportType(), head.get("filters"), reconciliation);
            throw new ApiBusinessException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "REPORT_RECONCILIATION_FAILED",
                    "Số liệu báo cáo không khớp với giao dịch thu phí gốc. Vui lòng liên hệ quản trị hệ thống.",
                    null
            );
        }
        boolean empty = rows.isEmpty();
        head.put("empty", empty);
        return new Report(head, rows, query);
    }

    /** AC3: kiểm tra khoảng thời gian và các bộ lọc; trả về bộ tham số đã chuẩn hóa. */
    private Query validate(Query q) {
        FeeReportType type = q.reportType() == null ? FeeReportType.FEE_SUMMARY : q.reportType();
        LocalDate today = LocalDate.now(clock);
        Map<String, String> errors = new LinkedHashMap<>();
        String message = "Dữ liệu không hợp lệ";

        LocalDate asOf = null;
        if (type == FeeReportType.DEBT_LIST) {
            asOf = q.asOfDate() == null ? today : q.asOfDate();
            if (asOf.isAfter(today)) {
                errors.put("asOfDate", "Ngày chốt nợ không được ở tương lai");
            }
        } else if (q.fromDate() == null || q.toDate() == null) {
            message = "Vui lòng chọn khoảng thời gian báo cáo";
            if (q.fromDate() == null) {
                errors.put("fromDate", "Vui lòng chọn ngày bắt đầu");
            }
            if (q.toDate() == null) {
                errors.put("toDate", "Vui lòng chọn ngày kết thúc");
            }
        } else if (q.fromDate().isAfter(q.toDate())) {
            message = "Khoảng thời gian không hợp lệ, vui lòng chọn lại";
            errors.put("fromDate", "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc");
        } else if (ChronoUnit.DAYS.between(q.fromDate(), q.toDate()) + 1 > 366) {
            message = "Khoảng thời gian không hợp lệ, vui lòng chọn lại";
            errors.put("toDate", "Khoảng thời gian tối đa 366 ngày");
        }

        String paymentStatus = Db.hasText(q.paymentStatus()) ? q.paymentStatus().trim().toUpperCase() : "ALL";
        if (!PAYMENT_STATUSES.contains(paymentStatus)) {
            errors.put("paymentStatus", "Trạng thái thanh toán không hợp lệ");
        }
        String paymentMethod = Db.hasText(q.paymentMethod()) ? q.paymentMethod().trim().toUpperCase() : null;
        if (paymentMethod != null && !PAYMENT_METHODS.contains(paymentMethod)) {
            errors.put("paymentMethod", "Hình thức thu không hợp lệ");
        }
        if (!errors.isEmpty()) {
            throw new AppValidationException(message, errors);
        }
        return new Query(type, q.fromDate(), q.toDate(), asOf, q.feeCategoryId(), paymentStatus, paymentMethod, q.floor());
    }

    private static Map<String, Object> filtersOf(Query q) {
        Map<String, Object> filters = new LinkedHashMap<>();
        switch (q.reportType()) {
            case FEE_SUMMARY -> {
                filters.put("fromDate", q.fromDate());
                filters.put("toDate", q.toDate());
                filters.put("feeCategoryId", q.feeCategoryId());
            }
            case HOUSEHOLD_DETAIL -> {
                filters.put("fromDate", q.fromDate());
                filters.put("toDate", q.toDate());
                filters.put("feeCategoryId", q.feeCategoryId());
                filters.put("paymentStatus", q.paymentStatus());
                filters.put("floor", q.floor());
            }
            case RECEIPT_LIST -> {
                filters.put("fromDate", q.fromDate());
                filters.put("toDate", q.toDate());
                filters.put("paymentMethod", q.paymentMethod());
            }
            case DEBT_LIST -> {
                filters.put("asOfDate", q.asOfDate());
                filters.put("feeCategoryId", q.feeCategoryId());
                filters.put("floor", q.floor());
            }
        }
        return filters;
    }

    private static String title(Query q) {
        String range = q.fromDate() == null ? "" : " TỪ " + q.fromDate().format(DMY) + " ĐẾN " + q.toDate().format(DMY);
        return switch (q.reportType()) {
            case FEE_SUMMARY -> "BÁO CÁO TỔNG HỢP THU PHÍ" + range;
            case HOUSEHOLD_DETAIL -> "BÁO CÁO CHI TIẾT THU PHÍ THEO HỘ" + range;
            case RECEIPT_LIST -> "BẢNG KÊ PHIẾU THU" + range;
            case DEBT_LIST -> "DANH SÁCH NỢ ĐỌNG TÍNH ĐẾN NGÀY " + q.asOfDate().format(DMY);
        };
    }

    // ----- FEE_SUMMARY -----

    private List<Map<String, Object>> feeSummary(Query q, Map<String, Object> head) {
        List<Map<String, Object>> periods = statistics.periodsBetween(q.fromDate(), q.toDate());
        List<Long> periodIds = FeeStatisticsService.ids(periods);

        List<Map<String, Object>> rows = new ArrayList<>();
        long households = 0;
        long receivableCount = 0;
        BigDecimal detailTotal = BigDecimal.ZERO;

        if (!periodIds.isEmpty()) {
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("periodIds", periodIds);
            String feeFilter = feeFilter(q, params);

            rows = db.list("""
                    SELECT fc.id AS "feeCategoryId", fc.name AS "feeCategoryName", fc.fee_kind AS "feeKind",
                           COUNT(DISTINCT r.household_id) AS "householdCount",
                           SUM(r.amount_due) AS "totalDue",
                           SUM(COALESCE(r.paid_amount, 0)) AS "totalPaid"
                    FROM receivable r
                    JOIN fee_category fc ON fc.id = r.fee_category_id
                    WHERE r.billing_period_id IN (:periodIds) %s
                    GROUP BY fc.id, fc.name, fc.fee_kind
                    ORDER BY CASE WHEN fc.fee_kind = 'MANDATORY' THEN 0 ELSE 1 END, SUM(r.amount_due) DESC, fc.id
                    """.formatted(feeFilter), params);

            Map<String, Object> counts = db.single("""
                    SELECT COUNT(DISTINCT r.household_id) AS "households", COUNT(*) AS "receivables",
                           COALESCE((SELECT SUM(d.amount_paid)
                                       FROM payment_receipt_detail d
                                       JOIN receivable r2 ON r2.id = d.receivable_id
                                       JOIN fee_category fc2 ON fc2.id = r2.fee_category_id
                                                            AND fc2.fee_kind = 'MANDATORY'
                                      WHERE r2.billing_period_id IN (:periodIds) %s), 0) AS "detailTotal"
                    %s
                    WHERE r.billing_period_id IN (:periodIds) %s
                    """.formatted(feeFilter.replace("r.", "r2."), FeeStatisticsService.MANDATORY_RECEIVABLES, feeFilter),
                    params);
            households = Db.longValue(counts.get("households"));
            receivableCount = Db.longValue(counts.get("receivables"));
            detailTotal = Db.vnd(counts.get("detailTotal"));
        }

        BigDecimal totalDue = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;
        for (Map<String, Object> row : rows) {
            if ("MANDATORY".equals(row.get("feeKind"))) {
                FeeStatisticsService.completeAmounts(row);
                totalDue = totalDue.add((BigDecimal) row.get("totalDue"));
                totalPaid = totalPaid.add((BigDecimal) row.get("totalPaid"));
            } else {
                // Khoản tự nguyện chỉ liệt kê số đã thu, không tính phải thu/dư nợ và không cộng vào tổng.
                row.put("totalPaid", Db.vnd(row.get("totalPaid")));
                row.put("totalDue", null);
                row.put("outstanding", null);
                row.put("completionRate", null);
            }
        }

        // Tổng hợp theo tháng tính bằng truy vấn riêng theo kỳ, dùng để đối soát chéo với tổng các dòng.
        Map<String, Map<String, Object>> months = new LinkedHashMap<>();
        BigDecimal periodDue = BigDecimal.ZERO;
        BigDecimal periodPaid = BigDecimal.ZERO;
        for (Map<String, Object> period : statistics.periodTotals(q.fromDate(), q.toDate(), q.feeCategoryId())) {
            LocalDate start = (LocalDate) period.get("startDate");
            String label = "%02d/%d".formatted(start.getMonthValue(), start.getYear());
            Map<String, Object> month = months.computeIfAbsent(label, key -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("label", key);
                item.put("totalAmountDue", BigDecimal.ZERO);
                item.put("totalAmountPaid", BigDecimal.ZERO);
                return item;
            });
            month.put("totalAmountDue", ((BigDecimal) month.get("totalAmountDue")).add(Db.vnd(period.get("due"))));
            month.put("totalAmountPaid", ((BigDecimal) month.get("totalAmountPaid")).add(Db.vnd(period.get("paid"))));
            periodDue = periodDue.add(Db.vnd(period.get("due")));
            periodPaid = periodPaid.add(Db.vnd(period.get("paid")));
        }
        months.values().forEach(FeeStatisticsService::completeTotals);

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("billingPeriods", periods.stream().map(period -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", period.get("id"));
            item.put("code", period.get("code"));
            item.put("name", period.get("name"));
            return item;
        }).toList());
        summary.put("totalHouseholds", households);
        summary.put("totalAmountDue", periodDue);
        summary.put("totalAmountPaid", periodPaid);
        FeeStatisticsService.completeTotals(summary);

        Map<String, Object> reconciliation = new LinkedHashMap<>();
        reconciliation.put("receivableCount", receivableCount);
        reconciliation.put("receiptDetailTotal", detailTotal);
        reconciliation.put("rowsTotalDue", totalDue);
        reconciliation.put("rowsTotalPaid", totalPaid);
        reconciliation.put("matched", totalDue.compareTo(periodDue) == 0
                && totalPaid.compareTo(periodPaid) == 0
                && detailTotal.compareTo(periodPaid) == 0);

        head.put("summary", summary);
        head.put("byMonth", new ArrayList<>(months.values()));
        head.put("reconciliation", reconciliation);
        return rows;
    }

    private static String feeFilter(Query q, Map<String, Object> params) {
        if (q.feeCategoryId() == null) {
            return "";
        }
        params.put("feeCategoryId", q.feeCategoryId());
        return " AND r.fee_category_id = :feeCategoryId";
    }

    // ----- HOUSEHOLD_DETAIL -----

    private List<Map<String, Object>> householdDetail(Query q, Map<String, Object> head) {
        List<Map<String, Object>> periods = statistics.periodsBetween(q.fromDate(), q.toDate());
        List<Long> periodIds = FeeStatisticsService.ids(periods);
        LocalDate today = LocalDate.now(clock);

        List<Map<String, Object>> rows = new ArrayList<>();
        BigDecimal detailTotal = BigDecimal.ZERO;
        long receivableCount = 0;

        if (!periodIds.isEmpty()) {
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("periodIds", periodIds);
            String filter = feeFilter(q, params);
            if (q.floor() != null) {
                filter += " AND a.floor = :floor";
                params.put("floor", q.floor());
            }

            List<Map<String, Object>> items = db.list("""
                    SELECT h.id AS "householdId", h.household_code AS "householdCode",
                           a.apartment_no AS "apartmentNo", a.floor AS "floor",
                           %s AS "headFullName", %s AS "phone",
                           r.id AS "receivableId", bp.code AS "billingPeriodCode", fc.name AS "feeCategoryName",
                           r.amount_due AS "amountDue", %s AS "paidAmount", r.due_date AS "dueDate",
                           (SELECT MAX(p.payment_date)
                              FROM payment_receipt_detail d
                              JOIN payment_receipt p ON p.id = d.receipt_id
                             WHERE d.receivable_id = r.id) AS "lastPaymentDate",
                           COALESCE((SELECT SUM(d.amount_paid) FROM payment_receipt_detail d
                                      WHERE d.receivable_id = r.id), 0) AS "detailPaid"
                    %s
                    JOIN household h ON h.id = r.household_id
                    LEFT JOIN apartment a ON a.id = h.apartment_id
                    JOIN billing_period bp ON bp.id = r.billing_period_id
                    WHERE r.billing_period_id IN (:periodIds) %s
                    ORDER BY h.household_code, h.id, bp.start_date, fc.id
                    """.formatted(FeeStatisticsService.HEAD_NAME, FeeStatisticsService.HEAD_PHONE,
                    FeeStatisticsService.PAID, FeeStatisticsService.MANDATORY_RECEIVABLES, filter), params);

            Map<Object, Map<String, Object>> byHousehold = new LinkedHashMap<>();
            Map<Object, BigDecimal> detailByHousehold = new LinkedHashMap<>();
            for (Map<String, Object> item : items) {
                Object householdId = item.get("householdId");
                Map<String, Object> row = byHousehold.computeIfAbsent(householdId, key -> {
                    Map<String, Object> created = new LinkedHashMap<>();
                    for (String field : List.of("householdId", "householdCode", "apartmentNo", "floor",
                            "headFullName", "phone")) {
                        created.put(field, item.get(field));
                    }
                    created.put("totalDue", BigDecimal.ZERO);
                    created.put("totalPaid", BigDecimal.ZERO);
                    created.put("outstanding", BigDecimal.ZERO);
                    created.put("status", "UNPAID");
                    created.put("isOverdue", false);
                    created.put("lastPaymentDate", null);
                    created.put("items", new ArrayList<Map<String, Object>>());
                    return created;
                });
                BigDecimal due = Db.vnd(item.get("amountDue"));
                BigDecimal paid = Db.vnd(item.get("paidAmount"));
                row.put("totalDue", ((BigDecimal) row.get("totalDue")).add(due));
                row.put("totalPaid", ((BigDecimal) row.get("totalPaid")).add(paid));
                if (due.compareTo(paid) > 0 && ((LocalDate) item.get("dueDate")).isBefore(today)) {
                    row.put("isOverdue", true);
                }
                LocalDate lastPayment = (LocalDate) item.get("lastPaymentDate");
                LocalDate current = (LocalDate) row.get("lastPaymentDate");
                if (lastPayment != null && (current == null || lastPayment.isAfter(current))) {
                    row.put("lastPaymentDate", lastPayment);
                }
                Map<String, Object> line = new LinkedHashMap<>();
                line.put("billingPeriodCode", item.get("billingPeriodCode"));
                line.put("feeCategoryName", item.get("feeCategoryName"));
                line.put("amountDue", due);
                line.put("paidAmount", paid);
                line.put("outstanding", due.subtract(paid));
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> lines = (List<Map<String, Object>>) row.get("items");
                lines.add(line);
                detailByHousehold.merge(householdId, Db.vnd(item.get("detailPaid")), BigDecimal::add);
            }

            for (Map<String, Object> row : byHousehold.values()) {
                BigDecimal due = (BigDecimal) row.get("totalDue");
                BigDecimal paid = (BigDecimal) row.get("totalPaid");
                row.put("outstanding", due.subtract(paid));
                String status = paid.compareTo(due) >= 0 ? "PAID" : paid.signum() > 0 ? "PARTIALLY_PAID" : "UNPAID";
                row.put("status", status);
                boolean keep = switch (q.paymentStatus()) {
                    case "ALL" -> true;
                    case "OVERDUE" -> Boolean.TRUE.equals(row.get("isOverdue"));
                    default -> q.paymentStatus().equals(status);
                };
                if (keep) {
                    rows.add(row);
                    detailTotal = detailTotal.add(detailByHousehold.get(row.get("householdId")));
                    receivableCount += ((List<?>) row.get("items")).size();
                }
            }
        }

        BigDecimal totalDue = sum(rows, "totalDue");
        BigDecimal totalPaid = sum(rows, "totalPaid");
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("billingPeriods", periods.stream().map(period -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", period.get("id"));
            item.put("code", period.get("code"));
            item.put("name", period.get("name"));
            return item;
        }).toList());
        summary.put("totalHouseholds", rows.size());
        summary.put("totalAmountDue", totalDue);
        summary.put("totalAmountPaid", totalPaid);
        FeeStatisticsService.completeTotals(summary);
        summary.put("paidHouseholdsCount", countStatus(rows, "PAID"));
        summary.put("partiallyPaidHouseholdsCount", countStatus(rows, "PARTIALLY_PAID"));
        summary.put("unpaidHouseholdsCount", countStatus(rows, "UNPAID"));

        Map<String, Object> reconciliation = new LinkedHashMap<>();
        reconciliation.put("receivableCount", receivableCount);
        reconciliation.put("receiptDetailTotal", detailTotal);
        reconciliation.put("rowsTotalDue", totalDue);
        reconciliation.put("rowsTotalPaid", totalPaid);
        reconciliation.put("matched", detailTotal.compareTo(totalPaid) == 0);

        head.put("summary", summary);
        head.put("reconciliation", reconciliation);
        return rows;
    }

    // ----- RECEIPT_LIST -----

    private List<Map<String, Object>> receiptList(Query q, Map<String, Object> head) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("from", q.fromDate());
        params.put("to", q.toDate());
        String filter = "";
        if (q.paymentMethod() != null) {
            filter = " AND pr.payment_method = :paymentMethod";
            params.put("paymentMethod", q.paymentMethod());
        }

        List<Map<String, Object>> rows = db.list("""
                SELECT pr.id AS "receiptId", pr.receipt_code AS "receiptCode", pr.payment_date AS "paymentDate",
                       h.household_code AS "householdCode", a.apartment_no AS "apartmentNo",
                       %s AS "payerHeadName", pr.total_amount AS "totalAmount",
                       pr.payment_method AS "paymentMethod", u.full_name AS "collectorName", pr.note AS "note",
                       COALESCE((SELECT SUM(d.amount_paid) FROM payment_receipt_detail d
                                  WHERE d.receipt_id = pr.id), 0) AS "detailTotal"
                FROM payment_receipt pr
                JOIN household h ON h.id = pr.household_id
                LEFT JOIN apartment a ON a.id = h.apartment_id
                JOIN app_user u ON u.id = pr.created_by
                WHERE pr.payment_date >= :from AND pr.payment_date <= :to %s
                ORDER BY pr.payment_date, pr.id
                """.formatted(FeeStatisticsService.HEAD_NAME, filter), params);

        BigDecimal total = BigDecimal.ZERO;
        BigDecimal detailTotal = BigDecimal.ZERO;
        Map<String, Map<String, Object>> byMethod = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            BigDecimal amount = Db.vnd(row.get("totalAmount"));
            row.put("totalAmount", amount);
            total = total.add(amount);
            detailTotal = detailTotal.add(Db.vnd(row.remove("detailTotal")));
            Map<String, Object> method = byMethod.computeIfAbsent((String) row.get("paymentMethod"), key -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("paymentMethod", key);
                item.put("amount", BigDecimal.ZERO);
                item.put("receiptCount", 0L);
                return item;
            });
            method.put("amount", ((BigDecimal) method.get("amount")).add(amount));
            method.put("receiptCount", (long) method.get("receiptCount") + 1);
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("receiptCount", rows.size());
        summary.put("totalCollected", total);
        summary.put("byPaymentMethod", new ArrayList<>(byMethod.values()));

        Map<String, Object> reconciliation = new LinkedHashMap<>();
        reconciliation.put("receiptCount", rows.size());
        reconciliation.put("receiptDetailTotal", detailTotal);
        reconciliation.put("rowsTotalPaid", total);
        reconciliation.put("matched", detailTotal.compareTo(total) == 0);

        head.put("summary", summary);
        head.put("reconciliation", reconciliation);
        return rows;
    }

    // ----- DEBT_LIST -----

    private List<Map<String, Object>> debtList(Query q, Map<String, Object> head) {
        LocalDate today = LocalDate.now(clock);
        List<Map<String, Object>> rows = statistics.debtors(q.asOfDate(), q.feeCategoryId(), q.floor(), null);

        Map<String, Object> params = new LinkedHashMap<>();
        String where = statistics.debtFilter(q.asOfDate(), today, q.feeCategoryId(), q.floor(), params);
        String outstanding = "r.amount_due - " + statistics.paidAsOf(q.asOfDate(), today);
        List<Map<String, Object>> byPeriod = db.list("""
                SELECT r.household_id AS "householdId", bp.code AS "billingPeriodCode",
                       SUM(%s) AS "outstanding"
                %s
                JOIN household h ON h.id = r.household_id
                JOIN billing_period bp ON bp.id = r.billing_period_id
                %s
                GROUP BY r.household_id, bp.id, bp.code, bp.start_date
                ORDER BY bp.start_date, bp.id
                """.formatted(outstanding, FeeStatisticsService.MANDATORY_RECEIVABLES, where), params);

        Map<Object, List<Map<String, Object>>> periodsByHousehold = new LinkedHashMap<>();
        for (Map<String, Object> row : byPeriod) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("billingPeriodCode", row.get("billingPeriodCode"));
            item.put("outstanding", Db.vnd(row.get("outstanding")));
            periodsByHousehold.computeIfAbsent(row.get("householdId"), key -> new ArrayList<>()).add(item);
        }
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal periodTotal = BigDecimal.ZERO;
        for (Map<String, Object> row : rows) {
            List<Map<String, Object>> periods = periodsByHousehold.getOrDefault(row.get("householdId"), List.of());
            row.put("periods", periods);
            total = total.add((BigDecimal) row.get("totalOutstanding"));
            periodTotal = periodTotal.add(sum(periods, "outstanding"));
        }

        Map<String, Object> aging = statistics.debtAging(q.asOfDate(), q.feeCategoryId(), q.floor());
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("asOfDate", q.asOfDate());
        summary.put("debtorHouseholdsCount", rows.size());
        summary.put("totalOutstanding", total);
        summary.put("buckets", aging.get("buckets"));

        Map<String, Object> reconciliation = new LinkedHashMap<>();
        reconciliation.put("rowsTotalOutstanding", total);
        reconciliation.put("periodsTotalOutstanding", periodTotal);
        reconciliation.put("agingTotalOutstanding", aging.get("totalOutstanding"));
        reconciliation.put("matched", total.compareTo(periodTotal) == 0
                && total.compareTo((BigDecimal) aging.get("totalOutstanding")) == 0);

        head.put("summary", summary);
        head.put("reconciliation", reconciliation);
        return rows;
    }

    private static BigDecimal sum(List<Map<String, Object>> rows, String key) {
        BigDecimal total = BigDecimal.ZERO;
        for (Map<String, Object> row : rows) {
            total = total.add(Db.decimal(row.get(key)));
        }
        return total;
    }

    private static long countStatus(List<Map<String, Object>> rows, String status) {
        return rows.stream().filter(row -> status.equals(row.get("status"))).count();
    }

    // =====================================================================
    // Bố cục file xuất
    // =====================================================================

    @SuppressWarnings("unchecked")
    private ReportDocument toDocument(Report report) {
        Map<String, Object> head = report.head();
        Map<String, Object> summary = (Map<String, Object>) head.get("summary");
        Query q = report.query();

        ReportDocument document = new ReportDocument();
        document.title = (String) head.get("title");
        document.subtitles.add("Thời điểm lập: " + DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
                .format(((Instant) head.get("generatedAt")).atZone(com.example.bluemoon.config.TimeConfig.BUSINESS_ZONE))
                + " – Người lập: " + head.get("generatedBy"));
        document.signatures = List.of("Người lập biểu", "Kế toán", "Trưởng Ban quản trị");
        document.landscape = true;

        switch (q.reportType()) {
            case FEE_SUMMARY -> {
                document.fields("Tổng hợp", totalsFields(summary, true));
                List<Map<String, Object>> byMonth = (List<Map<String, Object>>) head.get("byMonth");
                document.table("Theo tháng", null,
                        List.of("Tháng", "Phải thu", "Đã thu", "Còn nợ", "Tỷ lệ (%)"),
                        table(byMonth, "label", "totalAmountDue", "totalAmountPaid", "totalOutstandingAmount",
                                "completionRate"),
                        List.of(1, 2, 3));
                List<List<Object>> lines = new ArrayList<>();
                int index = 1;
                for (Map<String, Object> row : report.rows()) {
                    lines.add(Arrays.asList(index++, row.get("feeCategoryName"),
                            "MANDATORY".equals(row.get("feeKind")) ? "Bắt buộc" : "Tự nguyện",
                            row.get("householdCount"), row.get("totalDue"), row.get("totalPaid"),
                            row.get("outstanding"), row.get("completionRate")));
                }
                document.table("Chi tiết theo loại phí", "ChiTiet",
                        List.of("STT", "Loại phí", "Tính chất", "Số hộ", "Phải thu", "Đã thu", "Còn nợ", "Tỷ lệ (%)"),
                        lines, mandatoryOnlySums(report.rows()));
            }
            case HOUSEHOLD_DETAIL -> {
                List<Object[]> fields = totalsFields(summary, true);
                fields.add(new Object[]{"Hộ đã nộp đủ", summary.get("paidHouseholdsCount")});
                fields.add(new Object[]{"Hộ nộp một phần", summary.get("partiallyPaidHouseholdsCount")});
                fields.add(new Object[]{"Hộ chưa nộp", summary.get("unpaidHouseholdsCount")});
                document.fields("Tổng hợp", fields);

                // Trải mỗi loại phí thành một cột số phải thu.
                Set<String> feeNames = new LinkedHashSet<>();
                for (Map<String, Object> row : report.rows()) {
                    for (Map<String, Object> item : (List<Map<String, Object>>) row.get("items")) {
                        feeNames.add((String) item.get("feeCategoryName"));
                    }
                }
                List<String> headers = new ArrayList<>(List.of("STT", "Mã hộ", "Căn hộ", "Tầng", "Chủ hộ"));
                headers.addAll(feeNames);
                headers.addAll(List.of("Phải thu", "Đã thu", "Còn nợ", "Trạng thái", "Nộp gần nhất"));
                List<List<Object>> lines = new ArrayList<>();
                int index = 1;
                for (Map<String, Object> row : report.rows()) {
                    List<Object> line = new ArrayList<>(Arrays.asList(index++, row.get("householdCode"),
                            row.get("apartmentNo"), row.get("floor"), row.get("headFullName")));
                    for (String feeName : feeNames) {
                        BigDecimal amount = BigDecimal.ZERO;
                        for (Map<String, Object> item : (List<Map<String, Object>>) row.get("items")) {
                            if (feeName.equals(item.get("feeCategoryName"))) {
                                amount = amount.add((BigDecimal) item.get("amountDue"));
                            }
                        }
                        line.add(amount);
                    }
                    line.add(row.get("totalDue"));
                    line.add(row.get("totalPaid"));
                    line.add(row.get("outstanding"));
                    line.add(statusLabel((String) row.get("status"), Boolean.TRUE.equals(row.get("isOverdue"))));
                    line.add(row.get("lastPaymentDate"));
                    lines.add(line);
                }
                List<Integer> sums = new ArrayList<>();
                for (int c = 5; c < 5 + feeNames.size() + 3; c++) {
                    sums.add(c);
                }
                document.table("Chi tiết theo hộ", "ChiTiet", headers, lines, sums);
            }
            case RECEIPT_LIST -> {
                List<Object[]> fields = new ArrayList<>();
                fields.add(new Object[]{"Số phiếu thu", summary.get("receiptCount")});
                fields.add(new Object[]{"Tổng thực thu", summary.get("totalCollected")});
                for (Map<String, Object> method : (List<Map<String, Object>>) summary.get("byPaymentMethod")) {
                    fields.add(new Object[]{"- " + methodLabel((String) method.get("paymentMethod")), method.get("amount")});
                }
                document.fields("Tổng hợp", fields);
                List<List<Object>> lines = new ArrayList<>();
                int index = 1;
                for (Map<String, Object> row : report.rows()) {
                    lines.add(Arrays.asList(index++, row.get("receiptCode"), row.get("paymentDate"),
                            row.get("householdCode"), row.get("apartmentNo"), row.get("payerHeadName"),
                            row.get("totalAmount"), methodLabel((String) row.get("paymentMethod")),
                            row.get("collectorName"), row.get("note")));
                }
                document.table("Bảng kê phiếu thu", "ChiTiet",
                        List.of("STT", "Số phiếu", "Ngày nộp", "Mã hộ", "Căn hộ", "Chủ hộ", "Số tiền",
                                "Hình thức", "Người thu", "Ghi chú"),
                        lines, List.of(6));
            }
            case DEBT_LIST -> {
                List<Object[]> fields = new ArrayList<>();
                fields.add(new Object[]{"Ngày chốt nợ", summary.get("asOfDate")});
                fields.add(new Object[]{"Số hộ còn nợ", summary.get("debtorHouseholdsCount")});
                fields.add(new Object[]{"Tổng nợ đọng", summary.get("totalOutstanding")});
                document.fields("Tổng hợp", fields);
                document.table("Tuổi nợ", null, List.of("Nhóm tuổi nợ", "Số tiền", "Số hộ"),
                        ((List<Map<String, Object>>) summary.get("buckets")).stream()
                                .map(bucket -> Arrays.<Object>asList(bucketLabel((String) bucket.get("bucket")),
                                        bucket.get("amount"), bucket.get("householdCount")))
                                .toList(),
                        List.of(1));
                List<List<Object>> lines = new ArrayList<>();
                int index = 1;
                for (Map<String, Object> row : report.rows()) {
                    StringBuilder periods = new StringBuilder();
                    for (Map<String, Object> period : (List<Map<String, Object>>) row.get("periods")) {
                        if (!periods.isEmpty()) {
                            periods.append("; ");
                        }
                        periods.append(period.get("billingPeriodCode"));
                    }
                    lines.add(Arrays.asList(index++, row.get("householdCode"), row.get("apartmentNo"),
                            row.get("headFullName"), row.get("phone"), row.get("totalOutstanding"),
                            row.get("overduePeriodsCount"), row.get("oldestDueDate"), row.get("maxOverdueDays"),
                            periods.toString()));
                }
                document.table("Danh sách hộ còn nợ", "ChiTiet",
                        List.of("STT", "Mã hộ", "Căn hộ", "Chủ hộ", "Điện thoại", "Còn nợ", "Số kỳ quá hạn",
                                "Hạn nộp cũ nhất", "Số ngày quá hạn", "Các kỳ còn nợ"),
                        lines, List.of(5));
            }
        }
        return document;
    }

    /** Dòng tổng của bảng theo loại phí chỉ cộng khi không lẫn khoản tự nguyện (vốn không tính vào tổng). */
    private static List<Integer> mandatoryOnlySums(List<Map<String, Object>> rows) {
        boolean hasVoluntary = rows.stream().anyMatch(row -> !"MANDATORY".equals(row.get("feeKind")));
        return hasVoluntary ? List.of() : List.of(4, 5, 6);
    }

    private static List<Object[]> totalsFields(Map<String, Object> summary, boolean withHouseholds) {
        List<Object[]> fields = new ArrayList<>();
        if (withHouseholds) {
            fields.add(new Object[]{"Số hộ", summary.get("totalHouseholds")});
        }
        fields.add(new Object[]{"Tổng phải thu", summary.get("totalAmountDue")});
        fields.add(new Object[]{"Tổng đã thu", summary.get("totalAmountPaid")});
        fields.add(new Object[]{"Tổng còn nợ", summary.get("totalOutstandingAmount")});
        fields.add(new Object[]{"Tỷ lệ hoàn thành (%)", summary.get("completionRate")});
        return fields;
    }

    private static List<List<Object>> table(List<Map<String, Object>> rows, String... keys) {
        List<List<Object>> lines = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            List<Object> line = new ArrayList<>();
            for (String key : keys) {
                line.add(row.get(key));
            }
            lines.add(line);
        }
        return lines;
    }

    private static String statusLabel(String status, boolean overdue) {
        String label = switch (status) {
            case "PAID" -> "Đã nộp đủ";
            case "PARTIALLY_PAID" -> "Nộp một phần";
            default -> "Chưa nộp";
        };
        return overdue ? label + " (quá hạn)" : label;
    }

    private static String methodLabel(String method) {
        return "TRANSFER".equals(method) ? "Chuyển khoản" : "Tiền mặt";
    }

    static String bucketLabel(String bucket) {
        return switch (bucket) {
            case "NOT_DUE" -> "Chưa đến hạn";
            case "DAYS_1_30" -> "Quá hạn 1–30 ngày";
            case "DAYS_31_60" -> "Quá hạn 31–60 ngày";
            case "DAYS_61_90" -> "Quá hạn 61–90 ngày";
            default -> "Quá hạn trên 90 ngày";
        };
    }
}
