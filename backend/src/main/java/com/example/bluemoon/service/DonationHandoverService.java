package com.example.bluemoon.service;

import com.example.bluemoon.dto.CreateDonationHandoverRequest;
import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.exception.CampaignNotEndedException;
import com.example.bluemoon.exception.HandoverAmountExceededException;
import com.example.bluemoon.exception.InvalidStatusTransitionException;
import com.example.bluemoon.exception.NoDonationsException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.ExportFormat;
import com.example.bluemoon.service.export.ExportFile;
import com.example.bluemoon.service.export.ExportService;
import com.example.bluemoon.service.export.ReportDocument;
import com.example.bluemoon.service.export.VndNumberToWords;
import com.example.bluemoon.support.Db;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * US-36: thống kê một đợt vận động đóng góp và lập/xuất biên bản giao nhận tiền ủng hộ.
 * <p>
 * Tổng tiền của đợt luôn được cộng trực tiếp từ {@code donation_record} (AC5), không lưu bộ đếm riêng.
 */
@Service
@RequiredArgsConstructor
public class DonationHandoverService {

    private static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String BLANK = "........................................";
    private static final String NOT_ENDED_WARNING =
            "Đợt vận động chưa kết thúc, chỉ có thể xuất bản nháp biên bản giao nhận";

    private final Db db;
    private final Clock clock;
    private final ObjectMapper objectMapper;
    private final ExportService exportService;
    private final ReportAccessLogService accessLogService;

    // =====================================================================
    // Thống kê
    // =====================================================================

    @Transactional(readOnly = true)
    public Map<String, Object> statistics(Long campaignId, Integer topLimit) {
        int limit = topLimit == null ? 10 : topLimit;
        if (limit < 1 || limit > 50) {
            throw new AppValidationException(Map.of("topLimit", "Số lượng phải từ 1 đến 50"));
        }
        Map<String, Object> campaign = campaign(campaignId, false);
        Map<String, Object> data = overview(campaign);
        Map<String, Object> params = Map.of("id", campaignId);

        List<Map<String, Object>> byFloor = db.list("""
                SELECT a.floor AS "floor", COUNT(*) AS "totalHouseholds",
                       SUM(CASE WHEN d.amount IS NOT NULL THEN 1 ELSE 0 END) AS "donatedHouseholds",
                       COALESCE(SUM(d.amount), 0) AS "amount"
                FROM household h
                LEFT JOIN apartment a ON a.id = h.apartment_id
                LEFT JOIN (SELECT household_id, SUM(amount) AS amount
                             FROM donation_record
                            WHERE campaign_id = :id AND household_id IS NOT NULL
                            GROUP BY household_id) d ON d.household_id = h.id
                WHERE h.status = 'ACTIVE' OR d.amount IS NOT NULL
                GROUP BY a.floor
                ORDER BY a.floor
                """, params);
        byFloor.forEach(row -> row.put("amount", Db.vnd(row.get("amount"))));
        // Khoản của nhà hảo tâm bên ngoài không thuộc tầng nào: gom vào một dòng riêng (floor = null)
        // để tổng theo tầng vẫn bằng đúng totalCollected.
        BigDecimal external = Db.vnd(db.single("""
                SELECT COALESCE(SUM(amount), 0) AS "amount" FROM donation_record
                WHERE campaign_id = :id AND household_id IS NULL
                """, params).get("amount"));
        if (external.signum() > 0) {
            Map<String, Object> row = byFloor.stream().filter(item -> item.get("floor") == null).findFirst()
                    .orElseGet(() -> {
                        Map<String, Object> created = new LinkedHashMap<>();
                        created.put("floor", null);
                        created.put("totalHouseholds", 0L);
                        created.put("donatedHouseholds", 0L);
                        created.put("amount", BigDecimal.ZERO);
                        byFloor.add(created);
                        return created;
                    });
            row.put("amount", ((BigDecimal) row.get("amount")).add(external));
        }

        List<Map<String, Object>> byDate = db.list("""
                SELECT donation_date AS "date", COUNT(*) AS "donationCount", SUM(amount) AS "amount"
                FROM donation_record WHERE campaign_id = :id
                GROUP BY donation_date ORDER BY donation_date
                """, params);
        byDate.forEach(row -> row.put("amount", Db.vnd(row.get("amount"))));

        Map<String, Object> topParams = new LinkedHashMap<>(params);
        topParams.put("limit", limit);
        List<Map<String, Object>> topDonors = db.list("""
                SELECT MAX(d.donor_name) AS "donorName", h.household_code AS "householdCode",
                       a.apartment_no AS "apartmentNo", SUM(d.amount) AS "totalAmount",
                       COUNT(*) AS "donationCount"
                FROM donation_record d
                LEFT JOIN household h ON h.id = d.household_id
                LEFT JOIN apartment a ON a.id = h.apartment_id
                WHERE d.campaign_id = :id
                GROUP BY d.household_id, h.household_code, a.apartment_no,
                         CASE WHEN d.household_id IS NULL THEN d.donor_name END
                ORDER BY SUM(d.amount) DESC, MAX(d.donor_name)
                LIMIT :limit
                """, topParams);
        topDonors.forEach(row -> row.put("totalAmount", Db.vnd(row.get("totalAmount"))));

        data.put("byFloor", byFloor);
        data.put("byDate", byDate);
        data.put("topDonors", topDonors);
        return data;
    }

