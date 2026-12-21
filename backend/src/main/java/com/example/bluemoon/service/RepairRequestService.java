package com.example.bluemoon.service;

import com.example.bluemoon.config.TimeConfig;
import com.example.bluemoon.dto.CreateRepairRequest;
import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.dto.RepairStatusRequest;
import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.exception.ForbiddenException;
import com.example.bluemoon.exception.InvalidStatusTransitionException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.model.enums.NotificationPriority;
import com.example.bluemoon.model.enums.NotificationType;
import com.example.bluemoon.model.enums.RepairCategory;
import com.example.bluemoon.model.enums.RepairStatus;
import com.example.bluemoon.support.Db;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * US-31, US-32: yêu cầu sửa chữa / phản ánh sự cố kỹ thuật.
 * <p>
 * Cư dân gửi và theo dõi yêu cầu của chính mình; Ban quản trị và Kế toán tiếp nhận, đổi trạng
 * thái. Nội dung yêu cầu chỉ ghi một lần lúc tạo; mỗi lần đổi trạng thái thêm một dòng vào
 * {@code repair_request_history} (US-32 AC5).
 */
@Service
@RequiredArgsConstructor
public class RepairRequestService {

    /** DONE và REJECTED là trạng thái kết thúc: không quay lại NEW / IN_PROGRESS (US-32 AC3). */
    private static final Map<RepairStatus, Set<RepairStatus>> TRANSITIONS = new EnumMap<>(Map.of(
            RepairStatus.NEW, EnumSet.of(RepairStatus.IN_PROGRESS, RepairStatus.DONE, RepairStatus.REJECTED),
            RepairStatus.IN_PROGRESS, EnumSet.of(RepairStatus.DONE, RepairStatus.REJECTED),
            RepairStatus.DONE, EnumSet.noneOf(RepairStatus.class),
            RepairStatus.REJECTED, EnumSet.noneOf(RepairStatus.class)
    ));

    private static final Map<RepairStatus, String> STATUS_LABELS = Map.of(
            RepairStatus.NEW, "Mới",
            RepairStatus.IN_PROGRESS, "Đang xử lý",
            RepairStatus.DONE, "Đã xong",
            RepairStatus.REJECTED, "Từ chối"
    );

    private static final String SELECT_REPAIR = """
            SELECT r.id AS "id", r.code AS "code", r.category AS "category", r.title AS "title",
                   r.description AS "description", r.location AS "location", r.occurred_at AS "occurredAt",
                   r.attachment_urls AS "attachmentUrls", r.status AS "status",
                   r.created_by AS "senderUserId", u.full_name AS "senderFullName",
                   h.id AS "householdId", h.household_code AS "householdCode", a.apartment_no AS "apartmentNo",
                   r.resolved_at AS "resolvedAt", r.created_at AS "createdAt", r.updated_at AS "updatedAt"
            FROM repair_request r
            JOIN app_user u ON u.id = r.created_by
            JOIN household h ON h.id = r.household_id
            LEFT JOIN apartment a ON a.id = h.apartment_id
            """;

    static final int MAX_ATTACHMENTS = 5;
    static final long MAX_ATTACHMENT_BYTES = 5L * 1024 * 1024;
    private static final int MAX_PENDING_ATTACHMENTS = 20;

    private final Db db;
    private final Clock clock;
    private final CurrentHouseholdResolver currentHouseholdResolver;
    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    public static boolean canTransition(RepairStatus from, RepairStatus to) {
        return TRANSITIONS.getOrDefault(from, Set.of()).contains(to);
    }

    // =====================================================================
    // Cư dân
    // =====================================================================

