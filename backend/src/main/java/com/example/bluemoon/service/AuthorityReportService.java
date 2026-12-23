package com.example.bluemoon.service;

import com.example.bluemoon.config.TimeConfig;
import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.ExportFormat;
import com.example.bluemoon.model.enums.MovementType;
import com.example.bluemoon.model.enums.ReportDetailLevel;
import com.example.bluemoon.model.enums.ResidenceGroupBy;
import com.example.bluemoon.service.export.ExportFile;
import com.example.bluemoon.service.export.ExportService;
import com.example.bluemoon.service.export.ReportDocument;
import com.example.bluemoon.support.Db;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * US-37: báo cáo dân cư phục vụ quản lý cư trú và PCCC cho cơ quan chức năng, Ban quản trị.
 * <p>
 * Mặc định chỉ trả số lượng (mức {@code SUMMARY}). Mức {@code PERSONAL} có thông tin cá nhân nên
 * bắt buộc khai báo mục đích, và mọi lần xem/xuất đều ghi {@code report_access_log} (AC4).
 */
@Service
@RequiredArgsConstructor
public class AuthorityReportService {

    private static final String RESIDING = "RESIDING";
    private static final String TEMPORARY_RESIDENCE = "TEMPORARY_RESIDENCE";
    private static final String TEMPORARILY_ABSENT = "TEMPORARILY_ABSENT";
    private static final List<String> COUNTED = List.of(RESIDING, TEMPORARY_RESIDENCE, TEMPORARILY_ABSENT);
    private static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DMY_HM = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String NO_DATA = "Không có dữ liệu cư trú cho hộ/tầng đã chọn";

    private final Db db;
    private final Clock clock;
    private final ExportService exportService;
    private final ReportAccessLogService accessLogService;

    /** Tham số chung của cả ba báo cáo. */
    public record Scope(
            LocalDate asOfDate,
            Long householdId,
            Integer floor,
            ReportDetailLevel detailLevel,
            String purpose,
            String requestReference
    ) {
    }

    /** Báo cáo đã dựng: phần đầu (không gồm rows), toàn bộ dòng và tham số để ghi nhật ký. */
    private record Built(Map<String, Object> head, List<Map<String, Object>> rows, Map<String, Object> params,
                         Scope scope, String reportCode) {
    }

    // =====================================================================
    // API: xem trên màn hình
    // =====================================================================

    @Transactional
    public Map<String, Object> residence(Scope scope, ResidenceGroupBy groupBy, String residencyStatus,
                                         Integer page, Integer size, AppUser user) {
        return view(buildResidence(scope, groupBy, residencyStatus, user), page, size, user);
    }

    @Transactional
    public Map<String, Object> movements(Scope scope, LocalDate fromDate, LocalDate toDate, String movementType,
                                         Integer page, Integer size, AppUser user) {
        return view(buildMovements(scope, fromDate, toDate, movementType, user), page, size, user);
    }

    @Transactional
    public Map<String, Object> fireSafety(Scope scope, Integer elderlyAgeFrom, Integer childAgeUnder,
                                          Integer page, Integer size, AppUser user) {
        return view(buildFireSafety(scope, elderlyAgeFrom, childAgeUnder, user), page, size, user);
    }

    /** Mức PERSONAL: ghi nhật ký VIEW trước khi trả dữ liệu; ghi lỗi thì cả yêu cầu thất bại. */
    private Map<String, Object> view(Built built, Integer page, Integer size, AppUser user) {
        Map<String, Object> data = new LinkedHashMap<>(built.head());
        Long logId = null;
        if (built.scope().detailLevel() == ReportDetailLevel.PERSONAL) {
            logId = accessLogService.log(built.reportCode(), "VIEW", null, ReportDetailLevel.PERSONAL,
                    built.params(), built.rows().size(), built.scope().purpose(),
                    built.scope().requestReference(), user);
        }
        data.put("accessLogId", logId);
        data.put("rows", Db.pageOf(built.rows(), page, size));
        return data;
    }

    // =====================================================================
    // API: xuất file
    // =====================================================================