    /** Các chỉ số tổng của một đợt (không gồm phân tích theo tầng/ngày). */
    private Map<String, Object> overview(Map<String, Object> campaign) {
        Object campaignId = campaign.get("id");
        Map<String, Object> totals = totals(campaignId);
        BigDecimal collected = (BigDecimal) totals.get("totalCollected");
        BigDecimal handedOver = handedOver(campaignId);
        boolean ended = ended(campaign);
        long households = db.count(
                "SELECT COUNT(*) FROM household h WHERE h.status = 'ACTIVE'", Map.of());
        long donationCount = (long) totals.get("donationCount");
        BigDecimal target = campaign.get("targetAmount") == null ? null : Db.vnd(campaign.get("targetAmount"));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("campaignId", campaignId);
        data.put("code", campaign.get("code"));
        data.put("title", campaign.get("title"));
        data.put("status", campaign.get("status"));
        data.put("ended", ended);
        data.put("startDate", campaign.get("startDate"));
        data.put("endDate", campaign.get("endDate"));
        data.put("targetAmount", target);
        data.put("totalCollected", collected);
        data.put("completionRate", Db.rate(collected, target));
        data.put("donationCount", donationCount);
        data.put("householdDonorCount", totals.get("householdDonorCount"));
        data.put("externalDonationCount", totals.get("externalDonationCount"));
        data.put("totalActiveHouseholds", households);
        data.put("householdParticipationRate", Db.rate(totals.get("householdDonorCount"), households));
        data.put("averageAmountPerDonation", donationCount == 0
                ? BigDecimal.ZERO
                : collected.divide(BigDecimal.valueOf(donationCount), 0, java.math.RoundingMode.HALF_UP));
        data.put("maxDonation", totals.get("maxDonation"));
        data.put("minDonation", totals.get("minDonation"));
        data.put("totalHandedOver", handedOver);
        data.put("availableToHandover", collected.subtract(handedOver));
        data.put("canExportHandover", ended && collected.signum() > 0);
        data.put("canExportDraft", collected.signum() > 0);
        data.put("warning", collected.signum() > 0 && !ended ? NOT_ENDED_WARNING : null);
        return data;
    }

    private Map<String, Object> campaign(Long id, boolean forUpdate) {
        return db.one("""
                SELECT id AS "id", code AS "code", title AS "title", status AS "status",
                       start_date AS "startDate", end_date AS "endDate", target_amount AS "targetAmount"
                FROM donation_campaign WHERE id = :id
                """ + (forUpdate ? " FOR UPDATE" : ""), Map.of("id", id)
        ).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đợt vận động"));
    }