    @Transactional
    public Map<String, Object> create(CreateRepairRequest request, AppUser currentUser) {
        List<String> attachments = request.attachmentUrls() == null ? List.of() : request.attachmentUrls();
        for (String url : attachments) {
            if (url == null || !url.matches("(?i)^https?://\\S+$") || url.length() > 500) {
                throw new AppValidationException(
                        Map.of("attachmentUrls", "Tệp đính kèm phải là đường dẫn http(s) hợp lệ"));
            }
        }
        List<Long> attachmentIds = request.attachmentIds() == null
                ? List.of()
                : request.attachmentIds().stream().distinct().toList();
        if (attachments.size() + attachmentIds.size() > MAX_ATTACHMENTS) {
            throw new AppValidationException(
                    Map.of("attachmentIds", "Tối đa " + MAX_ATTACHMENTS + " tệp đính kèm cho một yêu cầu"));
        }
        Instant now = Instant.now(clock);
        Instant occurredAt = request.occurredAt() == null
                ? null
                : request.occurredAt().atZone(TimeConfig.BUSINESS_ZONE).toInstant();
        if (occurredAt != null && occurredAt.isAfter(now.plusSeconds(300))) {
            throw new AppValidationException(
                    Map.of("occurredAt", "Thời điểm xảy ra không được ở tương lai"));
        }

        // Hộ và người gửi lấy từ tài khoản đăng nhập, client không truyền được.
        Household household = currentHouseholdResolver.resolve(currentUser);

        String description = request.description().trim();
        String title = request.title() == null || request.title().isBlank()
                ? description.substring(0, Math.min(description.length(), 80))
                : request.title().trim();

        Map<String, Object> params = new LinkedHashMap<>();
        params.put("code", "TMP-" + currentUser.getId() + "-" + System.nanoTime());
        params.put("createdBy", currentUser.getId());
        params.put("householdId", household.getId());
        params.put("residentId", currentUser.getResidentId());
        params.put("category", request.category().name());
        params.put("title", title);
        params.put("description", description);
        params.put("location", request.location().trim());
        params.put("attachments", objectMapper.writeValueAsString(attachments));
        params.put("now", now);

        long id = db.insert("""
                INSERT INTO repair_request (code, created_by, household_id, resident_id, category, title,
                                            description, location, attachment_urls, status,
                                            created_at, updated_at)
                VALUES (:code, :createdBy, :householdId, :residentId, :category, :title,
                        :description, :location, %s, 'NEW', :now, :now)
                """.formatted(db.json("attachments")), params);

        // Mã SC-yyyyMM-xxxx sinh từ id nên không trùng khi nhiều người gửi cùng lúc (US-31 AC5).
        String code = "SC-%s-%04d".formatted(YearMonth.now(clock).toString().replace("-", ""), id);
        Map<String, Object> update = new LinkedHashMap<>();
        update.put("code", code);
        update.put("id", id);
        db.update("UPDATE repair_request SET code = :code WHERE id = :id", update);
        if (occurredAt != null) {
            // Tách riêng để không phải truyền tham số thời gian null (PostgreSQL không suy được kiểu).
            db.update("UPDATE repair_request SET occurred_at = :occurredAt WHERE id = :id",
                    Map.of("occurredAt", occurredAt, "id", id));
        }
        for (Long attachmentId : attachmentIds) {
            // Chỉ gắn được ảnh do chính mình tải lên và chưa thuộc yêu cầu nào.
            int linked = attachmentId == null ? 0 : db.update("""
                    UPDATE repair_attachment SET repair_request_id = :requestId
                    WHERE id = :id AND uploaded_by = :userId AND repair_request_id IS NULL
                    """, Map.of("requestId", id, "id", attachmentId, "userId", currentUser.getId()));
            if (linked == 0) {
                throw new AppValidationException(
                        Map.of("attachmentIds", "Ảnh đính kèm không hợp lệ hoặc đã được dùng cho yêu cầu khác"));
            }
        }
        insertHistory(id, null, RepairStatus.NEW, null, currentUser);
        return detail(id);
    }

