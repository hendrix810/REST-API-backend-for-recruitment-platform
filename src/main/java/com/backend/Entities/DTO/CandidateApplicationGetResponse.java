package com.backend.Entities.DTO;

import com.backend.Entities.Domain.Application;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.Job;
import com.backend.Enums.ApplicationStatus;
import com.backend.Enums.JobType;
import lombok.Getter;

import java.time.Instant;

@Getter
public class CandidateApplicationGetResponse {
    int application_id;
    int job_id;
    int candidate_id;
    String cv_url;
    String cover_letter;
    ApplicationStatus status;
    Instant applied_at;
    Instant updated_at;
    String job_title;
    String location;
    JobType job_type;
    String company_name;
    String logo_url;

    public CandidateApplicationGetResponse(Application application, Job job, Company company, String domain, String presignedCvUrl) {
        this.application_id = application.getId();
        this.job_id = application.getJobId();
        this.candidate_id = application.getCandidateId();
        this.cv_url = presignedCvUrl;
        this.cover_letter = application.getCoverLetter();
        this.status = application.getStatus();
        this.applied_at = application.getAppliedAt();
        this.updated_at = application.getUpdatedAt();
        this.job_title = job.getTitle();
        this.location = job.getLocation();
        this.job_type = job.getType();
        this.company_name = company.getCompanyName();
        if (company.getLogoUrl() != null && !company.getLogoUrl().isBlank()) this.logo_url = domain + company.getLogoUrl();
    }
}