    /** AC5: tổng tiền và số lượt đóng góp tính trực tiếp từ các khoản đã ghi nhận. */
    private Map<String, Object> totals(Object campaignId) {
        Map<String, Object> row = db.single("""
                SELECT COALESCE(SUM(amount), 0) AS "totalCollected", COUNT(*) AS "donationCount",
                       COUNT(DISTINCT household_id) AS "householdDonorCount",
                       COALESCE(SUM(CASE WHEN household_id IS NULL THEN 1 ELSE 0 END), 0) AS "externalDonationCount",
                       COALESCE(MAX(amount), 0) AS "maxDonation", COALESCE(MIN(amount), 0) AS "minDonation"
                FROM donation_record WHERE campaign_id = :id
                """, Map.of("id", campaignId));
        Map<String, Object> totals = new LinkedHashMap<>();
        totals.put("totalCollected", Db.vnd(row.get("totalCollected")));
        totals.put("donationCount", Db.longValue(row.get("donationCount")));
        totals.put("householdDonorCount", Db.longValue(row.get("householdDonorCount")));
        totals.put("externalDonationCount", Db.longValue(row.get("externalDonationCount")));
        totals.put("maxDonation", Db.vnd(row.get("maxDonation")));
        totals.put("minDonation", Db.vnd(row.get("minDonation")));
        return totals;
    }

    private BigDecimal handedOver(Object campaignId) {
        return Db.vnd(db.single("""
                SELECT COALESCE(SUM(amount), 0) AS "amount" FROM donation_handover
                WHERE campaign_id = :id AND status = 'ACTIVE'
                """, Map.of("id", campaignId)).get("amount"));
    }

    /** Đợt đã kết thúc: đã đóng, hoặc đã qua ngày kết thúc. */
    private boolean ended(Map<String, Object> campaign) {
        return "CLOSED".equals(campaign.get("status"))
                || LocalDate.now(clock).isAfter((LocalDate) campaign.get("endDate"));
    }

    private List<Map<String, Object>> donations(Object campaignId) {
        List<Map<String, Object>> rows = db.list("""
                SELECT d.donation_date AS "donationDate", d.donor_name AS "donorName",
                       a.apartment_no AS "apartmentNo", d.amount AS "amount", d.note AS "note",
                       u.full_name AS "recordedByName"
                FROM donation_record d
                LEFT JOIN household h ON h.id = d.household_id
                LEFT JOIN apartment a ON a.id = h.apartment_id
                LEFT JOIN app_user u ON u.id = d.recorded_by
                WHERE d.campaign_id = :id
                ORDER BY d.donation_date, d.id
                """, Map.of("id", campaignId));
        rows.forEach(row -> row.put("amount", Db.vnd(row.get("amount"))));
        return rows;
    }

    // =====================================================================
    // Xuất thống kê
    // =====================================================================

    @Transactional
    public ExportFile exportStatistics(Long campaignId, ExportFormat format, AppUser currentUser) {
        requireFormat(format, ExportFormat.XLSX, ExportFormat.PDF);
        Map<String, Object> stats = statistics(campaignId, 10);
        List<Map<String, Object>> donations = donations(campaignId);
        exportService.checkRowLimit(donations.size());

        ReportDocument document = new ReportDocument();
        document.title = "THỐNG KÊ ĐỢT VẬN ĐỘNG ĐÓNG GÓP";
        document.subtitles.add(stats.get("title") + " (" + stats.get("code") + ")");
        document.subtitles.add("Thời gian vận động: " + period(stats));
        document.subtitles.add("Thời điểm lập: " + DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
                .format(Instant.now(clock).atZone(com.example.bluemoon.config.TimeConfig.BUSINESS_ZONE))
                + " – Người lập: " + currentUser.getFullName());
        document.signatures = List.of("Người lập biểu", "Kế toán", "Trưởng Ban quản trị");

        List<Object[]> fields = new ArrayList<>();
        fields.add(new Object[]{"Trạng thái", Boolean.TRUE.equals(stats.get("ended")) ? "Đã kết thúc" : "Đang vận động"});
        fields.add(new Object[]{"Mục tiêu", stats.get("targetAmount")});
        fields.add(new Object[]{"Tổng số tiền đã vận động", stats.get("totalCollected")});
        fields.add(new Object[]{"Tỷ lệ so với mục tiêu (%)", stats.get("completionRate")});
        fields.add(new Object[]{"Số lượt đóng góp", stats.get("donationCount")});
        fields.add(new Object[]{"Số hộ tham gia", stats.get("householdDonorCount")});
        fields.add(new Object[]{"Số lượt ngoài chung cư", stats.get("externalDonationCount")});
        fields.add(new Object[]{"Tỷ lệ hộ tham gia (%)", stats.get("householdParticipationRate")});
        fields.add(new Object[]{"Đã giao nhận", stats.get("totalHandedOver")});
        fields.add(new Object[]{"Còn lại chưa giao", stats.get("availableToHandover")});
        document.fields("Tổng quan", fields);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> byFloor = (List<Map<String, Object>>) stats.get("byFloor");
        List<List<Object>> floorRows = new ArrayList<>();
        for (Map<String, Object> row : byFloor) {
            floorRows.add(Arrays.asList(row.get("floor") == null ? "Ngoài chung cư" : row.get("floor"),
                    row.get("totalHouseholds"), row.get("donatedHouseholds"), row.get("amount")));
        }
        document.table("Theo tầng", null, List.of("Tầng", "Số hộ", "Số hộ đóng góp", "Số tiền"),
                floorRows, List.of(3));

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> byDate = (List<Map<String, Object>>) stats.get("byDate");
        List<List<Object>> dateRows = new ArrayList<>();
        for (Map<String, Object> row : byDate) {
            dateRows.add(Arrays.asList(row.get("date"), row.get("donationCount"), row.get("amount")));
        }
        document.table("Theo ngày", null, List.of("Ngày", "Số lượt", "Số tiền"), dateRows, List.of(1, 2));

        List<List<Object>> lines = new ArrayList<>();
        int index = 1;
        for (Map<String, Object> row : donations) {
            lines.add(Arrays.asList(index++, row.get("donationDate"), row.get("donorName"), row.get("apartmentNo"),
                    row.get("amount"), row.get("note"), row.get("recordedByName")));
        }
        document.table("Danh sách đóng góp", "DanhSach",
                List.of("STT", "Ngày", "Người/Hộ đóng góp", "Căn hộ", "Số tiền", "Ghi chú", "Người ghi nhận"),
                lines, List.of(4));

        byte[] content = exportService.render(document, format);
        long logId = accessLogService.log("DONATION_STATISTICS", "EXPORT", format, null,
                Map.of("campaignId", campaignId), donations.size(), null, null, currentUser);
        String filename = "ThongKeDongGop_" + stats.get("code") + "_"
                + ExportService.stamp(LocalDate.now(clock)) + "." + format.name().toLowerCase();
        return new ExportFile(content, filename, format, logId, null);
    }

