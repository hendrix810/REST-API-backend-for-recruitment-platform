package com.backend.Entities.DTO;

import com.backend.Entities.Domain.Candidate;
import com.backend.Enums.CandidateGender;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;

@Getter
public class CandidateGetResponse {
    private final int id;
    private final int user_id;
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
    private final Boolean is_searchable;
    private final Instant created_at;

    public CandidateGetResponse(Candidate input, String domain, String presignedCvUrl) {
        this.id = input.getId();
        this.user_id = input.getUserId();
        this.full_name = input.getFullname();
        this.phone = input.getPhone();
        this.address = input.getAddress();
        this.birth_date = input.getBirthDate();
        this.gender = input.getGender();
        this.skills = input.getSkills();
        this.experience = input.getExperience();
        this.education = input.getEducation();
        this.cv_url = presignedCvUrl;
        this.avatar_url = (input.getAvatarUrl() != null && !input.getAvatarUrl().isBlank()) ? domain + input.getAvatarUrl() : null;
        this.is_searchable = input.isSearchable();
        this.created_at = input.getCreatedAt();
    }
}