    /** US-31: tải một ảnh sự cố lên trước khi gửi yêu cầu; ảnh lưu trong CSDL. */
    @Transactional
    public Map<String, Object> uploadAttachment(MultipartFile file, AppUser currentUser) {
        Household household = currentHouseholdResolver.resolve(currentUser);
        if (file == null || file.isEmpty()) {
            throw new AppValidationException(Map.of("file", "Vui lòng chọn ảnh"));
        }
        if (file.getSize() > MAX_ATTACHMENT_BYTES) {
            throw new AppValidationException(Map.of("file", "Ảnh tối đa 5 MB"));
        }
        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException e) {
            throw new AppValidationException(Map.of("file", "Không đọc được tệp tải lên"));
        }
        // Loại ảnh xác định theo nội dung tệp, không tin Content-Type do trình duyệt gửi.
        String contentType = sniffImageType(content);
        if (contentType == null) {
            throw new AppValidationException(Map.of("file", "Chỉ nhận ảnh JPG, PNG hoặc WEBP"));
        }
        if (db.count("""
                SELECT COUNT(*) FROM repair_attachment
                WHERE uploaded_by = :userId AND repair_request_id IS NULL
                """, Map.of("userId", currentUser.getId())) >= MAX_PENDING_ATTACHMENTS) {
            throw new AppValidationException(
                    Map.of("file", "Bạn đang có quá nhiều ảnh chưa gửi kèm yêu cầu nào"));
        }
        String name = file.getOriginalFilename() == null || file.getOriginalFilename().isBlank()
                ? "anh-su-co"
                : file.getOriginalFilename().replaceAll("[\\\\/\\p{Cntrl}]", "_");
        name = name.length() > 200 ? name.substring(name.length() - 200) : name;

