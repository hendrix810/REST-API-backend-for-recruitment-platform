package com.backend.Entities.JPA;

import com.backend.Enums.JobStatus;
import com.backend.Enums.JobType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "jobs", schema = "joblink_db", indexes = {
        @Index(name = "company_id",
                columnList = "company_id"),
        @Index(name = "category_id",
                columnList = "category_id"),
        @Index(name = "ft_title_desc",
                columnList = "title, description")})
public class JobJPA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJPA company;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "category_id")
    private CategoryJPA category;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Lob
    @Column(name = "description", nullable = false)
    private String description;

    @Lob
    @Column(name = "requirements")
    private String requirements;

    @Lob
    @Column(name = "benefits")
    private String benefits;

    @Column(name = "salary_min")
    private BigDecimal salaryMin;

    @Column(name = "salary_max")
    private BigDecimal salaryMax;

    @ColumnDefault("0")
    @Column(name = "salary_negotiable", nullable = false)
    private Boolean salaryNegotiable;

    @Column(name = "location")
    private String location;

    @ColumnDefault("'full_time'")
    @Lob
    @Column(name = "job_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private JobType jobType;

    @Column(name = "experience_level", length = 100)
    private String experienceLevel;

    @ColumnDefault("1")
    @Column(name = "vacancies", nullable = false)
    private Integer vacancies;

    @Column(name = "deadline")
    private LocalDate deadline;

    @ColumnDefault("'active'")
    @Lob
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private JobStatus status;

    @ColumnDefault("0")
    @Column(name = "views", nullable = false)
    private Integer views;

    @ColumnDefault("current_timestamp()")
    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @ColumnDefault("current_timestamp()")
    @Column(name = "updated_at", insertable = false)
    private Instant updatedAt;

    @ColumnDefault("0")
    @Column(name = "is_vip", nullable = false)
    private Boolean isVip;

    @ColumnDefault("0")
    @Column(name = "is_featured", nullable = false)
    private Boolean isFeatured;

}