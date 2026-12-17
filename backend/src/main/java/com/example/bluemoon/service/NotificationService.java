package com.example.bluemoon.service;

import com.example.bluemoon.dto.BroadcastNotificationRequest;
import com.example.bluemoon.dto.DebtReminderRequest;
import com.example.bluemoon.dto.FeeNoticeRequest;
import com.example.bluemoon.dto.HouseholdDeliveryIssue;
import com.example.bluemoon.dto.HouseholdDue;
import com.example.bluemoon.dto.NotificationBatchResponse;
import com.example.bluemoon.dto.NotificationBatchSummaryResponse;
import com.example.bluemoon.dto.NotificationDeliveryItemResponse;
import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.exception.AlreadyNotifiedException;
import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.exception.HouseholdInactiveException;
import com.example.bluemoon.exception.NoOverdueHouseholdsException;
import com.example.bluemoon.exception.NoTargetHouseholdsException;
import com.example.bluemoon.exception.PeriodNotGeneratedException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.BillingPeriod;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.model.HouseholdNotification;
import com.example.bluemoon.model.NotificationBatch;
import com.example.bluemoon.model.enums.NotificationBatchStatus;
import com.example.bluemoon.model.enums.NotificationDeliveryStatus;
import com.example.bluemoon.model.enums.NotificationPriority;
import com.example.bluemoon.model.enums.NotificationTargetType;
import com.example.bluemoon.model.enums.NotificationType;
import com.example.bluemoon.repository.BillingPeriodRepository;
import com.example.bluemoon.repository.HouseholdNotificationRepository;
import com.example.bluemoon.repository.HouseholdRepository;
import com.example.bluemoon.repository.NotificationBatchRepository;
import com.example.bluemoon.service.notification.NotificationChannel;
import com.example.bluemoon.service.notification.NotificationTexts;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static com.example.bluemoon.service.notification.NotificationTexts.REASON_DELIVERY_CHANNEL_ERROR;
import static com.example.bluemoon.service.notification.NotificationTexts.REASON_MISSING_CONTACT;