    // =====================================================================
    // Biên bản giao nhận
    // =====================================================================

    /** AC4: bản nháp để xem trước; không lưu, không sinh mã, có chữ chìm "BẢN NHÁP". */
    @Transactional
    public ExportFile exportDraft(Long campaignId, ExportFormat format, AppUser currentUser) {
        requireFormat(format, ExportFormat.PDF, ExportFormat.DOCX);
        Map<String, Object> campaign = campaign(campaignId, false);
        Map<String, Object> totals = totals(campaignId);
        BigDecimal collected = (BigDecimal) totals.get("totalCollected");
        requireDonations(campaignId, collected, "Đợt vận động chưa có khoản đóng góp, không thể xuất biên bản giao nhận");
        BigDecimal handedOver = handedOver(campaignId);
        BigDecimal available = collected.subtract(handedOver);

        Map<String, Object> handover = new LinkedHashMap<>();
        handover.put("campaignCode", campaign.get("code"));
        handover.put("campaignTitle", campaign.get("title"));
        handover.put("amount", available);
        handover.put("witnesses", List.of());
        handover.put("statsSnapshot", snapshot(totals, handedOver, BigDecimal.ZERO));

        ReportDocument document = handoverDocument(handover, campaign);
        document.watermark = "BẢN NHÁP";
        if (!ended(campaign)) {
            document.headerWarning = "Đợt vận động chưa kết thúc – số liệu có thể thay đổi";
        }
        byte[] content = exportService.render(document, format);
        long logId = accessLogService.log("DONATION_HANDOVER_DRAFT", "EXPORT", format, null,
                Map.of("campaignId", campaignId), document.rowCount(), null, null, currentUser);
        String filename = "BienBanGiaoNhan_NHAP_" + campaign.get("code") + "." + format.name().toLowerCase();
        return new ExportFile(content, filename, format, logId, "DRAFT");
    }