    @Transactional
    public ExportFile exportResidence(Scope scope, ResidenceGroupBy groupBy, String residencyStatus,
                                      ExportFormat format, AppUser user) {
        requireFormat(format);
        Built built = buildResidence(scope, groupBy, residencyStatus, user);
        boolean personal = built.scope().detailLevel() == ReportDetailLevel.PERSONAL;
        boolean byFloor = "FLOOR".equals(built.head().get("groupBy"));

        ReportDocument document = document(built, user);
        @SuppressWarnings("unchecked")
        Map<String, Object> summary = (Map<String, Object>) built.head().get("summary");
        @SuppressWarnings("unchecked")
        Map<String, Object> byStatus = (Map<String, Object>) summary.get("byResidencyStatus");
        List<Object[]> fields = new ArrayList<>();
        fields.add(new Object[]{"Số hộ", summary.get("totalHouseholds")});
        fields.add(new Object[]{"Tổng số người cư trú", summary.get("totalResidents")});
        fields.add(new Object[]{"Đang cư trú", byStatus.get(RESIDING)});
        fields.add(new Object[]{"Tạm trú", byStatus.get(TEMPORARY_RESIDENCE)});
        fields.add(new Object[]{"Tạm vắng", byStatus.get(TEMPORARILY_ABSENT)});
        document.fields("Tổng hợp", fields);

        List<List<Object>> lines = new ArrayList<>();
        int index = 1;
        if (personal) {
            for (Map<String, Object> row : built.rows()) {
                lines.add(Arrays.asList(index++, row.get("floor"), row.get("apartmentNo"), row.get("householdCode"),
                        row.get("fullName"), row.get("dateOfBirth"), genderLabel(row.get("gender")),
                        row.get("identityNumber"), row.get("relationshipToHead"),
                        statusLabel((String) row.get("residencyStatus")), row.get("statusUntil")));
            }
            document.table("Danh sách nhân khẩu", "ChiTiet",
                    List.of("STT", "Tầng", "Căn hộ", "Mã hộ", "Họ tên", "Ngày sinh", "Giới tính", "Số định danh",
                            "Quan hệ với chủ hộ", "Tình trạng cư trú", "Đến hết"),
                    lines, List.of());
        } else if (byFloor) {
            for (Map<String, Object> row : built.rows()) {
                lines.add(Arrays.asList(index++, row.get("floor"), row.get("householdCount"),
                        row.get("totalResidents"), row.get("residingCount"), row.get("temporaryResidentCount"),
                        row.get("temporarilyAbsentCount")));
            }
            document.table("Số người cư trú theo tầng", "ChiTiet",
                    List.of("STT", "Tầng", "Số hộ", "Số người cư trú", "Đang cư trú", "Tạm trú", "Tạm vắng"),
                    lines, List.of(2, 3, 4, 5, 6));
        } else {
            for (Map<String, Object> row : built.rows()) {
                lines.add(Arrays.asList(index++, row.get("householdCode"), row.get("apartmentNo"), row.get("floor"),
                        row.get("totalResidents"), row.get("residingCount"), row.get("temporaryResidentCount"),
                        row.get("temporarilyAbsentCount")));
            }
            document.table("Số người cư trú theo hộ", "ChiTiet",
                    List.of("STT", "Mã hộ", "Căn hộ", "Tầng", "Số người cư trú", "Đang cư trú", "Tạm trú", "Tạm vắng"),
                    lines, List.of(4, 5, 6, 7));
        }
        String kind = personal ? "ChiTiet" : byFloor ? "TheoTang" : "TheoHo";
        return finish(built, document, format, "BaoCaoCuTru_" + kind + "_" + today(), user);
    }

    @Transactional
    public ExportFile exportMovements(Scope scope, LocalDate fromDate, LocalDate toDate, String movementType,
                                      ExportFormat format, AppUser user) {
        requireFormat(format);
        Built built = buildMovements(scope, fromDate, toDate, movementType, user);
        ReportDocument document = document(built, user);
        document.subtitles.add(0, "Từ ngày " + fromDate.format(DMY) + " đến ngày " + toDate.format(DMY));

        @SuppressWarnings("unchecked")
        Map<String, Object> summary = (Map<String, Object>) built.head().get("summary");
        @SuppressWarnings("unchecked")
        Map<String, Object> byType = (Map<String, Object>) summary.get("byMovementType");
        List<Object[]> fields = new ArrayList<>();
        fields.add(new Object[]{"Tổng số lượt biến động", summary.get("totalMovements")});
        byType.forEach((type, count) -> fields.add(new Object[]{movementLabel(type), count}));
        document.fields("Tổng hợp", fields);

        List<List<Object>> lines = new ArrayList<>();
        int index = 1;
        if (built.scope().detailLevel() == ReportDetailLevel.PERSONAL) {
            for (Map<String, Object> row : built.rows()) {
                @SuppressWarnings("unchecked")
                Map<String, Object> resident = (Map<String, Object>) row.get("resident");
                @SuppressWarnings("unchecked")
                Map<String, Object> household = (Map<String, Object>) row.get("household");
                lines.add(Arrays.asList(index++, row.get("effectiveDate"),
                        movementLabel((String) row.get("movementType")), resident.get("fullName"),
                        resident.get("dateOfBirth"), genderLabel(resident.get("gender")),
                        resident.get("identityNumber"),
                        household == null ? null : household.get("householdCode"),
                        household == null ? null : household.get("apartmentNo"),
                        row.get("startDate"), row.get("endDate"), row.get("note")));
            }
            document.table("Danh sách biến động", "ChiTiet",
                    List.of("STT", "Ngày hiệu lực", "Loại biến động", "Họ tên", "Ngày sinh", "Giới tính",
                            "Số định danh", "Mã hộ", "Căn hộ", "Từ ngày", "Đến ngày", "Ghi chú"),
                    lines, List.of());
        } else {
            for (Map<String, Object> row : built.rows()) {
                lines.add(Arrays.asList(index++, row.get("month"), row.get("floor"), row.get("moveInCount"),
                        row.get("moveOutCount"), row.get("temporaryResidenceCount"),
                        row.get("temporaryAbsenceCount"), row.get("otherCount")));
            }
            document.table("Số lượt biến động theo tháng và tầng", "ChiTiet",
                    List.of("STT", "Tháng", "Tầng", "Chuyển đến", "Chuyển đi", "Tạm trú", "Tạm vắng", "Khác"),
                    lines, List.of(3, 4, 5, 6, 7));
        }
        String name = "BaoCaoBienDong_" + ExportService.stamp(fromDate) + "-" + ExportService.stamp(toDate)
                + "_" + today();
        return finish(built, document, format, name, user);
    }

