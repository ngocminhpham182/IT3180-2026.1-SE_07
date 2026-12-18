package com.example.bluemoon.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/** Tài khoản nhận tiền và mã QR tĩnh của Ban quản trị (US-21). */
@Entity
@Table(name = "bank_payment_config")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankPaymentConfig {

    public static final String DEFAULT_SYNTAX_TEMPLATE = "{APARTMENT_NO} {PERIOD_CODE}";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bank_code", nullable = false, length = 30)
    private String bankCode;

    @Column(name = "bank_name", nullable = false, length = 150)
    private String bankName;

    @Column(name = "account_number", nullable = false, length = 50)
    private String accountNumber;

    @Column(name = "account_holder", nullable = false, length = 150)
    private String accountHolder;

    @Column(name = "qr_image_url", nullable = false, columnDefinition = "TEXT")
    private String qrImageUrl;

    @Column(name = "syntax_template", nullable = false, length = 100)
    @Builder.Default
    private String syntaxTemplate = DEFAULT_SYNTAX_TEMPLATE;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private AppUser updatedBy;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    protected void touch() {
        updatedAt = Instant.now();
        if (syntaxTemplate == null || syntaxTemplate.isBlank()) {
            syntaxTemplate = DEFAULT_SYNTAX_TEMPLATE;
        }
    }
}
