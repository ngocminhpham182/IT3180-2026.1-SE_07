package com.example.bluemoon.service;

import com.example.bluemoon.config.TimeConfig;
import com.example.bluemoon.dto.CreateFeedbackRequest;
import com.example.bluemoon.dto.FeedbackRespondRequest;
import com.example.bluemoon.dto.FeedbackStatusRequest;
import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.exception.FeedbackLimitExceededException;
import com.example.bluemoon.exception.ForbiddenException;
import com.example.bluemoon.exception.InvalidStatusTransitionException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.model.enums.FeedbackStatus;
import com.example.bluemoon.model.enums.FeedbackType;
import com.example.bluemoon.model.enums.NotificationPriority;
import com.example.bluemoon.model.enums.NotificationType;
import com.example.bluemoon.model.enums.ServiceCategory;
import com.example.bluemoon.support.Db;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * US-33: góp ý, phản ánh và đánh giá dịch vụ vận hành.
 * <p>
 * Nội dung, người gửi và thời gian gửi của góp ý chỉ được ghi một lần lúc tạo (AC1, AC5):
 * lớp này không có thao tác nào sửa các cột đó; việc xử lý chỉ thay đổi trạng thái và thêm
 * bản ghi phản hồi mới.
 */
@Service
@RequiredArgsConstructor
public class FeedbackService {

    private static final Map<FeedbackStatus, Set<FeedbackStatus>> TRANSITIONS = new EnumMap<>(Map.of(
            FeedbackStatus.NEW,
            EnumSet.of(FeedbackStatus.IN_PROGRESS, FeedbackStatus.RESOLVED, FeedbackStatus.REJECTED),
            FeedbackStatus.IN_PROGRESS, EnumSet.of(FeedbackStatus.RESOLVED, FeedbackStatus.REJECTED),
            FeedbackStatus.RESOLVED, EnumSet.of(FeedbackStatus.IN_PROGRESS),
            FeedbackStatus.REJECTED, EnumSet.of(FeedbackStatus.IN_PROGRESS)
    ));

    private static final String SELECT_FEEDBACK = """
            SELECT f.id AS "id", f.code AS "code", f.feedback_type AS "feedbackType", f.category AS "category",
                   f.rating AS "rating", f.title AS "title", f.content AS "content",
                   f.attachment_urls AS "attachmentUrls", f.status AS "status",
                   f.created_by AS "senderUserId", u.full_name AS "senderFullName", f.sender_role AS "senderRole",
                   h.id AS "householdId", h.household_code AS "householdCode", a.apartment_no AS "apartmentNo",
                   f.resolved_at AS "resolvedAt", f.created_at AS "createdAt"
            FROM feedback f
            JOIN app_user u ON u.id = f.created_by
            LEFT JOIN household h ON h.id = f.household_id
            LEFT JOIN apartment a ON a.id = h.apartment_id
            """;

    private static final String PUBLIC_RESPONSE_COUNT = """
            (SELECT COUNT(*) FROM feedback_response fr WHERE fr.feedback_id = f.id AND fr.is_internal = FALSE)""";

    private final Db db;
    private final Clock clock;
    private final CurrentHouseholdResolver currentHouseholdResolver;
    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    private static final Map<FeedbackStatus, String> STATUS_LABELS = Map.of(
            FeedbackStatus.NEW, "Mới",
            FeedbackStatus.IN_PROGRESS, "Đang xử lý",
            FeedbackStatus.RESOLVED, "Đã giải quyết",
            FeedbackStatus.REJECTED, "Đã từ chối"
    );

    @Value("${bluemoon.feedback.limit-per-day:10}")
    private int limitPerDay = 10;

    /** Vòng đời trạng thái xử lý góp ý. */
    public static boolean canTransition(FeedbackStatus from, FeedbackStatus to) {
        return TRANSITIONS.getOrDefault(from, Set.of()).contains(to);
    }

    // =====================================================================
    // Người gửi
    // =====================================================================