    @Transactional
    public ExportFile exportFireSafety(Scope scope, Integer elderlyAgeFrom, Integer childAgeUnder,
                                       ExportFormat format, AppUser user) {
        requireFormat(format);
        Built built = buildFireSafety(scope, elderlyAgeFrom, childAgeUnder, user);
        boolean personal = built.scope().detailLevel() == ReportDetailLevel.PERSONAL;
        ReportDocument document = document(built, user);

        @SuppressWarnings("unchecked")
        Map<String, Object> summary = (Map<String, Object>) built.head().get("summary");
        List<Object[]> fields = new ArrayList<>();
        fields.add(new Object[]{"Số tầng có người ở", summary.get("totalFloors")});
        fields.add(new Object[]{"Số căn hộ có người ở", summary.get("occupiedApartments")});
        fields.add(new Object[]{"Tổng số người đăng ký", summary.get("totalRegistered")});
        fields.add(new Object[]{"Tổng số người có mặt", summary.get("totalPresent")});
        fields.add(new Object[]{"Người cao tuổi", summary.get("elderlyCount")});
        fields.add(new Object[]{"Trẻ em", summary.get("childrenCount")});
        document.fields("Tổng toàn tòa nhà", fields);

        // Mỗi tầng một bảng có dòng tổng, để đội PCCC tra nhanh theo tầng.
        Map<Object, List<Map<String, Object>>> byFloor = new LinkedHashMap<>();
        for (Map<String, Object> row : built.rows()) {
            byFloor.computeIfAbsent(row.get("floor"), key -> new ArrayList<>()).add(row);
        }
        List<String> headers = new ArrayList<>(List.of("Căn hộ", "Mã hộ"));
        if (personal) {
            headers.addAll(List.of("Chủ hộ", "SĐT liên hệ"));
        }
        headers.addAll(List.of("Số người có mặt", "Tạm vắng", "Người cao tuổi", "Trẻ em"));
        int firstNumber = personal ? 4 : 2;
        List<Integer> sums = List.of(firstNumber, firstNumber + 1, firstNumber + 2, firstNumber + 3);
        byFloor.forEach((floor, rows) -> {
            List<List<Object>> lines = new ArrayList<>();
            for (Map<String, Object> row : rows) {
                List<Object> line = new ArrayList<>(Arrays.asList(row.get("apartmentNo"), row.get("householdCode")));
                if (personal) {
                    line.add(row.get("headFullName"));
                    line.add(row.get("contactPhone"));
                }
                line.addAll(Arrays.asList(row.get("presentCount"), row.get("temporarilyAbsentCount"),
                        row.get("elderlyCount"), row.get("childrenCount")));
                lines.add(line);
            }
            document.table(floor == null ? "Chưa xác định tầng" : "Tầng " + floor, "ChiTiet", headers, lines, sums);
        });
        return finish(built, document, format, "BaoCaoPCCC_" + today(), user);
    }

    private ReportDocument document(Built built, AppUser user) {
        ReportDocument document = new ReportDocument();
        document.title = (String) built.head().get("reportTitle");
        if (built.head().get("asOfDate") != null) {
            document.subtitles.add("Số liệu tính đến ngày " + ((LocalDate) built.head().get("asOfDate")).format(DMY));
        }
        document.subtitles.add("Thời điểm lập: " + nowText() + " – Người lập: " + user.getFullName());
        document.signatures = List.of("Người lập biểu", "Đại diện Ban quản trị");
        document.landscape = true;
        return document;
    }

    /** Kiểm tra kích thước, ghi nhật ký EXPORT rồi dựng file (chân trang cần mã nhật ký). */
    private ExportFile finish(Built built, ReportDocument document, ExportFormat format, String name, AppUser user) {
        exportService.checkRowLimit(built.rows().size());
        Scope scope = built.scope();
        long logId = accessLogService.log(built.reportCode(), "EXPORT", format, scope.detailLevel(),
                built.params(), built.rows().size(), scope.purpose(), scope.requestReference(), user);
        if (scope.detailLevel() == ReportDetailLevel.PERSONAL) {
            document.footerNote = "Tài liệu chứa dữ liệu cá nhân – chỉ sử dụng đúng mục đích. Xuất bởi "
                    + user.getFullName() + " lúc " + nowText() + " – Mã " + logId;
        }
        byte[] content = exportService.render(document, format);
        return new ExportFile(content, name + "." + format.name().toLowerCase(), format, logId, null);
    }

    // =====================================================================
    // Báo cáo cư trú theo hộ / tầng
    // =====================================================================

