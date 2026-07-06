package com.backend.Entities.Domain;

import com.backend.Enums.CandidateGender;
import com.backend.Enums.UserRole;
import com.backend.Enums.UserStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
public class Candidate extends User{
    private int id;
    private String fullname;
    private String phone;
    private String address;
    private LocalDate birthDate;
    private CandidateGender gender;
    private String skills;
    private String experience;
    private String education;
    private String cvUrl;
    private String avatarUrl;
    private Instant createdAt;
    private boolean isSearchable;

    public Candidate(String email, String password, UserRole role, UserStatus status, String fullname) {
        super(email, password, role, status);
        this.fullname = fullname;
    }

    @Override
    public User getUser() {
        return super.getUser();
    }

    public Candidate(){

    }
}
