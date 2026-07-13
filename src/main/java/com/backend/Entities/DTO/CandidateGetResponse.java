package com.backend.Entities.DTO;

import com.backend.Entities.Domain.Candidate;
import com.backend.Enums.CandidateGender;

import java.time.Instant;
import java.time.LocalDate;

public record CandidateGetResponse(int id, int user_id, String full_name, String phone, String address, LocalDate birth_date, CandidateGender gender, String skills, String experience, String education, String cv_url, String avatar_url, Boolean is_searchable, Instant created_at) {
    public CandidateGetResponse(Candidate input) {
        this(input.getId(), input.getUserId(), input.getFullname(), input.getPhone(), input.getAddress(), input.getBirthDate(), input.getGender(), input.getSkills(), input.getExperience(), input.getEducation(), input.getCvUrl(), input.getAvatarUrl(), input.isSearchable(), input.getCreatedAt());
    }
}
