package com.backend.Entities.JPA;

import com.backend.Enums.SubscriptionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "company_subscriptions", schema = "joblink_db", indexes = {
        @Index(name = "company_id",
                columnList = "company_id"),
        @Index(name = "package_id",
                columnList = "package_id"),
        @Index(name = "payment_id",
                columnList = "payment_id")})
public class CompanySubscriptionJPA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJPA company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "package_id", nullable = false)
    private PackageJPA packageField;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id")
    private PaymentJPA payment;

    @ColumnDefault("current_timestamp()")
    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @ColumnDefault("0")
    @Column(name = "job_posts_used", nullable = false)
    private Integer jobPostsUsed;

    @ColumnDefault("0")
    @Column(name = "vip_posts_used", nullable = false)
    private Integer vipPostsUsed;

    @ColumnDefault("0")
    @Column(name = "cv_views_used", nullable = false)
    private Integer cvViewsUsed;

    @ColumnDefault("'active'")
    @Lob
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SubscriptionStatus status;


}