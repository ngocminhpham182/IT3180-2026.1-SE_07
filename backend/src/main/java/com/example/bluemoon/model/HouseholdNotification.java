package com.example.bluemoon.model;

import com.example.bluemoon.model.enums.NotificationDeliveryStatus;
import com.example.bluemoon.model.enums.NotificationPriority;
import com.example.bluemoon.model.enums.NotificationType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/** Thông báo gửi tới một hộ trong một đợt phát hành (US-24..US-27). */
@Entity
@Table(
        name = "household_notification",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_batch_household",
                        columnNames = {"batch_id", "household_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_hn_household_created",
                        columnList = "household_id, created_at"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HouseholdNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id", nullable = false)
    private NotificationBatch batch;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "household_id", nullable = false)
    private Household household;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NotificationType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private NotificationPriority priority = NotificationPriority.IMPORTANT;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "amount_due", precision = 14, scale = 2)
    private BigDecimal amountDue;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_status", nullable = false, length = 20)
    @Builder.Default
    private NotificationDeliveryStatus deliveryStatus = NotificationDeliveryStatus.SENT;

    /** Mã lý do khi FAILED/SKIPPED, ví dụ MISSING_CONTACT, DELIVERY_CHANNEL_ERROR. */
    @Column(name = "failure_reason", length = 255)
    private String failureReason;

    @Column(name = "is_read", nullable = false)
    private boolean read;

    @Column(name = "read_at")
    private Instant readAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