    /** AC2: lập biên bản chính thức; một đợt có thể giao nhận nhiều lần đến khi hết tiền. */
    @Transactional
    public Map<String, Object> create(Long campaignId, CreateDonationHandoverRequest request, AppUser currentUser) {
        // Khóa dòng đợt vận động để hai lần lập đồng thời không cùng giao vượt số tiền còn lại.
        Map<String, Object> campaign = campaign(campaignId, true);
        Map<String, Object> totals = totals(campaignId);
        BigDecimal collected = (BigDecimal) totals.get("totalCollected");
        requireDonations(campaignId, collected, "Đợt vận động chưa có khoản đóng góp, không thể lập biên bản giao nhận");
        if (!ended(campaign)) {
            Map<String, Object> details = new LinkedHashMap<>();
            details.put("campaignId", campaignId);
            details.put("status", campaign.get("status"));
            details.put("endDate", campaign.get("endDate"));
            details.put("draftAvailable", true);
            throw new CampaignNotEndedException(
                    "Đợt vận động chưa kết thúc, chỉ có thể xuất bản nháp biên bản", details);
        }

        LocalDate today = LocalDate.now(clock);
        if (request.handoverDate().isAfter(today)) {
            throw new AppValidationException(Map.of("handoverDate", "Ngày giao nhận không được ở tương lai"));
        }
        if (request.handoverDate().isBefore((LocalDate) campaign.get("startDate"))) {
            throw new AppValidationException(
                    Map.of("handoverDate", "Ngày giao nhận không được sớm hơn ngày bắt đầu đợt vận động"));
        }
        BigDecimal amount = Db.vnd(request.amount());
        if (amount.signum() <= 0) {
            throw new AppValidationException(Map.of("amount", "Số tiền giao nhận phải lớn hơn 0"));
        }

        BigDecimal handedOver = handedOver(campaignId);
        BigDecimal available = collected.subtract(handedOver);
        if (amount.compareTo(available) > 0) {
            Map<String, Object> details = new LinkedHashMap<>();
            details.put("totalCollected", collected);
            details.put("totalHandedOver", handedOver);
            details.put("availableAmount", available);
            details.put("requestedAmount", amount);
            throw new HandoverAmountExceededException(
                    "Số tiền giao nhận vượt quá số tiền còn lại chưa giao", details);
        }

        List<Map<String, Object>> witnesses = new ArrayList<>();
        if (request.witnesses() != null) {
            for (CreateDonationHandoverRequest.Witness witness : request.witnesses()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("fullName", witness.fullName().trim());
                item.put("position", witness.position().trim());
                witnesses.add(item);
            }
        }

        Instant now = Instant.now(clock);
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("code", "TMP-" + UUID.randomUUID().toString().substring(0, 20));
        params.put("campaignId", campaignId);
        params.put("handoverDate", request.handoverDate());
        params.put("amount", amount);
        params.put("location", request.location().trim());
        params.put("delivererRepresentative", request.delivererRepresentative().trim());
        params.put("delivererPosition", request.delivererPosition().trim());
        params.put("receiverOrganization", request.receiverOrganization().trim());
        params.put("receiverRepresentative", request.receiverRepresentative().trim());
        params.put("receiverPosition", request.receiverPosition().trim());
        params.put("receiverPhone", trimToNull(request.receiverPhone()));
        params.put("witnesses", objectMapper.writeValueAsString(witnesses));
        params.put("snapshot", objectMapper.writeValueAsString(
                snapshot(totals, handedOver, available.subtract(amount))));
        params.put("note", trimToNull(request.note()));
        params.put("createdBy", currentUser.getId());
        params.put("createdAt", now);

        long id = db.insert("""
                INSERT INTO donation_handover (code, campaign_id, handover_date, amount, location,
                        deliverer_representative, deliverer_position, receiver_organization,
                        receiver_representative, receiver_position, receiver_phone, witnesses, stats_snapshot,
                        note, status, created_by, created_at)
                VALUES (:code, :campaignId, :handoverDate, :amount, :location,
                        :delivererRepresentative, :delivererPosition, :receiverOrganization,
                        :receiverRepresentative, :receiverPosition, :receiverPhone, %s, %s,
                        :note, 'ACTIVE', :createdBy, :createdAt)
                """.formatted(db.json("witnesses"), db.json("snapshot")), params);

        // Mã biên bản gắn với id nên không trùng kể cả khi nhiều người lập cùng lúc.
        String code = "BBGN-%s-%04d".formatted(today.format(DateTimeFormatter.ofPattern("yyyyMM")), id);
        db.update("UPDATE donation_handover SET code = :code WHERE id = :id", Map.of("code", code, "id", id));
        return get(id);
    }