    private Built buildResidence(Scope raw, ResidenceGroupBy groupBy, String residencyStatus, AppUser user) {
        Scope scope = validate(raw, user);
        ResidenceGroupBy grouping = groupBy == null ? ResidenceGroupBy.HOUSEHOLD : groupBy;
        String status = normalizeStatus(residencyStatus);
        requireTarget(scope);

        List<Map<String, Object>> people = people(scope);
        if (status != null) {
            people.removeIf(person -> !status.equals(person.get("residencyStatus")));
        }
        boolean personal = scope.detailLevel() == ReportDetailLevel.PERSONAL;

        Map<Object, Map<String, Object>> households = new LinkedHashMap<>();
        Map<Object, Map<String, Object>> floors = new TreeMap<>(Comparator.comparingInt(
                key -> key == null ? Integer.MAX_VALUE : ((Number) key).intValue()));
        Map<Object, Set<Object>> householdsOfFloor = new HashMap<>();
        Map<String, Object> byStatus = new LinkedHashMap<>();
        COUNTED.forEach(item -> byStatus.put(item, 0L));

        for (Map<String, Object> person : people) {
            String personStatus = (String) person.get("residencyStatus");
            byStatus.merge(personStatus, 1L, (a, b) -> (long) a + (long) b);

            Map<String, Object> household = households.computeIfAbsent(person.get("householdId"), key -> {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("householdId", key);
                row.put("householdCode", person.get("householdCode"));
                row.put("apartmentNo", person.get("apartmentNo"));
                row.put("floor", person.get("floor"));
                zeroCounts(row);
                return row;
            });
            count(household, personStatus);

            Object floorKey = person.get("floor");
            Map<String, Object> floor = floors.computeIfAbsent(floorKey, key -> {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("floor", key);
                row.put("householdCount", 0L);
                zeroCounts(row);
                return row;
            });
            count(floor, personStatus);
            householdsOfFloor.computeIfAbsent(floorKey, key -> new java.util.HashSet<>()).add(person.get("householdId"));
        }
        floors.forEach((key, row) -> row.put("householdCount", (long) householdsOfFloor.get(key).size()));

        List<Map<String, Object>> rows;
        if (personal) {
            rows = new ArrayList<>();
            for (Map<String, Object> person : people) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (String field : List.of("residentId", "householdCode", "apartmentNo", "floor", "fullName",
                        "dateOfBirth", "gender", "identityNumber", "relationshipToHead", "isHead",
                        "residencyStatus", "statusFrom", "statusUntil", "moveInDate")) {
                    row.put(field, person.get(field));
                }
                rows.add(row);
            }
        } else if (grouping == ResidenceGroupBy.FLOOR) {
            rows = new ArrayList<>(floors.values());
        } else {
            rows = new ArrayList<>(households.values());
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalHouseholds", households.size());
        summary.put("totalResidents", people.size());
        summary.put("byResidencyStatus", byStatus);

        Map<String, Object> head = new LinkedHashMap<>();
        head.put("reportTitle", personal
                ? "BÁO CÁO CHI TIẾT NHÂN KHẨU CƯ TRÚ – CHUNG CƯ BLUEMOON"
                : grouping == ResidenceGroupBy.FLOOR
                        ? "BÁO CÁO TÌNH HÌNH CƯ TRÚ THEO TẦNG – CHUNG CƯ BLUEMOON"
                        : "BÁO CÁO TÌNH HÌNH CƯ TRÚ THEO HỘ – CHUNG CƯ BLUEMOON");
        head.put("asOfDate", scope.asOfDate());
        head.put("groupBy", grouping.name());
        head.put("detailLevel", scope.detailLevel().name());
        head.put("accessLogId", null);
        head.put("summary", summary);

        Map<String, Object> params = params(scope);
        params.put("groupBy", grouping.name());
        params.put("residencyStatus", status == null ? "ALL" : status);
        return new Built(head, rows, params, scope, "RESIDENCE");
    }

    private static void zeroCounts(Map<String, Object> row) {
        row.put("totalResidents", 0L);
        row.put("residingCount", 0L);
        row.put("temporaryResidentCount", 0L);
        row.put("temporarilyAbsentCount", 0L);
    }

    private static void count(Map<String, Object> row, String status) {
        increment(row, "totalResidents");
        increment(row, switch (status) {
            case TEMPORARY_RESIDENCE -> "temporaryResidentCount";
            case TEMPORARILY_ABSENT -> "temporarilyAbsentCount";
            default -> "residingCount";
        });
    }

    private static void increment(Map<String, Object> row, String key) {
        row.put(key, Db.longValue(row.get(key)) + 1);
    }

    /** Chấp nhận cả tên trong contract (TEMPORARY_RESIDENT) lẫn tên enum thật (TEMPORARY_RESIDENCE). */
    private static String normalizeStatus(String raw) {
        if (!Db.hasText(raw) || "ALL".equalsIgnoreCase(raw.trim())) {
            return null;
        }
        String value = raw.trim().toUpperCase();
        if ("TEMPORARY_RESIDENT".equals(value)) {
            value = TEMPORARY_RESIDENCE;
        }
        if (!COUNTED.contains(value)) {
            throw new AppValidationException(Map.of("residencyStatus", "Tình trạng cư trú không hợp lệ"));
        }
        return value;
    }

    // =====================================================================
    // Báo cáo biến động nhân khẩu
    // =====================================================================

