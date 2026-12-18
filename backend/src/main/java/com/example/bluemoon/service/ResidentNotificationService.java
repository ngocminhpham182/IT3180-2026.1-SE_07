package com.example.bluemoon.service;

import com.example.bluemoon.dto.MarkAllReadResponse;
import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.dto.ResidentNotificationResponse;
import com.example.bluemoon.exception.ForbiddenException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.model.HouseholdNotification;
import com.example.bluemoon.model.enums.NotificationDeliveryStatus;
import com.example.bluemoon.model.enums.NotificationPriority;
import com.example.bluemoon.model.enums.NotificationType;
import com.example.bluemoon.repository.HouseholdNotificationRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** US-27: cư dân xem và đánh dấu đã đọc thông báo của hộ mình. */
@Service
@RequiredArgsConstructor
public class ResidentNotificationService {

    private final HouseholdNotificationRepository householdNotificationRepository;
    private final CurrentHouseholdResolver currentHouseholdResolver;
    private final Clock clock;

    @Transactional(readOnly = true)
    public PageResponse<ResidentNotificationResponse> list(
            AppUser currentUser,
            boolean importantOnly,
            NotificationType type,
            boolean unreadOnly,
            int page,
            int size
    ) {
        Long householdId = currentHouseholdResolver.resolve(currentUser).getId();

        Specification<HouseholdNotification> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            // AC3: chỉ thông báo của hộ mình và đã gửi thành công.
            predicates.add(cb.equal(root.get("household").get("id"), householdId));
            predicates.add(cb.equal(
                    root.get("deliveryStatus"),
                    NotificationDeliveryStatus.SENT
            ));
            if (importantOnly) {
                predicates.add(cb.equal(root.get("priority"), NotificationPriority.IMPORTANT));
            }
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (unreadOnly) {
                predicates.add(cb.isFalse(root.get("read")));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // AC1: mới nhất trước.
        Page<HouseholdNotification> result = householdNotificationRepository.findAll(
                spec,
                PageRequest.of(
                        page - 1,
                        size,
                        Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"))
                )
        );

        return new PageResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                page,
                size,
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public ResidentNotificationResponse get(AppUser currentUser, Long id) {
        return toResponse(findOwned(currentUser, id));
    }

    @Transactional
    public ResidentNotificationResponse markRead(AppUser currentUser, Long id) {
        HouseholdNotification notification = findOwned(currentUser, id);

        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(Instant.now(clock));
            notification = householdNotificationRepository.save(notification);
        }
        return toResponse(notification);
    }

    @Transactional
    public MarkAllReadResponse markAllRead(AppUser currentUser) {
        Long householdId = currentHouseholdResolver.resolve(currentUser).getId();

        return new MarkAllReadResponse(
                householdNotificationRepository.markAllRead(householdId, Instant.now(clock))
        );
    }

    private HouseholdNotification findOwned(AppUser currentUser, Long id) {
        Household household = currentHouseholdResolver.resolve(currentUser);

        HouseholdNotification notification = householdNotificationRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông báo"));

        if (!notification.getHousehold().getId().equals(household.getId())) {
            throw new ForbiddenException(
                    "Bạn không có quyền xem thông báo của hộ gia đình khác"
            );
        }

        // Bản ghi FAILED/SKIPPED chưa từng đến tay cư dân nên xem như không tồn tại.
        if (notification.getDeliveryStatus() != NotificationDeliveryStatus.SENT) {
            throw new ResourceNotFoundException("Không tìm thấy thông báo");
        }
        return notification;
    }

    private ResidentNotificationResponse toResponse(HouseholdNotification n) {
        return new ResidentNotificationResponse(
                n.getId(),
                n.getType(),
                n.getPriority(),
                n.getTitle(),
                n.getContent(),
                n.getAmountDue(),
                n.getDueDate(),
                n.isRead(),
                n.getReadAt(),
                n.getSentAt()
        );
    }
}
