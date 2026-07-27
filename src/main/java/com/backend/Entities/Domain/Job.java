package com.backend.Entities.Domain;

import com.backend.Entities.JPA.CategoryJPA;
import com.backend.Enums.JobStatus;
import com.backend.Enums.JobType;
import jakarta.annotation.Nullable;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
public class Job {
    private Integer id;
    private int company_id;
    private Category category;
    private String title;
    private String description;
    private String requirements;
    private String benefits;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private boolean salaryNegotiable;
    private String location;
    private JobType type;
    private String experienceLevel;
    private int vacanies;
    private LocalDate deadline;
    private JobStatus status;
    private int views;
    private Instant createdAt;
    private Instant updatedAt;
    private boolean isVip;
    private boolean isFeatured;

    public void setCategory(Category domain) {
        if (domain.getId()==null) this.category = new Category(domain.getName(),domain.getSlug());
        else this.category = new Category(domain.getId(),domain.getName(),domain.getName());
    }

    public Instant getCreatedAtForComparator() {
        return createdAt;
    }
}

