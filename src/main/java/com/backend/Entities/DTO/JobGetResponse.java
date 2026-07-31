package com.backend.Entities.DTO;

import com.backend.Entities.Domain.Category;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.Job;
import com.backend.Enums.JobStatus;
import com.backend.Enums.JobType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class JobGetResponse{
    private int id;
    private int company_id;
    private Integer category_id;
    private String title;
    private String description;
    private String requirements;
    private String benefits;
    private BigDecimal salary_min;
    private BigDecimal salary_max;
    private boolean salary_negotiable;
    private String location;
    private JobType job_type;
    private String experience_level;
    private Integer vacancies;
    private LocalDate deadline;
    private JobStatus status;
    private Boolean is_vip;
    private Boolean is_featured;
    private Integer views;
    private Instant created_at;
    private Instant updated_at;
    private String company_name;
    private String logo_url;
    private String category_name;

    public JobGetResponse(Job job, Company company, String domain) {
        this.id = job.getId();
        this.company_id = job.getCompany_id();

        if (job.getCategory() != null) {
            this.category_id = job.getCategory().getId();
            this.category_name = job.getCategory().getName();
        }

        this.title = job.getTitle();
        this.description = job.getDescription();
        this.requirements = job.getRequirements();
        this.benefits = job.getBenefits();
        this.salary_min = job.getSalaryMin();
        this.salary_max = job.getSalaryMax();
        this.salary_negotiable = job.isSalaryNegotiable();
        this.location = job.getLocation();
        this.job_type = job.getType();
        this.experience_level = job.getExperienceLevel();
        this.vacancies = job.getVacanies();
        this.deadline = job.getDeadline();
        this.status = job.getStatus();
        this.is_vip = job.isVip();
        this.is_featured = job.isFeatured();
        this.views = job.getViews();
        this.created_at = job.getCreatedAt();
        this.updated_at = job.getUpdatedAt();
        this.company_name = company.getCompanyName();
        this.logo_url = (company.getLogoUrl() != null && !company.getLogoUrl().isBlank()) ? domain + company.getLogoUrl() : null;
    }
}
