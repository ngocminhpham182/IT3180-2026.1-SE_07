package com.example.bluemoon.repository;

import com.example.bluemoon.model.NotificationBatch;
import com.example.bluemoon.model.enums.NotificationType;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface NotificationBatchRepository
        extends JpaRepository<NotificationBatch, Long>,
        JpaSpecificationExecutor<NotificationBatch> {

    Optional<NotificationBatch> findFirstByTypeAndBillingPeriod_IdOrderByIdAsc(
            NotificationType type,
            Long billingPeriodId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM NotificationBatch b WHERE b.id = :id")
    Optional<NotificationBatch> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"billingPeriod", "createdBy"})
    Optional<NotificationBatch> findWithRelationsById(Long id);

    @Override
    @EntityGraph(attributePaths = {"billingPeriod", "createdBy"})
    Page<NotificationBatch> findAll(Specification<NotificationBatch> spec, Pageable pageable);
}