    @Transactional
    public Map<String, Object> create(CreateFeedbackRequest request, AppUser currentUser) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (request.feedbackType() == FeedbackType.SERVICE_RATING && request.rating() == null) {
            errors.put("rating", "Vui lòng chọn điểm đánh giá từ 1 đến 5");
        }
        List<String> attachments = request.attachmentUrls() == null ? List.of() : request.attachmentUrls();
        for (String url : attachments) {
            if (url == null || !url.matches("(?i)^https?://\\S+$") || url.length() > 500) {
                errors.put("attachmentUrls", "Tệp đính kèm phải là đường dẫn http(s) hợp lệ");
                break;
            }
        }
        if (!errors.isEmpty()) {
            throw new AppValidationException(errors);
        }

        // Người gửi lấy từ tài khoản đăng nhập, client không truyền được (AC1).
        String senderRole = senderRole(currentUser);
        Long householdId = null;
        Long residentId = null;
        if ("RESIDENT".equals(senderRole)) {
            Household household = currentHouseholdResolver.resolve(currentUser);
            householdId = household.getId();
            residentId = currentUser.getResidentId();
        }

        Instant now = Instant.now(clock);
        Instant startOfDay = LocalDate.now(clock).atStartOfDay(TimeConfig.BUSINESS_ZONE).toInstant();
        long sentToday = db.count(
                "SELECT COUNT(*) FROM feedback WHERE created_by = :userId AND created_at >= :startOfDay",
                Map.of("userId", currentUser.getId(), "startOfDay", startOfDay)
        );
        if (sentToday >= limitPerDay) {
            throw new FeedbackLimitExceededException(
                    "Bạn đã gửi quá số góp ý cho phép trong ngày",
                    Map.of("limitPerDay", limitPerDay)
            );
        }

        String content = request.content().trim();
        String title = request.title() == null || request.title().isBlank()
                ? content.substring(0, Math.min(content.length(), 80))
                : request.title().trim();

        Map<String, Object> params = new LinkedHashMap<>();
        params.put("code", "TMP-" + currentUser.getId() + "-" + System.nanoTime());
        params.put("createdBy", currentUser.getId());
        params.put("senderRole", senderRole);
        params.put("householdId", householdId);
        params.put("residentId", residentId);
        params.put("feedbackType", request.feedbackType().name());
        params.put("category", request.category().name());
        params.put("rating", request.rating());
        params.put("title", title);
        params.put("content", content);
        params.put("attachments", objectMapper.writeValueAsString(attachments));
        params.put("now", now);

        long id = db.insert("""
                INSERT INTO feedback (code, created_by, sender_role, household_id, resident_id, feedback_type,
                                      category, rating, title, content, attachment_urls, status,
                                      created_at, updated_at)
                VALUES (:code, :createdBy, :senderRole, :householdId, :residentId, :feedbackType,
                        :category, :rating, :title, :content, %s, 'NEW', :now, :now)
                """.formatted(db.json("attachments")), params);

        // Mã góp ý GY-yyyyMM-xxxx sinh từ id nên không trùng kể cả khi nhiều người gửi đồng thời.
        String code = "GY-%s-%04d".formatted(
                YearMonth.now(clock).toString().replace("-", ""), id);
        db.update("UPDATE feedback SET code = :code WHERE id = :id", Map.of("code", code, "id", id));

