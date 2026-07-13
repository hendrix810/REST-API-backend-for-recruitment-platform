package com.backend.Entities.JPA;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "packages", schema = "joblink_db", uniqueConstraints = {@UniqueConstraint(name = "code",
        columnNames = {"code"})})
public class PackageJPA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @ColumnDefault("0")
    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @ColumnDefault("30")
    @Column(name = "duration_days", nullable = false)
    private Integer durationDays;

    @ColumnDefault("3")
    @Column(name = "max_job_posts", nullable = false)
    private Integer maxJobPosts;

    @ColumnDefault("0")
    @Column(name = "max_vip_posts", nullable = false)
    private Integer maxVipPosts;

    @ColumnDefault("0")
    @Column(name = "can_search_cv", nullable = false)
    private Boolean canSearchCv;

    @ColumnDefault("0")
    @Column(name = "max_cv_views", nullable = false)
    private Integer maxCvViews;

    @Lob
    @Column(name = "description")
    private String description;

    @ColumnDefault("1")
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @ColumnDefault("0")
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @ColumnDefault("current_timestamp()")
    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;
}