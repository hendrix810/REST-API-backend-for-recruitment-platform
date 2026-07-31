package com.backend.Entities.DTO.CvSearchController;

import com.backend.Entities.Domain.Candidate;
import com.backend.Enums.CandidateGender;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;

@Getter
public class CvSearchDetailResponse {
    private final int id;
    private final String full_name;
    private final String phone;
    private final String address;
    private final LocalDate birth_date;
    private final CandidateGender gender;
    private final String skills;
    private final String experience;
    private final String education;
    private final String cv_url;
    private final String avatar_url;
    private final Instant created_at;
    private final int cv_views_used;
    private final int cv_views_limit;

    public CvSearchDetailResponse(Candidate candidate, String domain, String presignedCvUrl,
                                   int cvViewsUsed, int cvViewsLimit) {
        this.id = candidate.getId();
        this.full_name = candidate.getFullname();
        this.phone = candidate.getPhone();
        this.address = candidate.getAddress();
        this.birth_date = candidate.getBirthDate();
        this.gender = candidate.getGender();
        this.skills = candidate.getSkills();
        this.experience = candidate.getExperience();
        this.education = candidate.getEducation();
        this.cv_url = presignedCvUrl;
        this.avatar_url = (candidate.getAvatarUrl() != null && !candidate.getAvatarUrl().isBlank()) ? domain + candidate.getAvatarUrl() : null;
        this.created_at = candidate.getCreatedAt();
        this.cv_views_used = cvViewsUsed;
        this.cv_views_limit = cvViewsLimit;
    }
}