        return detail(id, false);
    }

    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> listMine(
            AppUser currentUser,
            FeedbackStatus status,
            FeedbackType feedbackType,
            ServiceCategory category,
            Integer page,
            Integer size
    ) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("userId", currentUser.getId());
        StringBuilder sql = new StringBuilder("""
                SELECT f.id AS "id", f.code AS "code", f.feedback_type AS "feedbackType", f.category AS "category",
                       f.rating AS "rating", f.title AS "title", f.status AS "status",
                       %s AS "responseCount",
                       CASE WHEN EXISTS (
                           SELECT 1 FROM feedback_response fr
                            WHERE fr.feedback_id = f.id AND fr.is_internal = FALSE
                              AND (f.sender_last_read_at IS NULL OR fr.created_at > f.sender_last_read_at)
                       ) THEN TRUE ELSE FALSE END AS "hasUnreadResponse",
                       f.created_at AS "createdAt"
                FROM feedback f
                WHERE f.created_by = :userId
                """.formatted(PUBLIC_RESPONSE_COUNT));
        appendEnumFilters(sql, params, status, feedbackType, category);
        return db.page(sql.toString(), "f.created_at DESC, f.id DESC", params, page, size);
    }

    /** Mở lại góp ý đã gửi (AC5) và đánh dấu đã đọc các phản hồi. */
    @Transactional
    public Map<String, Object> getMine(Long id, AppUser currentUser) {
        Map<String, Object> owner = db.one(
                "SELECT created_by AS \"createdBy\" FROM feedback WHERE id = :id", Map.of("id", id)
        ).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy góp ý"));
        if (Db.longValue(owner.get("createdBy")) != currentUser.getId()) {
            throw new ForbiddenException("Bạn không có quyền xem góp ý này");
        }
        Map<String, Object> detail = detail(id, false);
        db.update("UPDATE feedback SET sender_last_read_at = :now WHERE id = :id",
                Map.of("now", Instant.now(clock), "id", id));
        return detail;
    }

    // =====================================================================
    // Ban quản trị
    // =====================================================================

    /** Danh sách đầy đủ góp ý của mọi người dùng (AC2); mặc định không lọc. */
    @Transactional(readOnly = true)
    public PageResponse<Map<String, Object>> listAll(
            FeedbackStatus status,
            FeedbackType feedbackType,
            ServiceCategory category,
            String senderRole,
            Integer rating,
            Integer maxRating,
            LocalDate fromDate,
            LocalDate toDate,
            String keyword,
            Integer page,
            Integer size
    ) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new AppValidationException(
                    Map.of("fromDate", "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc"));
        }
        Map<String, Object> params = new LinkedHashMap<>();
        StringBuilder sql = new StringBuilder(SELECT_FEEDBACK.replace(
                "f.resolved_at AS \"resolvedAt\"",
                PUBLIC_RESPONSE_COUNT + " AS \"responseCount\", f.resolved_at AS \"resolvedAt\""
        )).append(" WHERE 1 = 1");
        appendEnumFilters(sql, params, status, feedbackType, category);
        if (Db.hasText(senderRole)) {
            sql.append(" AND f.sender_role = :senderRole");
            params.put("senderRole", senderRole.trim().toUpperCase());
        }
        if (rating != null) {
            sql.append(" AND f.rating = :rating");
            params.put("rating", rating);
        }
        if (maxRating != null) {
            sql.append(" AND f.rating <= :maxRating");
            params.put("maxRating", maxRating);
        }
        if (fromDate != null) {
            sql.append(" AND f.created_at >= :fromInstant");
            params.put("fromInstant", fromDate.atStartOfDay(TimeConfig.BUSINESS_ZONE).toInstant());
        }
        if (toDate != null) {
            sql.append(" AND f.created_at < :toInstant");
            params.put("toInstant", toDate.plusDays(1).atStartOfDay(TimeConfig.BUSINESS_ZONE).toInstant());
        }
        if (Db.hasText(keyword)) {
            sql.append("""
                     AND (LOWER(f.code) LIKE :kw OR LOWER(COALESCE(f.title, '')) LIKE :kw
                          OR LOWER(f.content) LIKE :kw OR LOWER(u.full_name) LIKE :kw
                          OR LOWER(COALESCE(h.household_code, '')) LIKE :kw
                          OR LOWER(COALESCE(a.apartment_no, '')) LIKE :kw)
                    """);
            params.put("kw", Db.like(keyword));
        }

        PageResponse<Map<String, Object>> rows =
                db.page(sql.toString(), "f.created_at DESC, f.id DESC", params, page, size);
        List<Map<String, Object>> content = rows.content().stream().map(row -> {
            Map<String, Object> item = new LinkedHashMap<>();
            for (String key : List.of("id", "code", "feedbackType", "category", "rating", "title")) {
                item.put(key, row.get(key));
            }
            String text = (String) row.get("content");
            item.put("contentPreview", text.length() > 120 ? text.substring(0, 120) + "..." : text);
            item.put("sender", sender(row));
            item.put("status", row.get("status"));
            item.put("responseCount", row.get("responseCount"));
            item.put("createdAt", row.get("createdAt"));
            return item;
        }).toList();
        return new PageResponse<>(content, rows.page(), rows.size(), rows.totalElements(), rows.totalPages());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getForAdmin(Long id) {
        return detail(id, true);
    }

    /** Thêm phản hồi (hoặc ghi chú nội bộ) thành bản ghi mới, không sửa góp ý gốc. */
    @Transactional
    public Map<String, Object> respond(Long id, FeedbackRespondRequest request, AppUser currentUser) {
        FeedbackStatus current = lockStatus(id);
        if (request.newStatus() != null) {
            changeStatus(id, current, request.newStatus());
        }
        boolean internal = Boolean.TRUE.equals(request.isInternal());
        String content = request.content().trim();
        insertResponse(id, currentUser, content, internal);
        if (!internal) {
            // Phản hồi công khai: báo cho người gửi góp ý.
            notifySender(id, request.newStatus(), content, currentUser);
        } else if (request.newStatus() != null) {
            // Ghi chú nội bộ không lộ ra ngoài, nhưng việc đổi trạng thái thì người gửi vẫn được biết.
            notifySender(id, request.newStatus(), null, currentUser);
        }
        return detail(id, true);
    }

    @Transactional
    public Map<String, Object> updateStatus(Long id, FeedbackStatusRequest request, AppUser currentUser) {
        FeedbackStatus current = lockStatus(id);
        String reason = request.reason() == null || request.reason().isBlank() ? null : request.reason().trim();
        if (request.status() == FeedbackStatus.REJECTED && reason == null) {
            throw new AppValidationException(Map.of("reason", "Vui lòng nhập lý do từ chối"));
        }
        changeStatus(id, current, request.status());
        if (reason != null) {
            // Lý do được lưu thành một phản hồi hiển thị cho người gửi.
            insertResponse(id, currentUser, reason, false);
        }
        notifySender(id, request.status(), reason, currentUser);
        return detail(id, true);
    }

    /** Thống kê mức độ hài lòng và tình hình xử lý trong khoảng ngày (mặc định 30 ngày gần nhất). */
    @Transactional(readOnly = true)
    public Map<String, Object> statistics(LocalDate fromDate, LocalDate toDate) {
        LocalDate to = toDate != null ? toDate : LocalDate.now(clock);
        LocalDate from = fromDate != null ? fromDate : to.minusDays(29);
        if (from.isAfter(to)) {
            throw new AppValidationException(
                    Map.of("fromDate", "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc"));
        }
        if (ChronoUnit.DAYS.between(from, to) + 1 > 366) {
            throw new AppValidationException(Map.of("toDate", "Khoảng thời gian tối đa 366 ngày"));
        }

        List<Map<String, Object>> rows = db.list("""
                SELECT f.status AS "status", f.feedback_type AS "feedbackType", f.category AS "category",
                       f.rating AS "rating", f.created_at AS "createdAt", f.resolved_at AS "resolvedAt"
                FROM feedback f
                WHERE f.created_at >= :fromInstant AND f.created_at < :toInstant
                """, Map.of(
                "fromInstant", from.atStartOfDay(TimeConfig.BUSINESS_ZONE).toInstant(),
                "toInstant", to.plusDays(1).atStartOfDay(TimeConfig.BUSINESS_ZONE).toInstant()
        ));

        Map<String, Long> ratingDistribution = new LinkedHashMap<>();
        for (int i = 1; i <= 5; i++) {
            ratingDistribution.put(String.valueOf(i), 0L);
        }
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (FeedbackStatus s : FeedbackStatus.values()) {
            byStatus.put(s.name(), 0L);
        }
        Map<String, Long> byType = new LinkedHashMap<>();
        for (FeedbackType t : FeedbackType.values()) {
            byType.put(t.name(), 0L);
        }
        Map<String, long[]> categories = new LinkedHashMap<>(); // {count, ratedCount, ratingSum}

        long ratedCount = 0;
        long ratingSum = 0;
        long resolvedCount = 0;
        long resolutionSeconds = 0;
        for (Map<String, Object> row : rows) {
            byStatus.merge((String) row.get("status"), 1L, Long::sum);
            byType.merge((String) row.get("feedbackType"), 1L, Long::sum);
            long[] category = categories.computeIfAbsent((String) row.get("category"), key -> new long[3]);
            category[0]++;
            if (row.get("rating") != null) {
                int rating = ((Number) row.get("rating")).intValue();
                ratedCount++;
                ratingSum += rating;
                ratingDistribution.merge(String.valueOf(rating), 1L, Long::sum);
                category[1]++;
                category[2] += rating;
            }
            if ("RESOLVED".equals(row.get("status")) && row.get("resolvedAt") != null) {
                resolvedCount++;
                resolutionSeconds += Duration.between(
                        (Instant) row.get("createdAt"), (Instant) row.get("resolvedAt")).getSeconds();
            }
        }

        List<Map<String, Object>> byCategory = new ArrayList<>();
        categories.entrySet().stream()
                .sorted(Comparator.comparingLong((Map.Entry<String, long[]> e) -> e.getValue()[0]).reversed())
                .forEach(entry -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("category", entry.getKey());
                    item.put("count", entry.getValue()[0]);
                    item.put("ratedCount", entry.getValue()[1]);
                    item.put("averageRating", average(entry.getValue()[2], entry.getValue()[1]));
                    byCategory.add(item);
                });

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("fromDate", from);
        data.put("toDate", to);
        data.put("totalFeedbacks", rows.size());
        data.put("ratedCount", ratedCount);
        data.put("averageRating", average(ratingSum, ratedCount));
        data.put("ratingDistribution", ratingDistribution);
        data.put("byStatus", byStatus);
        data.put("byType", byType);
        data.put("byCategory", byCategory);
        data.put("averageResolutionHours", resolvedCount == 0
                ? BigDecimal.ZERO.setScale(1)
                : BigDecimal.valueOf(resolutionSeconds)
                        .divide(BigDecimal.valueOf(3600L * resolvedCount), 1, RoundingMode.HALF_UP));
        return data;
    }

    // =====================================================================
    // Nội bộ
    // =====================================================================

    private FeedbackStatus lockStatus(Long id) {
        Map<String, Object> row = db.one(
                "SELECT status AS \"status\" FROM feedback WHERE id = :id FOR UPDATE", Map.of("id", id)
        ).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy góp ý"));
        return FeedbackStatus.valueOf((String) row.get("status"));
    }

    /** Chỉ cập nhật trạng thái và mốc thời gian xử lý, không chạm vào nội dung góp ý (AC5). */
    private void changeStatus(Long id, FeedbackStatus from, FeedbackStatus to) {
        if (!canTransition(from, to)) {
            throw new InvalidStatusTransitionException(
                    "Không thể chuyển sang trạng thái này",
                    Map.of("from", from.name(), "to", to.name())
            );
        }
        Instant now = Instant.now(clock);
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("id", id);
        params.put("status", to.name());
        params.put("now", now);
        params.put("resolvedAt", to == FeedbackStatus.IN_PROGRESS ? null : now);
        db.update(
                "UPDATE feedback SET status = :status, resolved_at = :resolvedAt, updated_at = :now WHERE id = :id",
                params
        );
    }

    /**
     * Gửi thông báo trong ứng dụng tới hộ của người gửi khi góp ý/đánh giá được phản hồi
     * hoặc đổi trạng thái. Góp ý không gắn với hộ nào thì không có hộp thư nhận nên bỏ qua.
     */
    private void notifySender(Long feedbackId, FeedbackStatus newStatus, String responseContent,
                              AppUser responder) {
        Map<String, Object> row = db.one("""
                SELECT f.household_id AS "householdId", f.code AS "code", f.title AS "title",
                       f.feedback_type AS "feedbackType"
                FROM feedback f WHERE f.id = :id
                """, Map.of("id", feedbackId)).orElse(null);
        if (row == null || row.get("householdId") == null) {
            return;
        }
        boolean rating = FeedbackType.SERVICE_RATING.name().equals(row.get("feedbackType"));
        String noun = rating ? "đánh giá" : "góp ý";
        String code = (String) row.get("code");
        String title = responseContent != null
                ? "Ban quản trị đã phản hồi %s %s".formatted(noun, code)
                : "Cập nhật xử lý %s %s".formatted(noun, code);
        StringBuilder content = new StringBuilder(rating ? "Đánh giá" : "Góp ý")
                .append(" \"").append(row.get("title")).append("\" (").append(code).append(")");
        if (newStatus != null) {
            content.append(" đã chuyển sang trạng thái: ").append(STATUS_LABELS.get(newStatus)).append('.');
        } else {
            content.append(" vừa nhận được phản hồi mới.");
        }
        if (responseContent != null) {
            content.append("\n\nNội dung phản hồi: ").append(responseContent);
        }
        notificationService.notifyHousehold(
                Db.longValue(row.get("householdId")),
                NotificationType.GENERAL,
                // Gửi riêng cho người góp ý: xếp "Quan trọng" để hiện ngay ở tab mặc định của cư dân.
                NotificationPriority.IMPORTANT,
                title.length() > 200 ? title.substring(0, 200) : title,
                content.toString(),
                responder
        );
    }

    private void insertResponse(Long feedbackId, AppUser responder, String content, boolean internal) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("feedbackId", feedbackId);
        params.put("responderId", responder.getId());
        params.put("content", content);
        params.put("internal", internal);
        params.put("now", Instant.now(clock));
        db.update("""
                INSERT INTO feedback_response (feedback_id, responder_id, content, is_internal, created_at)
                VALUES (:feedbackId, :responderId, :content, :internal, :now)
                """, params);
    }

    /**
     * @param admin {@code true}: Ban quản trị thấy cả ghi chú nội bộ và tên người phản hồi;
     *              {@code false}: người gửi chỉ thấy phản hồi công khai dưới danh nghĩa "Ban quản trị"
     */
    private Map<String, Object> detail(Long id, boolean admin) {
        Map<String, Object> row = db.one(SELECT_FEEDBACK + " WHERE f.id = :id", Map.of("id", id))
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy góp ý"));

        List<Map<String, Object>> responses = db.list("""
                SELECT fr.id AS "id", fr.content AS "content", ru.full_name AS "responderName",
                       fr.is_internal AS "isInternal", fr.created_at AS "createdAt"
                FROM feedback_response fr
                JOIN app_user ru ON ru.id = fr.responder_id
                WHERE fr.feedback_id = :id
                """ + (admin ? "" : " AND fr.is_internal = FALSE ") + " ORDER BY fr.created_at, fr.id",
                Map.of("id", id));
        if (!admin) {
            responses.forEach(response -> {
                response.put("responderName", "Ban quản trị");
                response.remove("isInternal");
            });
        }

        Map<String, Object> data = new LinkedHashMap<>();
        for (String key : List.of("id", "code", "feedbackType", "category", "rating", "title", "content")) {
            data.put(key, row.get(key));
        }
        data.put("attachmentUrls", parseAttachments(row.get("attachmentUrls")));
        data.put("sender", sender(row));
        data.put("status", row.get("status"));
        data.put("responses", responses);
        data.put("resolvedAt", row.get("resolvedAt"));
        data.put("createdAt", row.get("createdAt"));
        return data;
    }

    private static Map<String, Object> sender(Map<String, Object> row) {
        Map<String, Object> sender = new LinkedHashMap<>();
        sender.put("userId", row.get("senderUserId"));
        sender.put("fullName", row.get("senderFullName"));
        sender.put("role", row.get("senderRole"));
        if (row.get("householdId") == null) {
            sender.put("household", null);
        } else {
            Map<String, Object> household = new LinkedHashMap<>();
            household.put("id", row.get("householdId"));
            household.put("householdCode", row.get("householdCode"));
            household.put("apartmentNo", row.get("apartmentNo"));
            sender.put("household", household);
        }
        return sender;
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

    /** Vai trò ghi nhận cho người gửi; tài khoản nhiều vai trò ưu tiên vai trò quản lý. */
    private static String senderRole(AppUser user) {
        Set<String> codes = new java.util.HashSet<>();
        user.getRoles().forEach(role -> codes.add(role.getCode()));
        if (codes.contains("BQT")) {
            return "BQT";
        }
        if (codes.contains("ACCOUNTANT")) {
            return "ACCOUNTANT";
        }
        if (codes.contains("RESIDENT")) {
            return "RESIDENT";
        }
        throw new ForbiddenException("Tài khoản của bạn không được gửi góp ý");
    }

    private static void appendEnumFilters(
            StringBuilder sql,
            Map<String, Object> params,
            FeedbackStatus status,
            FeedbackType feedbackType,
            ServiceCategory category
    ) {
        if (status != null) {
            sql.append(" AND f.status = :status");
            params.put("status", status.name());
        }
        if (feedbackType != null) {
            sql.append(" AND f.feedback_type = :feedbackType");
            params.put("feedbackType", feedbackType.name());
        }
        if (category != null) {
            sql.append(" AND f.category = :category");
            params.put("category", category.name());
        }
    }

    private static BigDecimal average(long sum, long count) {
        return count == 0
                ? BigDecimal.ZERO.setScale(1)
                : BigDecimal.valueOf(sum).divide(BigDecimal.valueOf(count), 1, RoundingMode.HALF_UP);
    }
}
