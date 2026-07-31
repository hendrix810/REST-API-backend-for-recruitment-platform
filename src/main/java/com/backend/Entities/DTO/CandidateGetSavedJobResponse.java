package com.backend.Entities.DTO;

import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.Job;
import com.backend.Enums.JobStatus;
import com.backend.Enums.JobType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public class CandidateGetSavedJobResponse {
    //Field thông tin của saved job
    public int saved_id;
    public Instant saved_at;
    //Field thông tin của category
    public Integer category_id;
    //Field thông tin của công ty
    public int company_id;
    public String company_name;
    public String logo_url;
    //Field thông tin của công việc
    public int job_id;
    public String title;
    public String description;
    public String requirements;
    public String benefits;
    public BigDecimal salary_min;
    public BigDecimal salary_max;
    public boolean salary_negotiable;
    public String location;
    public JobType job_type;
    public String experience_level;
    public int vacancies;
    public LocalDate deadline;
    public JobStatus status;
    public boolean is_vip;
    public boolean is_featured;
    public int views;
    public Instant created_at;
    public Instant updated_at;

    public CandidateGetSavedJobResponse(int saved_id, Instant saved_at, Job job, Company com, String domain) {
        this.saved_id = saved_id;
        this.saved_at = saved_at;
        this.job_id = job.getId();
        this.company_id = com.getId();
        this.category_id = job.getCategory().getId();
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
        this.company_name = com.getCompanyName();
        this.logo_url = (com.getLogoUrl() != null && !com.getLogoUrl().isBlank()) ? domain + com.getLogoUrl() : null;
    }
}