/** US-24, US-25, US-26: phát hành thông báo và tra cứu lịch sử các đợt gửi. */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final String ACTIVE = "ACTIVE";

    private final BillingPeriodRepository billingPeriodRepository;
    private final NotificationBatchRepository notificationBatchRepository;
    private final HouseholdNotificationRepository householdNotificationRepository;
    private final HouseholdRepository householdRepository;
    private final HouseholdDueService householdDueService;
    private final NotificationChannel notificationChannel;
    private final Clock clock;

    /** Một hộ nhận thông báo cùng nội dung dành riêng cho hộ đó. */
    private record Target(
            Long householdId,
            String householdCode,
            String apartmentNo,
            String content,
            BigDecimal amountDue,
            LocalDate dueDate
    ) {
    }

    // ------------------------------------------------------------------ US-24

    @Transactional
    public NotificationBatchResponse sendFeeNotices(
            Long billingPeriodId,
            FeeNoticeRequest request,
            AppUser currentUser
    ) {
        // Khóa kỳ thu để hai yêu cầu đồng thời không phát trùng thông báo (AC4).
        BillingPeriod period = lockGeneratedPeriod(billingPeriodId);

        notificationBatchRepository
                .findFirstByTypeAndBillingPeriod_IdOrderByIdAsc(
                        NotificationType.FEE_NOTICE,
                        billingPeriodId
                )
                .ifPresent(existing -> {
                    throw new AlreadyNotifiedException(
                            billingPeriodId,
                            existing.getId(),
                            existing.getCreatedAt()
                    );
                });

        String customMessage = request != null ? request.customMessage() : null;

        List<Target> targets = householdDueService
                .getActiveHouseholdDues(billingPeriodId)
                .stream()
                .filter(due -> due.totalAmountDue().signum() > 0)
                .map(due -> new Target(
                        due.householdId(),
                        due.householdCode(),
                        due.apartmentNo(),
                        NotificationTexts.withCustomMessage(
                                "Tổng số tiền cần đóng %s của căn hộ %s là %s. Hạn nộp: %s."
                                        .formatted(
                                                period.getName(),
                                                due.apartmentNo(),
                                                NotificationTexts.money(due.totalAmountDue()),
                                                NotificationTexts.date(due.dueDate())
                                        ),
                                customMessage
                        ),
                        due.totalAmountDue(),
                        due.dueDate()
                ))
                .toList();

        if (targets.isEmpty()) {
            throw new NoTargetHouseholdsException(
                    "Kỳ thu không có hộ đang hoạt động nào có khoản phải thu bắt buộc"
            );
        }

        return dispatch(
                NotificationType.FEE_NOTICE,
                NotificationPriority.IMPORTANT,
                "Thông báo thu phí " + period.getName(),
                NotificationTexts.withCustomMessage(
                        "Thông báo số tiền cần đóng %s gửi tới từng hộ có khoản phải thu bắt buộc."
                                .formatted(period.getName()),
                        customMessage
                ),
                NotificationTargetType.ALL_HOUSEHOLDS,
                period,
                targets,
                currentUser
        );
    }

    // ------------------------------------------------------------------ US-25

    @Transactional
    public NotificationBatchResponse sendDebtReminders(
            Long billingPeriodId,
            DebtReminderRequest request,
            AppUser currentUser
    ) {
        BillingPeriod period = lockGeneratedPeriod(billingPeriodId);

        boolean overdueOnly = request == null
                || request.overdueOnly() == null
                || request.overdueOnly();
        String customMessage = request != null ? request.customMessage() : null;

        // AC4: hộ đã nộp đủ không bao giờ nằm trong danh sách nhắc nợ.
        List<Target> targets = householdDueService
                .getActiveHouseholdDues(billingPeriodId)
                .stream()
                .filter(HouseholdDue::hasOutstanding)
                .filter(due -> !overdueOnly || due.isOverdue())
                .map(due -> new Target(
                        due.householdId(),
                        due.householdCode(),
                        due.apartmentNo(),
                        NotificationTexts.withCustomMessage(
                                debtReminderContent(period, due),
                                customMessage
                        ),
                        due.outstandingAmount(),
                        due.dueDate()
                ))
                .toList();

        if (targets.isEmpty()) {
            throw new NoOverdueHouseholdsException(billingPeriodId);
        }

        return dispatch(
                NotificationType.DEBT_REMINDER,
                NotificationPriority.IMPORTANT,
                "Nhắc nợ phí " + period.getName(),
                NotificationTexts.withCustomMessage(
                        (overdueOnly
                                ? "Nhắc nợ các hộ đã quá hạn nộp khoản bắt buộc của %s."
                                : "Nhắc nợ các hộ còn dư nợ khoản bắt buộc của %s.")
                                .formatted(period.getName()),
                        customMessage
                ),
                NotificationTargetType.HOUSEHOLD_GROUP,
                period,
                targets,
                currentUser
        );
    }

    /** US-25 AC2: gửi lại cho các hộ đang ở trạng thái FAILED của một đợt. */
    @Transactional
    public NotificationBatchResponse retry(Long batchId) {
        NotificationBatch batch = notificationBatchRepository
                .findByIdForUpdate(batchId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Không tìm thấy đợt gửi thông báo"));

        List<HouseholdNotification> failed = householdNotificationRepository
                .findByBatch_IdAndDeliveryStatusInOrderByIdAsc(
                        batchId,
                        List.of(NotificationDeliveryStatus.FAILED)
                );

        if (failed.isEmpty()) {
            throw new NoTargetHouseholdsException(
                    "Đợt gửi không còn hộ nào ở trạng thái gửi lỗi"
            );
        }

        int recovered = 0;
        for (HouseholdNotification notification : failed) {
            if (attemptDelivery(notification)) {
                recovered++;
            }
        }
        householdNotificationRepository.saveAll(failed);

        batch.setSentCount(batch.getSentCount() + recovered);
        batch.setFailedCount(batch.getFailedCount() - recovered);
        batch.setStatus(resolveStatus(batch));
        notificationBatchRepository.save(batch);

        return toDetailResponse(batch);
    }

    // ------------------------------------------------------------------ US-26

    @Transactional
    public NotificationBatchResponse broadcast(
            BroadcastNotificationRequest request,
            AppUser currentUser
    ) {
        Map<String, String> errors = new LinkedHashMap<>();

        if (!request.type().isBroadcastType()) {
            errors.put("type", "Loại thông báo này được phát từ màn hình kỳ thu");
        }

        List<Long> householdIds = distinct(request.householdIds());
        List<Integer> floors = distinct(request.floors());

        switch (request.targetType()) {
            case SINGLE_HOUSEHOLD -> {
                if (householdIds.size() != 1) {
                    errors.put("householdIds", "Vui lòng chọn đúng một hộ gia đình");
                }
            }
            case HOUSEHOLD_GROUP -> {
                if (householdIds.isEmpty()) {
                    errors.put("householdIds", "Vui lòng chọn ít nhất một hộ gia đình");
                }
            }
            case BY_FLOOR -> {
                if (floors.isEmpty()) {
                    errors.put("floors", "Vui lòng chọn ít nhất một tầng");
                } else if (floors.stream()
                        .anyMatch(f -> f < Short.MIN_VALUE || f > Short.MAX_VALUE)) {
                    errors.put("floors", "Số tầng không hợp lệ");
                }
            }
            case ALL_HOUSEHOLDS -> {
                // Không cần thêm điều kiện.
            }
        }

        if (!errors.isEmpty()) {
            throw new AppValidationException(errors);
        }

        List<Household> households = resolveBroadcastHouseholds(
                request.targetType(),
                householdIds,
                floors
        );

        if (households.isEmpty()) {
            throw new NoTargetHouseholdsException();
        }

        String content = request.content().trim();

        List<Target> targets = households.stream()
                .sorted(Comparator.comparing(
                        Household::getHouseholdCode,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ))
                .map(h -> new Target(
                        h.getId(),
                        h.getHouseholdCode(),
                        h.getApartmentNo(),
                        content,
                        null,
                        null
                ))
                .toList();

        return dispatch(
                request.type(),
                resolvePriority(request.type(), request.priority()),
                request.title().trim(),
                content,
                request.targetType(),
                null,
                targets,
                currentUser
        );
    }

    // ------------------------------------------------- Thông báo hệ thống

    /**
     * Gửi một thông báo do hệ thống tự phát sinh tới đúng một hộ (ví dụ: góp ý được phản hồi).
     * Ghi nhận như một đợt gửi SINGLE_HOUSEHOLD để vẫn tra cứu được trong lịch sử gửi.
     */
    @Transactional
    public NotificationBatchResponse notifyHousehold(
            Long householdId,
            NotificationType type,
            NotificationPriority priority,
            String title,
            String content,
            AppUser currentUser
    ) {
        Household household = householdRepository.findById(householdId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hộ gia đình"));
        Target target = new Target(
                household.getId(),
                household.getHouseholdCode(),
                household.getApartmentNo(),
                content,
                null,
                null
        );
        return dispatch(
                type,
                priority,
                title,
                content,
                NotificationTargetType.SINGLE_HOUSEHOLD,
                null,
                List.of(target),
                currentUser
        );
    }

    // ------------------------------------------------------- Lịch sử đợt gửi

    @Transactional(readOnly = true)
    public PageResponse<NotificationBatchSummaryResponse> listBatches(
            NotificationType type,
            Long billingPeriodId,
            NotificationBatchStatus status,
            int page,
            int size
    ) {
        Specification<NotificationBatch> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (billingPeriodId != null) {
                predicates.add(cb.equal(root.get("billingPeriod").get("id"), billingPeriodId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<NotificationBatch> result = notificationBatchRepository.findAll(
                spec,
                PageRequest.of(
                        page - 1,
                        size,
                        Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"))
                )
        );

        return new PageResponse<>(
                result.getContent().stream().map(this::toSummaryResponse).toList(),
                page,
                size,
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public NotificationBatchResponse getBatch(Long batchId) {
        NotificationBatch batch = notificationBatchRepository
                .findWithRelationsById(batchId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Không tìm thấy đợt gửi thông báo"));

        return toDetailResponse(batch);
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationDeliveryItemResponse> listDeliveries(
            Long batchId,
            NotificationDeliveryStatus deliveryStatus,
            String keyword,
            int page,
            int size
    ) {
        if (!notificationBatchRepository.existsById(batchId)) {
            throw new ResourceNotFoundException("Không tìm thấy đợt gửi thông báo");
        }

        String normalized = keyword == null ? "" : keyword.trim().toLowerCase();

        Specification<HouseholdNotification> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("batch").get("id"), batchId));
            if (deliveryStatus != null) {
                predicates.add(cb.equal(root.get("deliveryStatus"), deliveryStatus));
            }
            if (!normalized.isEmpty()) {
                String pattern = "%" + escapeLike(normalized) + "%";
                predicates.add(cb.or(
                        cb.like(
                                cb.lower(root.get("household").get("householdCode")),
                                pattern,
                                '\\'
                        ),
                        cb.like(
                                cb.lower(root.get("household").get("apartment").get("apartmentNo")),
                                pattern,
                                '\\'
                        )
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // Bản ghi được tạo theo thứ tự mã hộ nên sắp theo id là sắp theo mã hộ.
        Page<HouseholdNotification> result = householdNotificationRepository.findAll(
                spec,
                PageRequest.of(page - 1, size, Sort.by(Sort.Order.asc("id")))
        );

        return new PageResponse<>(
                result.getContent().stream().map(this::toDeliveryItem).toList(),
                page,
                size,
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    // --------------------------------------------------------------- Nội bộ

    private BillingPeriod lockGeneratedPeriod(Long billingPeriodId) {
        BillingPeriod period = billingPeriodRepository
                .findByIdForUpdate(billingPeriodId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kỳ thu"));

        if (period.getGeneratedAt() == null) {
            throw new PeriodNotGeneratedException(
                    "Kỳ thu chưa lập danh sách khoản phải thu nên chưa thể phát thông báo",
                    billingPeriodId
            );
        }
        return period;
    }

    private String debtReminderContent(BillingPeriod period, HouseholdDue due) {
        StringBuilder content = new StringBuilder(
                "Căn hộ %s còn nợ %s các khoản phí bắt buộc của %s."
                        .formatted(
                                due.apartmentNo(),
                                NotificationTexts.money(due.outstandingAmount()),
                                period.getName()
                        )
        );
        if (due.isOverdue()) {
            content.append(" Trong đó %s đã quá hạn nộp (hạn nộp: %s)."
                    .formatted(
                            NotificationTexts.money(due.overdueAmount()),
                            NotificationTexts.date(due.dueDate())
                    ));
        } else {
            content.append(" Hạn nộp: %s.".formatted(NotificationTexts.date(due.dueDate())));
        }
        content.append(" Quý hộ vui lòng hoàn tất thanh toán.");
        return content.toString();
    }

    private List<Household> resolveBroadcastHouseholds(
            NotificationTargetType targetType,
            List<Long> householdIds,
            List<Integer> floors
    ) {
        return switch (targetType) {
            case ALL_HOUSEHOLDS -> householdRepository
                    .findByStatusAndDeletedAtIsNullOrderByHouseholdCodeAsc(ACTIVE);

            case BY_FLOOR -> householdRepository
                    .findByApartment_FloorInAndStatusAndDeletedAtIsNullOrderByHouseholdCodeAsc(
                            floors.stream().map(Integer::shortValue).toList(),
                            ACTIVE
                    );

            case SINGLE_HOUSEHOLD, HOUSEHOLD_GROUP -> {
                List<Household> found =
                        householdRepository.findByIdInAndDeletedAtIsNull(householdIds);

                Set<Long> foundIds = new HashSet<>();
                found.forEach(h -> foundIds.add(h.getId()));
                List<Long> missing = householdIds.stream()
                        .filter(id -> !foundIds.contains(id))
                        .toList();
                if (!missing.isEmpty()) {
                    throw new AppValidationException(Map.of(
                            "householdIds",
                            "Không tìm thấy hộ gia đình có ID: " + missing
                    ));
                }

                if (targetType == NotificationTargetType.SINGLE_HOUSEHOLD
                        && !ACTIVE.equals(found.get(0).getStatus())) {
                    throw new HouseholdInactiveException(found.get(0).getId());
                }

                // Nhóm hộ: bỏ qua các hộ đã ngừng hoạt động.
                yield found.stream()
                        .filter(h -> ACTIVE.equals(h.getStatus()))
                        .toList();
            }
        };
    }

    /** US-27 AC4: bảo trì, điện/nước, an ninh luôn là thông báo quan trọng. */
    private NotificationPriority resolvePriority(
            NotificationType type,
            NotificationPriority requested
    ) {
        if (type != NotificationType.GENERAL) {
            return NotificationPriority.IMPORTANT;
        }
        return requested != null ? requested : NotificationPriority.NORMAL;
    }

    private NotificationBatchResponse dispatch(
            NotificationType type,
            NotificationPriority priority,
            String title,
            String content,
            NotificationTargetType targetType,
            BillingPeriod period,
            List<Target> targets,
            AppUser currentUser
    ) {
        Set<Long> contactable = new HashSet<>(
                householdRepository.findHouseholdIdsWithActiveResidentAccount()
        );
        contactable.addAll(householdRepository.findHouseholdIdsWithHeadPhone());

        NotificationBatch batch = notificationBatchRepository.save(
                NotificationBatch.builder()
                        .type(type)
                        .priority(priority)
                        .title(title)
                        .content(content)
                        .targetType(targetType)
                        .billingPeriod(period)
                        .totalTargets(targets.size())
                        .createdBy(currentUser)
                        .createdAt(Instant.now(clock))
                        .build()
        );

        List<HouseholdNotification> notifications = new ArrayList<>(targets.size());
        List<HouseholdDeliveryIssue> failed = new ArrayList<>();
        List<HouseholdDeliveryIssue> skipped = new ArrayList<>();
        int sent = 0;

        for (Target target : targets) {
            HouseholdNotification notification = HouseholdNotification.builder()
                    .batch(batch)
                    .household(householdRepository.getReferenceById(target.householdId()))
                    .type(type)
                    .priority(priority)
                    .title(title)
                    .content(target.content())
                    .amountDue(target.amountDue())
                    .dueDate(target.dueDate())
                    .createdAt(batch.getCreatedAt())
                    .build();

            if (!contactable.contains(target.householdId())) {
                // AC2: hộ thiếu thông tin liên hệ được ghi nhận để BQT bổ sung.
                notification.setDeliveryStatus(NotificationDeliveryStatus.SKIPPED);
                notification.setFailureReason(REASON_MISSING_CONTACT);
                skipped.add(issue(target, REASON_MISSING_CONTACT));
            } else if (attemptDelivery(notification)) {
                sent++;
            } else {
                failed.add(issue(target, REASON_DELIVERY_CHANNEL_ERROR));
            }
            notifications.add(notification);
        }

        householdNotificationRepository.saveAll(notifications);

        batch.setSentCount(sent);
        batch.setFailedCount(failed.size());
        batch.setSkippedCount(skipped.size());
        batch.setStatus(resolveStatus(batch));
        notificationBatchRepository.save(batch);

        return toResponse(batch, 0, failed, skipped);
    }

    /** Gửi qua kênh thông báo; lỗi của một hộ không làm hỏng cả đợt. */
    private boolean attemptDelivery(HouseholdNotification notification) {
        try {
            notificationChannel.deliver(notification);
            notification.setDeliveryStatus(NotificationDeliveryStatus.SENT);
            notification.setFailureReason(null);
            notification.setSentAt(Instant.now(clock));
            return true;
        } catch (RuntimeException e) {
            log.warn("Gửi thông báo thất bại: {}", e.getMessage());
            notification.setDeliveryStatus(NotificationDeliveryStatus.FAILED);
            notification.setFailureReason(REASON_DELIVERY_CHANNEL_ERROR);
            return false;
        }
    }

    private NotificationBatchStatus resolveStatus(NotificationBatch batch) {
        if (batch.getFailedCount() == 0 && batch.getSkippedCount() == 0) {
            return NotificationBatchStatus.COMPLETED;
        }
        return batch.getSentCount() == 0
                ? NotificationBatchStatus.FAILED
                : NotificationBatchStatus.PARTIAL_FAILURE;
    }

    private HouseholdDeliveryIssue issue(Target target, String reason) {
        return new HouseholdDeliveryIssue(
                target.householdId(),
                target.householdCode(),
                target.apartmentNo(),
                reason,
                NotificationTexts.reasonDetail(reason)
        );
    }

    private NotificationBatchResponse toDetailResponse(NotificationBatch batch) {
        List<HouseholdDeliveryIssue> failed = new ArrayList<>();
        List<HouseholdDeliveryIssue> skipped = new ArrayList<>();

        householdNotificationRepository
                .findByBatch_IdAndDeliveryStatusInOrderByIdAsc(
                        batch.getId(),
                        List.of(
                                NotificationDeliveryStatus.FAILED,
                                NotificationDeliveryStatus.SKIPPED
                        )
                )
                .forEach(n -> {
                    HouseholdDeliveryIssue item = new HouseholdDeliveryIssue(
                            n.getHousehold().getId(),
                            n.getHousehold().getHouseholdCode(),
                            n.getHousehold().getApartmentNo(),
                            n.getFailureReason(),
                            NotificationTexts.reasonDetail(n.getFailureReason())
                    );
                    if (n.getDeliveryStatus() == NotificationDeliveryStatus.FAILED) {
                        failed.add(item);
                    } else {
                        skipped.add(item);
                    }
                });

        return toResponse(
                batch,
                householdNotificationRepository.countByBatch_IdAndReadTrue(batch.getId()),
                failed,
                skipped
        );
    }

    private NotificationBatchResponse toResponse(
            NotificationBatch batch,
            long readCount,
            List<HouseholdDeliveryIssue> failed,
            List<HouseholdDeliveryIssue> skipped
    ) {
        BillingPeriod period = batch.getBillingPeriod();
        return new NotificationBatchResponse(
                batch.getId(),
                batch.getType(),
                batch.getPriority(),
                batch.getTitle(),
                batch.getContent(),
                batch.getTargetType(),
                period != null ? period.getId() : null,
                period != null ? period.getCode() : null,
                batch.getStatus(),
                batch.getTotalTargets(),
                batch.getSentCount(),
                batch.getFailedCount(),
                batch.getSkippedCount(),
                readCount,
                failed,
                skipped,
                batch.getCreatedBy() != null ? batch.getCreatedBy().getFullName() : null,
                batch.getCreatedAt()
        );
    }

    private NotificationBatchSummaryResponse toSummaryResponse(NotificationBatch batch) {
        BillingPeriod period = batch.getBillingPeriod();
        return new NotificationBatchSummaryResponse(
                batch.getId(),
                batch.getType(),
                batch.getPriority(),
                batch.getTitle(),
                batch.getTargetType(),
                period != null ? period.getId() : null,
                period != null ? period.getCode() : null,
                batch.getStatus(),
                batch.getTotalTargets(),
                batch.getSentCount(),
                batch.getFailedCount(),
                batch.getSkippedCount(),
                batch.getCreatedBy() != null ? batch.getCreatedBy().getFullName() : null,
                batch.getCreatedAt()
        );
    }

    private NotificationDeliveryItemResponse toDeliveryItem(HouseholdNotification n) {
        return new NotificationDeliveryItemResponse(
                n.getId(),
                n.getHousehold().getId(),
                n.getHousehold().getHouseholdCode(),
                n.getHousehold().getApartmentNo(),
                n.getDeliveryStatus(),
                n.getFailureReason(),
                NotificationTexts.reasonDetail(n.getFailureReason()),
                n.isRead(),
                n.getReadAt(),
                n.getSentAt()
        );
    }

    private static <T> List<T> distinct(List<T> values) {
        if (values == null) {
            return List.of();
        }
        return new ArrayList<>(new LinkedHashSet<>(
                values.stream().filter(Objects::nonNull).toList()
        ));
    }

    private static String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
