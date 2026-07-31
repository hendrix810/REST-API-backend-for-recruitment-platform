package com.backend.Entities.DTO.CvSearchController;

import com.backend.Entities.Domain.Candidate;
import com.backend.Enums.CandidateGender;
import lombok.Getter;

import java.time.Instant;

@Getter
public class CvSearchCandidateResponse {
    private final int id;
    private final String full_name;
    private final String address;
    private final String gender;
    private final String skills;
    private final String experience;
    private final String education;
    private final String avatar_url;
    private final Instant created_at;

    public CvSearchCandidateResponse(Candidate candidate, String domain) {
        this.id = candidate.getId();
        this.full_name = candidate.getFullname();
        this.address = candidate.getAddress();
        this.gender = candidate.getGender() != null ? candidate.getGender().name() : null;
        this.skills = candidate.getSkills();
        this.experience = candidate.getExperience();
        this.education = candidate.getEducation();
        this.avatar_url = (candidate.getAvatarUrl() != null && !candidate.getAvatarUrl().isBlank()) ? domain + candidate.getAvatarUrl() : null;
        this.created_at = candidate.getCreatedAt();
    }
}