    private Built buildMovements(Scope raw, LocalDate fromDate, LocalDate toDate, String movementType, AppUser user) {
        Scope scope = validate(raw, user);
        Map<String, String> errors = new LinkedHashMap<>();
        String message = "Dữ liệu không hợp lệ";
        if (fromDate == null || toDate == null) {
            message = "Vui lòng chọn khoảng thời gian báo cáo";
            if (fromDate == null) {
                errors.put("fromDate", "Vui lòng chọn ngày bắt đầu");
            }
            if (toDate == null) {
                errors.put("toDate", "Vui lòng chọn ngày kết thúc");
            }
        } else if (fromDate.isAfter(toDate)) {
            message = "Khoảng thời gian không hợp lệ, vui lòng chọn lại";
            errors.put("fromDate", "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc");
        } else if (ChronoUnit.DAYS.between(fromDate, toDate) + 1 > 366) {
            message = "Khoảng thời gian không hợp lệ, vui lòng chọn lại";
            errors.put("toDate", "Khoảng thời gian tối đa 366 ngày");
        }
        String type = null;
        if (Db.hasText(movementType) && !"ALL".equalsIgnoreCase(movementType.trim())) {
            type = movementType.trim().toUpperCase();
            try {
                MovementType.valueOf(type);
            } catch (IllegalArgumentException e) {
                errors.put("movementType", "Loại biến động không hợp lệ");
            }
        }
        if (!errors.isEmpty()) {
            throw new AppValidationException(message, errors);
        }
        requireTarget(scope);

        Map<String, Object> sqlParams = new LinkedHashMap<>();
        sqlParams.put("from", fromDate);
        sqlParams.put("to", toDate);
        StringBuilder where = new StringBuilder(
                " WHERE m.effective_date >= :from AND m.effective_date <= :to AND r.deleted_at IS NULL");
        if (type != null) {
            where.append(" AND m.movement_type = :type");
            sqlParams.put("type", type);
        }
        if (scope.householdId() != null) {
            where.append(" AND h.id = :householdId");
            sqlParams.put("householdId", scope.householdId());
        }
        if (scope.floor() != null) {
            where.append(" AND a.floor = :floor");
            sqlParams.put("floor", scope.floor());
        }
        // Hộ của một biến động: hộ mới (chuyển đến), nếu không có thì hộ cũ, cuối cùng là hộ hiện tại.
        List<Map<String, Object>> movements = db.list("""
                SELECT m.id AS "movementId", m.movement_type AS "movementType",
                       m.effective_date AS "effectiveDate", m.start_date AS "startDate", m.end_date AS "endDate",
                       m.note AS "note", m.recorded_at AS "recordedAt",
                       r.id AS "residentId", r.full_name AS "fullName", r.date_of_birth AS "dateOfBirth",
                       r.gender AS "gender", r.identity_number AS "identityNumber",
                       h.household_code AS "householdCode", a.apartment_no AS "apartmentNo", a.floor AS "floor"
                FROM resident_movement m
                JOIN resident r ON r.id = m.resident_id
                LEFT JOIN household h ON h.id = COALESCE(m.new_household_id, m.old_household_id, r.household_id)
                LEFT JOIN apartment a ON a.id = h.apartment_id
                """ + where + " ORDER BY m.effective_date, m.id", sqlParams);

        Map<String, Object> byType = new LinkedHashMap<>();
        for (String main : List.of("MOVE_IN", "MOVE_OUT", "TEMPORARY_RESIDENCE", "TEMPORARY_ABSENCE")) {
            byType.put(main, 0L);
        }
        Map<String, Map<String, Object>> groups = new LinkedHashMap<>();
        List<Map<String, Object>> personalRows = new ArrayList<>();
        for (Map<String, Object> movement : movements) {
            String movementKind = (String) movement.get("movementType");
            byType.merge(movementKind, 1L, (a, b) -> (long) a + (long) b);

            LocalDate effective = (LocalDate) movement.get("effectiveDate");
            String month = "%02d/%d".formatted(effective.getMonthValue(), effective.getYear());
            Map<String, Object> group = groups.computeIfAbsent(
                    effective.getYear() + "-" + month + "#" + movement.get("floor"), key -> {
                        Map<String, Object> row = new LinkedHashMap<>();
                        row.put("month", month);
                        row.put("floor", movement.get("floor"));
                        for (String counter : List.of("moveInCount", "moveOutCount", "temporaryResidenceCount",
                                "temporaryAbsenceCount", "otherCount")) {
                            row.put(counter, 0L);
                        }
                        return row;
                    });
            increment(group, switch (movementKind) {
                case "MOVE_IN" -> "moveInCount";
                case "MOVE_OUT" -> "moveOutCount";
                case "TEMPORARY_RESIDENCE" -> "temporaryResidenceCount";
                case "TEMPORARY_ABSENCE" -> "temporaryAbsenceCount";
                default -> "otherCount";
            });

            Map<String, Object> resident = new LinkedHashMap<>();
            resident.put("id", movement.get("residentId"));
            resident.put("fullName", movement.get("fullName"));
            resident.put("dateOfBirth", movement.get("dateOfBirth"));
            resident.put("gender", movement.get("gender"));
            resident.put("identityNumber", movement.get("identityNumber"));
            Map<String, Object> household = null;
            if (movement.get("householdCode") != null) {
                household = new LinkedHashMap<>();
                household.put("householdCode", movement.get("householdCode"));
                household.put("apartmentNo", movement.get("apartmentNo"));
                household.put("floor", movement.get("floor"));
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("movementId", movement.get("movementId"));
            row.put("movementType", movementKind);
            row.put("effectiveDate", effective);
            row.put("startDate", movement.get("startDate"));
            row.put("endDate", movement.get("endDate"));
            row.put("resident", resident);
            row.put("household", household);
            row.put("note", movement.get("note"));
            row.put("recordedAt", movement.get("recordedAt"));
            personalRows.add(row);
        }

        List<Map<String, Object>> summaryRows = new ArrayList<>(groups.values());
        summaryRows.sort(Comparator
                .comparing((Map<String, Object> row) -> ((String) row.get("month")).substring(3)
                        + ((String) row.get("month")).substring(0, 2))
                .thenComparingInt(row -> row.get("floor") == null
                        ? Integer.MAX_VALUE : ((Number) row.get("floor")).intValue()));

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalMovements", movements.size());
        summary.put("byMovementType", byType);

        boolean personal = scope.detailLevel() == ReportDetailLevel.PERSONAL;
        Map<String, Object> head = new LinkedHashMap<>();
        head.put("reportTitle", "BÁO CÁO BIẾN ĐỘNG NHÂN KHẨU");
        head.put("fromDate", fromDate);
        head.put("toDate", toDate);
        head.put("detailLevel", scope.detailLevel().name());
        head.put("accessLogId", null);
        head.put("summary", summary);

        Map<String, Object> params = params(scope);
        params.remove("asOfDate");
        params.put("fromDate", fromDate);
        params.put("toDate", toDate);
        params.put("movementType", type == null ? "ALL" : type);
        return new Built(head, personal ? personalRows : summaryRows, params, scope, "MOVEMENTS");
    }

    // =====================================================================
    // Báo cáo phục vụ PCCC
    // =====================================================================

    private Built buildFireSafety(Scope raw, Integer elderlyAgeFrom, Integer childAgeUnder, AppUser user) {
        Scope scope = validate(raw, user);
        int elderlyFrom = elderlyAgeFrom == null ? 60 : elderlyAgeFrom;
        int childUnder = childAgeUnder == null ? 6 : childAgeUnder;
        Map<String, String> errors = new LinkedHashMap<>();
        if (elderlyFrom < 1 || elderlyFrom > 150) {
            errors.put("elderlyAgeFrom", "Tuổi người cao tuổi phải từ 1 đến 150");
        }
        if (childUnder < 1 || childUnder > 18) {
            errors.put("childAgeUnder", "Tuổi trẻ em phải từ 1 đến 18");
        }
        if (!errors.isEmpty()) {
            throw new AppValidationException(errors);
        }
        requireTarget(scope);
        boolean personal = scope.detailLevel() == ReportDetailLevel.PERSONAL;

        Map<Object, Map<String, Object>> households = new LinkedHashMap<>();
        for (Map<String, Object> person : people(scope)) {
            Map<String, Object> row = households.computeIfAbsent(person.get("householdId"), key -> {
                Map<String, Object> created = new LinkedHashMap<>();
                created.put("floor", person.get("floor"));
                created.put("apartmentNo", person.get("apartmentNo"));
                created.put("householdCode", person.get("householdCode"));
                if (personal) {
                    created.put("headFullName", person.get("headFullName"));
                    created.put("contactPhone", person.get("headPhone"));
                }
                for (String counter : List.of("registeredCount", "presentCount", "temporarilyAbsentCount",
                        "elderlyCount", "childrenCount")) {
                    created.put(counter, 0L);
                }
                return created;
            });
            increment(row, "registeredCount");
            if (TEMPORARILY_ABSENT.equals(person.get("residencyStatus"))) {
                increment(row, "temporarilyAbsentCount");
                continue;
            }
            increment(row, "presentCount");
            LocalDate birth = (LocalDate) person.get("dateOfBirth");
            if (birth != null) {
                int age = Period.between(birth, scope.asOfDate()).getYears();
                if (age >= elderlyFrom) {
                    increment(row, "elderlyCount");
                } else if (age < childUnder) {
                    increment(row, "childrenCount");
                }
            }
        }
        List<Map<String, Object>> rows = new ArrayList<>(households.values());

        Map<Object, Map<String, Object>> floors = new TreeMap<>(Comparator.comparingInt(
                key -> key == null ? Integer.MAX_VALUE : ((Number) key).intValue()));
        long occupied = 0;
        long registered = 0;
        long present = 0;
        long elderly = 0;
        long children = 0;
        for (Map<String, Object> row : rows) {
            boolean hasPresent = Db.longValue(row.get("presentCount")) > 0;
            Map<String, Object> floor = floors.computeIfAbsent(row.get("floor"), key -> {
                Map<String, Object> created = new LinkedHashMap<>();
                created.put("floor", key);
                for (String counter : List.of("occupiedApartments", "presentCount", "elderlyCount", "childrenCount")) {
                    created.put(counter, 0L);
                }
                return created;
            });
            if (hasPresent) {
                increment(floor, "occupiedApartments");
                occupied++;
            }
            for (String counter : List.of("presentCount", "elderlyCount", "childrenCount")) {
                floor.put(counter, Db.longValue(floor.get(counter)) + Db.longValue(row.get(counter)));
            }
            registered += Db.longValue(row.get("registeredCount"));
            present += Db.longValue(row.get("presentCount"));
            elderly += Db.longValue(row.get("elderlyCount"));
            children += Db.longValue(row.get("childrenCount"));
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalFloors", floors.size());
        summary.put("occupiedApartments", occupied);
        summary.put("totalRegistered", registered);
        summary.put("totalPresent", present);
        summary.put("elderlyCount", elderly);
        summary.put("childrenCount", children);
        summary.put("byFloor", new ArrayList<>(floors.values()));

        Map<String, Object> head = new LinkedHashMap<>();
        head.put("reportTitle", "BÁO CÁO SỐ NGƯỜI CƯ TRÚ THEO TẦNG PHỤC VỤ CÔNG TÁC PCCC");
        head.put("asOfDate", scope.asOfDate());
        head.put("detailLevel", scope.detailLevel().name());
        head.put("accessLogId", null);
        head.put("summary", summary);

        Map<String, Object> params = params(scope);
        params.put("elderlyAgeFrom", elderlyFrom);
        params.put("childAgeUnder", childUnder);
        return new Built(head, rows, params, scope, "FIRE_SAFETY");
    }

    // =====================================================================
    // Dùng chung
    // =====================================================================

    /** Chuẩn hóa tham số chung và kiểm tra điều kiện xem dữ liệu cá nhân (AC4). */
    private Scope validate(Scope raw, AppUser user) {
        LocalDate today = LocalDate.now(clock);
        LocalDate asOf = raw.asOfDate() == null ? today : raw.asOfDate();
        if (asOf.isAfter(today)) {
            throw new AppValidationException(Map.of("asOfDate", "Ngày báo cáo không được ở tương lai"));
        }
        ReportDetailLevel level = raw.detailLevel() == null ? ReportDetailLevel.SUMMARY : raw.detailLevel();
        String purpose = Db.hasText(raw.purpose()) ? raw.purpose().trim() : null;
        String reference = Db.hasText(raw.requestReference()) ? raw.requestReference().trim() : null;

        if (level == ReportDetailLevel.PERSONAL) {
            Map<String, String> errors = new LinkedHashMap<>();
            if (purpose == null) {
                errors.put("purpose", "Vui lòng nhập mục đích sử dụng dữ liệu");
            } else if (purpose.length() < 5 || purpose.length() > 255) {
                errors.put("purpose", "Mục đích sử dụng dữ liệu phải từ 5 đến 255 ký tự");
            }
            // Cơ quan chức năng tự chịu trách nhiệm về yêu cầu của mình; Ban quản trị phải dẫn văn bản yêu cầu.
            boolean authority = user.getRoles().stream().anyMatch(role -> "AUTHORITY".equals(role.getCode()));
            if (reference == null && !authority) {
                errors.put("requestReference", "Vui lòng nhập số văn bản yêu cầu của cơ quan có thẩm quyền");
            } else if (reference != null && reference.length() > 100) {
                errors.put("requestReference", "Số văn bản yêu cầu tối đa 100 ký tự");
            }
            if (!errors.isEmpty()) {
                throw new AppValidationException(
                        "Báo cáo chi tiết thông tin cá nhân cần khai báo mục đích và căn cứ yêu cầu", errors);
            }
        } else {
            purpose = null;
            reference = null;
        }
        return new Scope(asOf, raw.householdId(), raw.floor(), level, purpose, reference);
    }

    /** AC2: hộ hoặc tầng được chọn phải tồn tại. */
    private void requireTarget(Scope scope) {
        if (scope.householdId() != null && db.count(
                "SELECT COUNT(*) FROM household WHERE id = :id",
                Map.of("id", scope.householdId())) == 0) {
            throw new ResourceNotFoundException(NO_DATA);
        }
        if (scope.floor() != null && db.count(
                "SELECT COUNT(*) FROM household h LEFT JOIN apartment a ON a.id = h.apartment_id WHERE a.floor = :floor",
                Map.of("floor", scope.floor())) == 0) {
            throw new ResourceNotFoundException(NO_DATA);
        }
    }

    private static Map<String, Object> params(Scope scope) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("asOfDate", scope.asOfDate());
        params.put("householdId", scope.householdId());
        params.put("floor", scope.floor());
        return params;
    }

    /**
     * Nhân khẩu đang thuộc phạm vi báo cáo tại {@code asOfDate}, kèm tình trạng cư trú tại ngày đó.
     * <p>
     * Với ngày hôm nay, tình trạng lấy từ hồ sơ hiện tại. Với ngày trong quá khứ, tình trạng được suy ra
     * từ biến động gần nhất có hiệu lực không muộn hơn ngày báo cáo; người chưa chuyển đến hoặc đã chuyển
     * đi/qua đời trước ngày đó không được tính.
     */
    private List<Map<String, Object>> people(Scope scope) {
        LocalDate asOf = scope.asOfDate();
        boolean current = !asOf.isBefore(LocalDate.now(clock));

        Map<String, Object> params = new LinkedHashMap<>();
        StringBuilder where = new StringBuilder(" WHERE r.deleted_at IS NULL");
        if (scope.householdId() != null) {
            where.append(" AND h.id = :householdId");
            params.put("householdId", scope.householdId());
        }
        if (scope.floor() != null) {
            where.append(" AND a.floor = :floor");
            params.put("floor", scope.floor());
        }
        List<Map<String, Object>> residents = db.list("""
                SELECT r.id AS "residentId", h.id AS "householdId", h.household_code AS "householdCode",
                       a.apartment_no AS "apartmentNo", a.floor AS "floor",
                       r.full_name AS "fullName", r.date_of_birth AS "dateOfBirth", r.gender AS "gender",
                       r.identity_number AS "identityNumber", r.relationship_to_head AS "relationshipToHead",
                       r.is_head AS "isHead", r.residency_status AS "currentStatus",
                       r.status_until AS "statusUntil", r.move_in_date AS "moveInDate",
                       r.move_out_date AS "moveOutDate",
                       (SELECT MAX(hr.full_name) FROM resident hr
                         WHERE hr.household_id = h.id AND hr.is_head = TRUE AND hr.deleted_at IS NULL) AS "headFullName",
                       (SELECT MAX(hr.phone) FROM resident hr
                         WHERE hr.household_id = h.id AND hr.is_head = TRUE AND hr.deleted_at IS NULL) AS "headPhone"
                FROM resident r
                JOIN household h ON h.id = r.household_id
                LEFT JOIN apartment a ON a.id = h.apartment_id
                """ + where + """
                 ORDER BY CASE WHEN a.floor IS NULL THEN 1 ELSE 0 END, a.floor, a.apartment_no, h.id,
                          CASE WHEN r.is_head = TRUE THEN 0 ELSE 1 END, r.full_name, r.id
                """, params);

        // Biến động gần nhất của từng người tính đến ngày báo cáo (dòng sau ghi đè dòng trước).
        Map<Object, Map<String, Object>> lastMovement = new HashMap<>();
        Map<String, Object> movementParams = new LinkedHashMap<>(params);
        movementParams.put("asOf", asOf);
        for (Map<String, Object> movement : db.list("""
                SELECT m.resident_id AS "residentId", m.movement_type AS "movementType",
                       m.effective_date AS "effectiveDate", m.start_date AS "startDate", m.end_date AS "endDate",
                       m.is_initial AS "isInitial"
                FROM resident_movement m
                JOIN resident r ON r.id = m.resident_id
                JOIN household h ON h.id = r.household_id
                LEFT JOIN apartment a ON a.id = h.apartment_id
                """ + where + " AND m.effective_date <= :asOf ORDER BY m.effective_date, m.id", movementParams)) {
            lastMovement.put(movement.get("residentId"), movement);
        }

        List<Map<String, Object>> people = new ArrayList<>();
        for (Map<String, Object> resident : residents) {
            Map<String, Object> movement = lastMovement.get(resident.get("residentId"));
            String status = current
                    ? (String) resident.get("currentStatus")
                    : statusAt(resident, movement, asOf);
            if (status == null || !COUNTED.contains(status)) {
                continue;
            }
            resident.put("residencyStatus", status);
            LocalDate from = null;
            if (movement != null) {
                from = movement.get("startDate") != null
                        ? (LocalDate) movement.get("startDate")
                        : (LocalDate) movement.get("effectiveDate");
                LocalDate end = (LocalDate) movement.get("endDate");
                if (RESIDING.equals(status) && end != null) {
                    // Tạm vắng / tạm trú đã hết hạn: đang cư trú trở lại từ ngày sau ngày kết thúc.
                    from = end.plusDays(1);
                }
            }
            resident.put("statusFrom", RESIDING.equals(status) && from == null ? resident.get("moveInDate") : from);
            if (!current) {
                resident.put("statusUntil", movement == null || RESIDING.equals(status) ? null : movement.get("endDate"));
            } else if (RESIDING.equals(status)) {
                resident.put("statusUntil", null);
            }
            people.add(resident);
        }
        return people;
    }

    /** Tình trạng cư trú tại một ngày trong quá khứ; {@code null} nếu khi đó người này không cư trú tại tòa nhà. */
    private static String statusAt(Map<String, Object> resident, Map<String, Object> movement, LocalDate asOf) {
        LocalDate moveIn = (LocalDate) resident.get("moveInDate");
        if (moveIn != null && moveIn.isAfter(asOf)) {
            return null;
        }
        if (movement == null) {
            // Không có biến động nào trước ngày báo cáo: coi là đang cư trú nếu đã có mặt từ trước đó.
            return moveIn == null ? null : RESIDING;
        }
        LocalDate end = (LocalDate) movement.get("endDate");
        return switch ((String) movement.get("movementType")) {
            case "MOVE_OUT", "DEATH" -> null;
            case "TEMPORARY_ABSENCE" -> end != null && end.isBefore(asOf) ? RESIDING : TEMPORARILY_ABSENT;
            // Hết hạn tạm trú: khách (biến động ban đầu) đã rời đi, thành viên sẵn có của hộ vẫn cư trú.
            case "TEMPORARY_RESIDENCE" -> end == null || !end.isBefore(asOf) ? TEMPORARY_RESIDENCE
                    : Boolean.TRUE.equals(movement.get("isInitial")) ? null : RESIDING;
            default -> RESIDING;
        };
    }

    private static void requireFormat(ExportFormat format) {
        if (format != ExportFormat.XLSX && format != ExportFormat.PDF) {
            throw new AppValidationException(Map.of("format", "Định dạng xuất phải là XLSX hoặc PDF"));
        }
    }

    private String today() {
        return ExportService.stamp(LocalDate.now(clock));
    }

    private String nowText() {
        return DMY_HM.format(Instant.now(clock).atZone(TimeConfig.BUSINESS_ZONE));
    }

    private static String genderLabel(Object gender) {
        return "MALE".equals(gender) ? "Nam" : "FEMALE".equals(gender) ? "Nữ" : null;
    }

    private static String statusLabel(String status) {
        return switch (status) {
            case TEMPORARY_RESIDENCE -> "Tạm trú";
            case TEMPORARILY_ABSENT -> "Tạm vắng";
            default -> "Đang cư trú";
        };
    }

    private static String movementLabel(String type) {
        return switch (type) {
            case "MOVE_IN" -> "Chuyển đến";
            case "MOVE_OUT" -> "Chuyển đi";
            case "TRANSFER" -> "Chuyển hộ";
            case "BIRTH" -> "Khai sinh";
            case "DEATH" -> "Qua đời";
            case "TEMPORARY_ABSENCE" -> "Tạm vắng";
            case "TEMPORARY_RESIDENCE" -> "Tạm trú";
            case "RETURN" -> "Trở về";
            default -> type;
        };
    }
}
