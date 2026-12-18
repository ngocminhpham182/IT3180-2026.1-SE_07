package com.example.bluemoon.repository;

import com.example.bluemoon.model.HouseholdNotification;
import com.example.bluemoon.model.enums.NotificationDeliveryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

public interface HouseholdNotificationRepository
        extends JpaRepository<HouseholdNotification, Long>,
        JpaSpecificationExecutor<HouseholdNotification> {

    @EntityGraph(attributePaths = "household")
    List<HouseholdNotification> findByBatch_IdAndDeliveryStatusInOrderByIdAsc(
            Long batchId,
            Collection<NotificationDeliveryStatus> statuses
    );

    long countByBatch_IdAndDeliveryStatus(Long batchId, NotificationDeliveryStatus status);

    long countByBatch_IdAndReadTrue(Long batchId);

    @Override
    @EntityGraph(attributePaths = "household")
    Page<HouseholdNotification> findAll(
            Specification<HouseholdNotification> spec,
            Pageable pageable
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE HouseholdNotification n
            SET n.read = TRUE, n.readAt = :readAt
            WHERE n.household.id = :householdId
              AND n.read = FALSE
              AND n.deliveryStatus = com.example.bluemoon.model.enums.NotificationDeliveryStatus.SENT
            """)
    int markAllRead(
            @Param("householdId") Long householdId,
            @Param("readAt") Instant readAt
    );
}
