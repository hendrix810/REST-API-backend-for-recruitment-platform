package com.backend.Entities.JPA;

import com.backend.Enums.PaymentMethod;
import com.backend.Enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "payments", schema = "joblink_db", indexes = {
        @Index(name = "company_id",
                columnList = "company_id"),
        @Index(name = "package_id",
                columnList = "package_id")})
public class PaymentJPA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJPA company;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "package_id", nullable = false)
    private PackageJPA packageField;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @ColumnDefault("'pending'")
    @Lob
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentStatus status;

    @ColumnDefault("'demo'")
    @Lob
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;

    @Column(name = "transaction_code", length = 100)
    private String transactionCode;

    @Lob
    @Column(name = "note")
    private String note;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "terms_accepted_at")
    private Instant termsAcceptedAt;

    @Column(name = "terms_version", length = 20)
    private String termsVersion;

    @Column(name = "privacy_version", length = 20)
    private String privacyVersion;

    @Column(name = "accepted_ip", length = 64)
    private String acceptedIp;

    @Column(name = "accepted_user_agent", length = 500)
    private String acceptedUserAgent;

    public PaymentJPA(Integer id, CompanyJPA company, PackageJPA packageField, BigDecimal amount, PaymentStatus status, PaymentMethod paymentMethod, String transactionCode, String note, Instant paidAt, Instant createdAt) {
        this.id = id;
        this.company = company;
        this.packageField = packageField;
        this.amount = amount;
        this.status = status;
        this.paymentMethod = paymentMethod;
        this.transactionCode = transactionCode;
        this.note = note;
        this.paidAt = paidAt;
        this.createdAt = createdAt;
    }

    public PaymentJPA() {
    }
}