        Map<String, Object> params = new LinkedHashMap<>();
        params.put("householdId", household.getId());
        params.put("userId", currentUser.getId());
        params.put("fileName", name);
        params.put("contentType", contentType);
        params.put("size", (long) content.length);
        params.put("content", content);
        params.put("now", Instant.now(clock));
        long id = db.insert("""
                INSERT INTO repair_attachment (household_id, uploaded_by, file_name, content_type, size_bytes,
                                               content, created_at)
                VALUES (:householdId, :userId, :fileName, :contentType, :size, :content, :now)
                """, params);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", id);
        data.put("fileName", name);
        data.put("contentType", contentType);
        data.put("sizeBytes", (long) content.length);
        return data;
    }

    /** Nội dung ảnh: cư dân chỉ lấy được ảnh của hộ mình; BQT / Kế toán lấy được mọi ảnh đã gửi kèm yêu cầu. */
    @Transactional(readOnly = true)
    public AttachmentContent loadAttachment(Long attachmentId, AppUser currentUser, boolean staff) {
        Map<String, Object> row = db.one("""
                SELECT household_id AS "householdId", uploaded_by AS "uploadedBy",
                       repair_request_id AS "requestId", file_name AS "fileName",
                       content_type AS "contentType", content AS "content"
                FROM repair_attachment WHERE id = :id
                """, Map.of("id", attachmentId)
        ).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ảnh đính kèm"));
        if (staff) {
            if (row.get("requestId") == null) {
                throw new ResourceNotFoundException("Không tìm thấy ảnh đính kèm");
            }
        } else {
            boolean sameHousehold = Db.longValue(row.get("householdId"))
                    == currentHouseholdResolver.resolve(currentUser).getId();
            boolean visible = row.get("requestId") == null
                    ? Db.longValue(row.get("uploadedBy")) == currentUser.getId()
                    : sameHousehold;
            if (!visible) {
                throw new ForbiddenException("Bạn không có quyền xem ảnh đính kèm này");
            }
        }
        return new AttachmentContent(
                (String) row.get("fileName"), (String) row.get("contentType"), (byte[]) row.get("content"));
    }

    public record AttachmentContent(String fileName, String contentType, byte[] content) {
    }

    static String sniffImageType(byte[] b) {
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            return "image/png";
        }
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return "image/webp";
        }
        return null;
    }

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> listMine(
            AppUser currentUser, RepairStatus status, RepairCategory category, Integer page, Integer size
    ) {
        Map<String, Object> params = new LinkedHashMap<>();
        // Mọi tài khoản cư dân trong hộ đều thấy yêu cầu của hộ, vì thông báo tiến độ gửi cho cả hộ.
        params.put("householdId", currentHouseholdResolver.resolve(currentUser).getId());
        StringBuilder sql = new StringBuilder(SELECT_REPAIR).append(" WHERE r.household_id = :householdId");
        appendFilters(sql, params, status, category);
        return summaries(db.page(sql.toString(), "r.created_at DESC, r.id DESC", params, page, size));
    }

    /** US-31 AC4: chỉ cư dân thuộc hộ đã gửi mới xem được yêu cầu; hộ khác bị từ chối. */
    @Transactional(readOnly = true)
    public Map<String, Object> getMine(Long id, AppUser currentUser) {
        Map<String, Object> owner = db.one(
                "SELECT household_id AS \"householdId\" FROM repair_request WHERE id = :id", Map.of("id", id)
        ).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu sửa chữa"));
        if (Db.longValue(owner.get("householdId")) != currentHouseholdResolver.resolve(currentUser).getId()) {
            throw new ForbiddenException("Bạn không có quyền xem yêu cầu sửa chữa này");
        }
        return detail(id);
    }

    // =====================================================================
    // Ban quản trị / Kế toán
    // =====================================================================

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> listAll(
            RepairStatus status, RepairCategory category, String keyword, Integer page, Integer size
    ) {
        Map<String, Object> params = new LinkedHashMap<>();
        StringBuilder sql = new StringBuilder(SELECT_REPAIR).append(" WHERE 1 = 1");
        appendFilters(sql, params, status, category);
        if (Db.hasText(keyword)) {
            sql.append("""
                     AND (LOWER(r.code) LIKE :kw OR LOWER(r.title) LIKE :kw
                          OR LOWER(r.description) LIKE :kw OR LOWER(r.location) LIKE :kw
                          OR LOWER(u.full_name) LIKE :kw OR LOWER(h.household_code) LIKE :kw
                          OR LOWER(COALESCE(a.apartment_no, '')) LIKE :kw)
                    """);
            params.put("kw", Db.like(keyword));
        }
        return summaries(db.page(sql.toString(), "r.created_at DESC, r.id DESC", params, page, size));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getForStaff(Long id) {
        return detail(id);
    }

    @Transactional
    public Map<String, Object> updateStatus(Long id, RepairStatusRequest request, AppUser currentUser) {
        Map<String, Object> row = db.one(
                "SELECT status AS \"status\" FROM repair_request WHERE id = :id FOR UPDATE", Map.of("id", id)
        ).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu sửa chữa"));
        RepairStatus from = RepairStatus.valueOf((String) row.get("status"));
        RepairStatus to = request.status();
        String note = request.note() == null || request.note().isBlank() ? null : request.note().trim();

        if (!canTransition(from, to)) {
            throw new InvalidStatusTransitionException(
                    "Không thể chuyển sang trạng thái này",
                    Map.of("from", from.name(), "to", to.name())
            );
        }
        if (to == RepairStatus.REJECTED && note == null) {
            throw new AppValidationException(Map.of("note", "Vui lòng nhập lý do từ chối"));
        }

        Instant now = Instant.now(clock);
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("id", id);
        params.put("status", to.name());
        params.put("now", now);
        if (to == RepairStatus.IN_PROGRESS) {
            db.update("UPDATE repair_request SET status = :status, updated_at = :now WHERE id = :id", params);
        } else {
            db.update("""
                    UPDATE repair_request SET status = :status, resolved_at = :now, updated_at = :now
                    WHERE id = :id
                    """, params);
        }
        insertHistory(id, from, to, note, currentUser);
        notifySender(id, to, note, currentUser);
        return detail(id);
    }

    // =====================================================================
    // Nội bộ
    // =====================================================================

    private void insertHistory(Long id, RepairStatus from, RepairStatus to, String note, AppUser actor) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("repairId", id);
        params.put("toStatus", to.name());
        params.put("changedBy", actor.getId());
        params.put("now", Instant.now(clock));
        // Cột tùy chọn chỉ đưa vào câu lệnh khi có giá trị để không truyền tham số null chưa rõ kiểu.
        StringBuilder columns = new StringBuilder("repair_request_id, to_status, changed_by, changed_at");
        StringBuilder values = new StringBuilder(":repairId, :toStatus, :changedBy, :now");
        if (from != null) {
            columns.append(", from_status");
            values.append(", :fromStatus");
            params.put("fromStatus", from.name());
        }
        if (note != null) {
            columns.append(", note");
            values.append(", :note");
            params.put("note", note);
        }
        db.update("INSERT INTO repair_request_history (" + columns + ") VALUES (" + values + ")", params);
    }

    /** Báo cho hộ của người gửi khi yêu cầu đổi trạng thái (US-32 AC2). */
    private void notifySender(Long id, RepairStatus to, String note, AppUser actor) {
        Map<String, Object> row = db.one("""
                SELECT household_id AS "householdId", code AS "code", title AS "title"
                FROM repair_request WHERE id = :id
                """, Map.of("id", id)).orElse(null);
        if (row == null) {
            return;
        }
        String code = (String) row.get("code");
        String title = "Cập nhật yêu cầu sửa chữa %s".formatted(code);
        StringBuilder content = new StringBuilder("Yêu cầu sửa chữa \"")
                .append(row.get("title")).append("\" (").append(code)
                .append(") đã chuyển sang trạng thái: ").append(STATUS_LABELS.get(to)).append('.');
        if (note != null) {
            content.append("\n\nGhi chú: ").append(note);
        }
        notificationService.notifyHousehold(
                Db.longValue(row.get("householdId")),
                NotificationType.GENERAL,
                NotificationPriority.IMPORTANT,
                title,
                content.toString(),
                actor
        );
    }

    private Map<String, Object> detail(Long id) {
        Map<String, Object> row = db.one(SELECT_REPAIR + " WHERE r.id = :id", Map.of("id", id))
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu sửa chữa"));
        List<Map<String, Object>> history = db.list("""
                SELECT rh.id AS "id", rh.from_status AS "fromStatus", rh.to_status AS "toStatus",
                       rh.note AS "note", cu.full_name AS "changedByName", rh.changed_at AS "changedAt"
                FROM repair_request_history rh
                JOIN app_user cu ON cu.id = rh.changed_by
                WHERE rh.repair_request_id = :id
                ORDER BY rh.changed_at, rh.id
                """, Map.of("id", id));

        Map<String, Object> data = base(row);
        data.put("description", row.get("description"));
        data.put("attachmentUrls", parseAttachments(row.get("attachmentUrls")));
        data.put("attachments", db.list("""
                SELECT id AS "id", file_name AS "fileName", content_type AS "contentType",
                       size_bytes AS "sizeBytes"
                FROM repair_attachment WHERE repair_request_id = :id ORDER BY id
                """, Map.of("id", id)));
        data.put("history", history);
        return data;
    }

    private PageResponse<Map<String, Object>> summaries(PageResponse<Map<String, Object>> rows) {
        List<Map<String, Object>> content = rows.content().stream().map(row -> {
            Map<String, Object> item = base(row);
            String text = (String) row.get("description");
            item.put("descriptionPreview", text.length() > 120 ? text.substring(0, 120) + "..." : text);
            return item;
        }).toList();
        return new PageResponse<>(content, rows.page(), rows.size(), rows.totalElements(), rows.totalPages());
    }

    private static Map<String, Object> base(Map<String, Object> row) {
        Map<String, Object> data = new LinkedHashMap<>();
        for (String key : List.of("id", "code", "category", "title", "location", "occurredAt", "status")) {
            data.put(key, row.get(key));
        }
        Map<String, Object> household = new LinkedHashMap<>();
        household.put("id", row.get("householdId"));
        household.put("householdCode", row.get("householdCode"));
        household.put("apartmentNo", row.get("apartmentNo"));
        Map<String, Object> sender = new LinkedHashMap<>();
        sender.put("userId", row.get("senderUserId"));
        sender.put("fullName", row.get("senderFullName"));
        sender.put("household", household);
        data.put("sender", sender);
        data.put("resolvedAt", row.get("resolvedAt"));
        data.put("createdAt", row.get("createdAt"));
        data.put("updatedAt", row.get("updatedAt"));
        return data;
    }

    private List<String> parseAttachments(Object raw) {
        if (raw == null) {
            return List.of();
        }
        try {
            return objectMapper.readValue(raw.toString(), new TypeReference<List<String>>() {
            });
        } catch (RuntimeException e) {
            return List.of();
        }
    }

    private static void appendFilters(
            StringBuilder sql, Map<String, Object> params, RepairStatus status, RepairCategory category
    ) {
        if (status != null) {
            sql.append(" AND r.status = :status");
            params.put("status", status.name());
        }
        if (category != null) {
            sql.append(" AND r.category = :category");
            params.put("category", category.name());
        }
    }
}
