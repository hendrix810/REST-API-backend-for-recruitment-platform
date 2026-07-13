package com.backend.Entities.DTO;

import com.backend.Enums.JobStatus;
import com.backend.Enums.JobType;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
public class JobPatchRequest {
    private String title;
    private String description;
    private String requirements;
    private String benefits;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private Boolean salaryNegotiable;
    private String Location;
    private JobType jobType;
    private String experienceLevel;
    private int vacanies;
    private LocalDate deadLine;
    private Integer categoryId;
    private JobStatus status;
    // Flags
    private boolean isTitleProvided = false;
    private boolean isDescriptionProvided = false;
    private boolean isRequirementsProvided = false;
    private boolean isBenefitsProvided = false;
    private boolean isSalaryMinProvided = false;
    private boolean isSalaryMaxProvided = false;
    private boolean isSalaryNegotiableProvided = false;
    private boolean isLocationProvided = false;
    private boolean isJobTypeProvided = false;
    private boolean isExperienceLevelProvided = false;
    private boolean isVacaniesProvided = false;
    private boolean isDeadLineProvided = false;
    private boolean isCategoryIdProvided = false;
    private boolean isStatusProvided = false;

    // Setters
    public void setTitle(String title) {
        if (title!=null&&!title.isBlank()) this.title = title;
        this.isTitleProvided = true;
    }

    public void setDescription(String description) {
        if (description!=null&&!description.isBlank()) this.description = description;
        this.isDescriptionProvided = true;
    }

    public void setRequirements(String requirements) {
        if (requirements!=null&&!requirements.isBlank()) this.requirements = requirements;
        this.isRequirementsProvided = true;
    }

    public void setBenefits(String benefits) {
        if (benefits!=null&&!benefits.isBlank()) this.benefits = benefits;
        this.isBenefitsProvided = true;
    }

    public void setSalaryMin(BigDecimal salaryMin) {
        this.salaryMin = salaryMin;
        this.isSalaryMinProvided = true;
    }

    public void setSalaryMax(BigDecimal salaryMax) {
        this.salaryMax = salaryMax;
        this.isSalaryMaxProvided = true;
    }

    public void setSalaryNegotiable(Boolean salaryNegotiable) {
        this.salaryNegotiable = salaryNegotiable;
        this.isSalaryNegotiableProvided = true;
    }

    public void setLocation(String location) {
        if (location!=null&&!location.isBlank()) this.Location = location;
        this.isLocationProvided = true;
    }

    public void setJobType(JobType jobType) {
        this.jobType = jobType;
        this.isJobTypeProvided = true;
    }

    public void setExperienceLevel(String experienceLevel) {
        if (experienceLevel!=null&&!experienceLevel.isBlank()) this.experienceLevel = experienceLevel;
        this.isExperienceLevelProvided = true;
    }

    public void setVacanies(int vacanies) {
        this.vacanies = vacanies;
        this.isVacaniesProvided = true;
    }

    public void setDeadLine(LocalDate deadLine) {
        this.deadLine = deadLine;
        this.isDeadLineProvided = true;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
        this.isCategoryIdProvided = true;
    }

    public void setStatus(JobStatus status) {
        this.status = status;
        this.isStatusProvided = true;
    }
}