    private static Map<String, Object> snapshot(Map<String, Object> totals, BigDecimal before, BigDecimal remaining) {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("totalCollected", totals.get("totalCollected"));
        snapshot.put("donationCount", totals.get("donationCount"));
        snapshot.put("householdDonorCount", totals.get("householdDonorCount"));
        snapshot.put("totalHandedOverBefore", before);
        snapshot.put("remainingAfterHandover", remaining);
        return snapshot;
    }

    private static void requireDonations(Long campaignId, BigDecimal collected, String message) {
        if (collected.signum() <= 0) {
            Map<String, Object> details = new LinkedHashMap<>();
            details.put("campaignId", campaignId);
            details.put("totalCollected", 0);
            throw new NoDonationsException(message, details);
        }
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> list(Long campaignId, String status) {
        campaign(campaignId, false);
        String effective = Db.hasText(status) ? status.trim().toUpperCase() : "ALL";
        if (!Set.of("ALL", "ACTIVE", "CANCELLED").contains(effective)) {
            throw new AppValidationException(Map.of("status", "Trạng thái biên bản không hợp lệ"));
        }
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("id", campaignId);
        String filter = "";
        if (!"ALL".equals(effective)) {
            filter = " AND dh.status = :status";
            params.put("status", effective);
        }
        List<Map<String, Object>> rows = db.list("""
                SELECT dh.id AS "id", dh.code AS "code", dh.handover_date AS "handoverDate", dh.amount AS "amount",
                       dh.receiver_organization AS "receiverOrganization", dh.status AS "status",
                       u.full_name AS "createdByName", dh.created_at AS "createdAt"
                FROM donation_handover dh
                JOIN app_user u ON u.id = dh.created_by
                WHERE dh.campaign_id = :id %s
                ORDER BY dh.created_at DESC, dh.id DESC
                """.formatted(filter), params);
        rows.forEach(row -> row.put("amount", Db.vnd(row.get("amount"))));
        return rows;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> get(Long handoverId) {
        return toResponse(row(handoverId, false));
    }

    /** Hủy biên bản lập sai: không xóa, số tiền được trả lại phần "còn lại chưa giao". */
    @Transactional
    public Map<String, Object> cancel(Long handoverId, String reason, AppUser currentUser) {
        Map<String, Object> row = row(handoverId, true);
        if (!"ACTIVE".equals(row.get("status"))) {
            Map<String, Object> details = new LinkedHashMap<>();
            details.put("from", row.get("status"));
            details.put("to", "CANCELLED");
            throw new InvalidStatusTransitionException("Chỉ có thể hủy biên bản đang có hiệu lực", details);
        }
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("id", handoverId);
        params.put("reason", reason.trim());
        params.put("userId", currentUser.getId());
        params.put("now", Instant.now(clock));
        db.update("""
                UPDATE donation_handover
                   SET status = 'CANCELLED', cancel_reason = :reason, cancelled_by = :userId, cancelled_at = :now
                 WHERE id = :id
                """, params);
        return get(handoverId);
    }

    /** AC2: xuất biên bản chính thức để in, ký. Biên bản đã hủy vẫn xuất được nhưng có chữ chìm "ĐÃ HỦY". */
    @Transactional
    public ExportFile export(Long handoverId, ExportFormat format, AppUser currentUser) {
        requireFormat(format, ExportFormat.PDF, ExportFormat.DOCX);
        Map<String, Object> handover = get(handoverId);
        Map<String, Object> campaign = campaign(((Number) handover.get("campaignId")).longValue(), false);

        ReportDocument document = handoverDocument(handover, campaign);
        if ("CANCELLED".equals(handover.get("status"))) {
            document.watermark = "ĐÃ HỦY";
        }
        byte[] content = exportService.render(document, format);
        long logId = accessLogService.log("DONATION_HANDOVER", "EXPORT", format, null,
                Map.of("handoverId", handoverId), document.rowCount(), null, null, currentUser);
        String filename = "BienBanGiaoNhan_" + handover.get("code") + "." + format.name().toLowerCase();
        return new ExportFile(content, filename, format, logId, "OFFICIAL");
    }

    private Map<String, Object> row(Long handoverId, boolean forUpdate) {
        if (forUpdate) {
            db.list("SELECT id FROM donation_handover WHERE id = :id FOR UPDATE", Map.of("id", handoverId));
        }
        return db.one("""
                SELECT dh.id AS "id", dh.code AS "code", dh.campaign_id AS "campaignId",
                       c.code AS "campaignCode", c.title AS "campaignTitle",
                       dh.handover_date AS "handoverDate", dh.amount AS "amount", dh.location AS "location",
                       dh.deliverer_representative AS "delivererRepresentative",
                       dh.deliverer_position AS "delivererPosition",
                       dh.receiver_organization AS "receiverOrganization",
                       dh.receiver_representative AS "receiverRepresentative",
                       dh.receiver_position AS "receiverPosition", dh.receiver_phone AS "receiverPhone",
                       dh.witnesses AS "witnesses", dh.stats_snapshot AS "statsSnapshot", dh.note AS "note",
                       dh.status AS "status", dh.cancel_reason AS "cancelReason",
                       dh.cancelled_at AS "cancelledAt", dh.created_at AS "createdAt",
                       (SELECT u.full_name FROM app_user u WHERE u.id = dh.created_by) AS "createdByName",
                       (SELECT u.full_name FROM app_user u WHERE u.id = dh.cancelled_by) AS "cancelledByName"
                FROM donation_handover dh
                JOIN donation_campaign c ON c.id = dh.campaign_id
                WHERE dh.id = :id
                """, Map.of("id", handoverId)
        ).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy biên bản giao nhận"));
    }

    private Map<String, Object> toResponse(Map<String, Object> row) {
        BigDecimal amount = Db.vnd(row.get("amount"));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", row.get("id"));
        data.put("code", row.get("code"));
        data.put("campaignId", row.get("campaignId"));
        data.put("campaignCode", row.get("campaignCode"));
        data.put("campaignTitle", row.get("campaignTitle"));
        data.put("handoverDate", row.get("handoverDate"));
        data.put("amount", amount);
        data.put("amountInWords", VndNumberToWords.convert(amount));
        data.put("location", row.get("location"));

        Map<String, Object> deliverer = new LinkedHashMap<>();
        deliverer.put("representative", row.get("delivererRepresentative"));
        deliverer.put("position", row.get("delivererPosition"));
        data.put("deliverer", deliverer);

        Map<String, Object> receiver = new LinkedHashMap<>();
        receiver.put("organization", row.get("receiverOrganization"));
        receiver.put("representative", row.get("receiverRepresentative"));
        receiver.put("position", row.get("receiverPosition"));
        receiver.put("phone", row.get("receiverPhone"));
        data.put("receiver", receiver);

        data.put("witnesses", json(row.get("witnesses"), List.of()));
        data.put("statsSnapshot", json(row.get("statsSnapshot"), Map.of()));
        data.put("note", row.get("note"));
        data.put("status", row.get("status"));
        data.put("createdByName", row.get("createdByName"));
        data.put("createdAt", row.get("createdAt"));
        if ("CANCELLED".equals(row.get("status"))) {
            data.put("cancelReason", row.get("cancelReason"));
            data.put("cancelledByName", row.get("cancelledByName"));
            data.put("cancelledAt", row.get("cancelledAt"));
        }
        return data;
    }

    private Object json(Object raw, Object fallback) {
        if (raw == null) {
            return fallback;
        }
        return objectMapper.readValue(raw.toString(), Object.class);
    }

    // =====================================================================
    // Bố cục biên bản (dùng chung cho bản nháp và bản chính thức)
    // =====================================================================

    @SuppressWarnings("unchecked")
    private ReportDocument handoverDocument(Map<String, Object> handover, Map<String, Object> campaign) {
        Map<String, Object> snapshot = (Map<String, Object>) handover.get("statsSnapshot");
        Map<String, Object> deliverer = (Map<String, Object>) handover.getOrDefault("deliverer", Map.of());
        Map<String, Object> receiver = (Map<String, Object>) handover.getOrDefault("receiver", Map.of());
        List<Map<String, Object>> witnesses = (List<Map<String, Object>>) handover.get("witnesses");
        LocalDate date = (LocalDate) handover.get("handoverDate");
        BigDecimal amount = Db.vnd(handover.get("amount"));

        ReportDocument document = new ReportDocument();
        document.landscape = false;
        document.nationalHeader = true;
        document.documentNumber = (String) handover.get("code");
        document.title = "BIÊN BẢN GIAO NHẬN TIỀN ỦNG HỘ";
        document.subtitles.add("Quỹ / đợt vận động: " + handover.get("campaignTitle")
                + " (" + handover.get("campaignCode") + ")");

        document.text((date == null
                ? "Hôm nay, ngày ...... tháng ...... năm ........"
                : "Hôm nay, ngày %02d tháng %02d năm %d".formatted(
                        date.getDayOfMonth(), date.getMonthValue(), date.getYear()))
                + ", tại " + orBlank(handover.get("location")) + ", chúng tôi gồm:");

        document.boldText("BÊN GIAO (BÊN A): Ban quản trị chung cư BlueMoon");
        document.text("Người đại diện: " + orBlank(deliverer.get("representative"))
                + " – Chức vụ: " + orBlank(deliverer.get("position")));
        document.boldText("BÊN NHẬN (BÊN B): " + orBlank(receiver.get("organization")));
        document.text("Người đại diện: " + orBlank(receiver.get("representative"))
                + " – Chức vụ: " + orBlank(receiver.get("position"))
                + " – Điện thoại: " + orBlank(receiver.get("phone")));
        if (witnesses != null && !witnesses.isEmpty()) {
            document.boldText("NGƯỜI CHỨNG KIẾN:");
            for (Map<String, Object> witness : witnesses) {
                document.text("- " + witness.get("fullName") + " – " + witness.get("position"));
            }
        }

        List<Object[]> fields = new ArrayList<>();
        fields.add(new Object[]{"Thời gian vận động", period(campaign)});
        fields.add(new Object[]{"Tổng số tiền vận động được", money(snapshot.get("totalCollected"))});
        fields.add(new Object[]{"Số lượt đóng góp", snapshot.get("donationCount")});
        fields.add(new Object[]{"Số hộ đóng góp", snapshot.get("householdDonorCount")});
        fields.add(new Object[]{"Số tiền đã giao các lần trước", money(snapshot.get("totalHandedOverBefore"))});
        fields.add(new Object[]{"Số tiền giao nhận lần này", money(amount)});
        fields.add(new Object[]{"Bằng chữ", VndNumberToWords.convert(amount)});
        fields.add(new Object[]{"Số tiền còn lại sau giao nhận", money(snapshot.get("remainingAfterHandover"))});
        if (handover.get("note") != null) {
            fields.add(new Object[]{"Ghi chú", handover.get("note")});
        }
        document.fields("NỘI DUNG GIAO NHẬN", fields);
        document.text("Hai bên đã kiểm đếm, giao và nhận đủ số tiền nêu trên. "
                + "Biên bản được lập thành 02 bản có giá trị như nhau, mỗi bên giữ 01 bản.");
        document.signatures = List.of("Đại diện Bên giao", "Đại diện Bên nhận", "Người chứng kiến");

        List<List<Object>> lines = new ArrayList<>();
        int index = 1;
        for (Map<String, Object> row : donations(campaign.get("id"))) {
            lines.add(Arrays.asList(index++, row.get("donorName"), row.get("apartmentNo"),
                    row.get("donationDate"), row.get("amount")));
        }
        exportService.checkRowLimit(lines.size());
        document.appendix.add(new ReportDocument.Table("PHỤ LỤC: DANH SÁCH CÁC KHOẢN ĐÓNG GÓP", "PhuLuc",
                List.of("STT", "Người/Hộ đóng góp", "Căn hộ", "Ngày", "Số tiền"), lines, List.of(4)));
        return document;
    }

    private static String period(Map<String, Object> campaign) {
        return ((LocalDate) campaign.get("startDate")).format(DMY) + " – "
                + ((LocalDate) campaign.get("endDate")).format(DMY);
    }

    private static String money(Object value) {
        return "%,d đồng".formatted(Db.vnd(value).toBigInteger()).replace(',', '.');
    }

    private static String orBlank(Object value) {
        return value == null || value.toString().isBlank() ? BLANK : value.toString();
    }

    private static String trimToNull(String value) {
        return Db.hasText(value) ? value.trim() : null;
    }

    private static void requireFormat(ExportFormat format, ExportFormat first, ExportFormat second) {
        if (format != first && format != second) {
            throw new AppValidationException(
                    Map.of("format", "Định dạng xuất phải là " + first + " hoặc " + second));
        }
    }
}
