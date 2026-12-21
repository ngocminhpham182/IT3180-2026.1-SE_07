package com.example.bluemoon.service;

import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.support.Db;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Số liệu tổng quan cư trú cho trang chủ của Cơ quan chức năng và Ban quản trị.
 * Mọi số liệu tính tại thời điểm gọi; chỉ trả số liệu tổng hợp và danh sách biến động gần đây
 * (họ tên, căn hộ, loại biến động) — không kèm ngày sinh, CCCD hay ghi chú.
 */
@Service
@RequiredArgsConstructor
public class ResidencyDashboardService {

    private static final List<String> COUNTED = List.of("RESIDING", "TEMPORARY_RESIDENCE", "TEMPORARILY_ABSENT");
    private static final Set<String> NEW_RESIDENT = Set.of("MOVE_IN", "BIRTH");
    private static final Set<String> LEFT = Set.of("MOVE_OUT", "DEATH");
    private static final int RECENT_LIMIT = 8;

    private final Db db;
    private final Clock clock;

    @Transactional(readOnly = true)
    public Map<String, Object> overview(String granularity) {
        String unit = granularity == null || granularity.isBlank() ? "MONTH" : granularity.trim().toUpperCase();
        if (!unit.equals("MONTH") && !unit.equals("QUARTER")) {
            throw new AppValidationException(Map.of("granularity", "Chỉ hỗ trợ thống kê theo tháng hoặc quý"));
        }
        LocalDate today = LocalDate.now(clock);

        Map<String, Object> byStatus = new LinkedHashMap<>();
        COUNTED.forEach(status -> byStatus.put(status, 0L));
        long totalResidents = 0;
        for (Map<String, Object> row : db.list("""
                SELECT r.residency_status AS "status", COUNT(*) AS "count"
                FROM resident r
                WHERE r.deleted_at IS NULL AND r.residency_status IN (:statuses)
                GROUP BY r.residency_status
                """, Map.of("statuses", COUNTED))) {
            long count = Db.longValue(row.get("count"));
            byStatus.put((String) row.get("status"), count);
            totalResidents += count;
        }
        long totalHouseholds = db.count(
                "SELECT COUNT(*) FROM household h WHERE h.status = 'ACTIVE'", Map.of());

        // Khung thời gian: 6 tháng hoặc 4 quý gần nhất, tính cả kỳ hiện tại.
        List<Map<String, Object>> trend = new ArrayList<>();
        List<LocalDate> starts = new ArrayList<>();
        LocalDate currentStart = unit.equals("MONTH")
                ? today.withDayOfMonth(1)
                : LocalDate.of(today.getYear(), ((today.getMonthValue() - 1) / 3) * 3 + 1, 1);
        int buckets = unit.equals("MONTH") ? 6 : 4;
        int step = unit.equals("MONTH") ? 1 : 3;
        for (int i = buckets - 1; i >= 0; i--) {
            LocalDate start = currentStart.minusMonths((long) i * step);
            starts.add(start);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("label", unit.equals("MONTH")
                    ? "%02d/%d".formatted(start.getMonthValue(), start.getYear())
                    : "Q%d/%d".formatted((start.getMonthValue() - 1) / 3 + 1, start.getYear()));
            item.put("fromDate", start);
            item.put("toDate", start.plusMonths(step).minusDays(1));
            item.put("newResidents", 0L);
            item.put("movedOut", 0L);
            item.put("statusChanges", 0L);
            trend.add(item);
        }
        LocalDate from = starts.get(0);
        LocalDate to = currentStart.plusMonths(step).minusDays(1);
        for (Map<String, Object> row : db.list("""
                SELECT m.movement_type AS "movementType", m.effective_date AS "effectiveDate"
                FROM resident_movement m
                JOIN resident r ON r.id = m.resident_id
                WHERE r.deleted_at IS NULL AND m.effective_date >= :from AND m.effective_date <= :to
                """, Map.of("from", from, "to", to))) {
            LocalDate effective = toLocalDate(row.get("effectiveDate"));
            int index = -1;
            for (int i = starts.size() - 1; i >= 0; i--) {
                if (!effective.isBefore(starts.get(i))) {
                    index = i;
                    break;
                }
            }
            if (index < 0) {
                continue;
            }
            String type = (String) row.get("movementType");
            String counter = NEW_RESIDENT.contains(type) ? "newResidents"
                    : LEFT.contains(type) ? "movedOut" : "statusChanges";
            trend.get(index).merge(counter, 1L, (a, b) -> (long) a + (long) b);
        }

        List<Map<String, Object>> recent = db.list("""
                SELECT m.id AS "movementId", m.movement_type AS "movementType",
                       m.effective_date AS "effectiveDate", m.recorded_at AS "recordedAt",
                       r.id AS "residentId", r.full_name AS "fullName",
                       h.id AS "householdId", h.household_code AS "householdCode",
                       a.apartment_no AS "apartmentNo"
                FROM resident_movement m
                JOIN resident r ON r.id = m.resident_id
                LEFT JOIN household h ON h.id = COALESCE(m.new_household_id, m.old_household_id, r.household_id)
                LEFT JOIN apartment a ON a.id = h.apartment_id
                WHERE r.deleted_at IS NULL AND m.effective_date <= :today
                ORDER BY m.effective_date DESC, m.id DESC
                LIMIT %d
                """.formatted(RECENT_LIMIT), Map.of("today", today));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("generatedAt", Instant.now(clock));
        data.put("asOfDate", today);
        data.put("totalResidents", totalResidents);
        data.put("totalHouseholds", totalHouseholds);
        data.put("byResidencyStatus", byStatus);
        data.put("granularity", unit);
        data.put("trend", trend);
        data.put("recentMovements", recent);
        return data;
    }

    private static LocalDate toLocalDate(Object value) {
        if (value instanceof LocalDate date) {
            return date;
        }
        if (value instanceof java.sql.Date date) {
            return date.toLocalDate();
        }
        return LocalDate.parse(value.toString().substring(0, 10));
    }
}
