package com.backend.Entities.DTO.ApplicationController;

import com.backend.Entities.Domain.Application;
import com.backend.Entities.Domain.Candidate;
import com.backend.Enums.ApplicationStatus;
import lombok.Getter;

import java.time.Instant;

@Getter
public class ApplicationCandidatesGetResponse {
    private final int id;
    private final int job_id;
    private final int candidate_id;
    private final String cv_url;
    private final String cover_letter;
    private final ApplicationStatus status;
    private final Instant applied_at;
    private final Instant updated_at;
    private final String full_name;
    private final String phone;
    private final String skills;
    private final String experience;
    private final String avatar_url;
    private final String email;

    public ApplicationCandidatesGetResponse(Application application, Candidate candidate, String domain, String presignedCvUrl) {
        this.id = application.getId();
        this.job_id = application.getJobId();
        this.candidate_id = application.getCandidateId();
        this.cv_url = presignedCvUrl;
        this.cover_letter = application.getCoverLetter();
        this.status = application.getStatus();
        this.applied_at = application.getAppliedAt();
        this.updated_at = application.getUpdatedAt();
        this.full_name = candidate.getFullname();
        this.phone = candidate.getPhone();
        this.skills = candidate.getSkills();
        this.experience = candidate.getExperience();
        this.avatar_url = (candidate.getAvatarUrl() != null && !candidate.getAvatarUrl().isBlank()) ? domain + candidate.getAvatarUrl() : null;
        this.email = candidate.getEmail();
    }
}
