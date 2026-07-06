package com.backend.Utilities.Mapper;

import com.backend.Entities.Domain.Candidate;
import com.backend.Entities.Domain.User;
import com.backend.Entities.JPA.CandidateJPA;
import com.backend.Entities.JPA.UserJPA;
import com.backend.Exceptions.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CandidateMapper {
    private final UserMapper userMapper;

    public CandidateJPA toJPA(Candidate domain) throws Exception {
        if (domain == null) throw new Exception("domain entity không được null");

        CandidateJPA jpa = new CandidateJPA();
        User domainUser = domain.getUser();

        if(domain.getId()!=0) jpa.setId(domain.getId());
        jpa.setUser(userMapper.toJPA(domainUser));
        jpa.setFullName(domain.getFullname());
        jpa.setPhone(domain.getPhone());
        jpa.setAddress(domain.getAddress());
        jpa.setBirthDate(domain.getBirthDate());
        jpa.setGender(domain.getGender());
        jpa.setSkills(domain.getSkills());
        jpa.setExperience(domain.getExperience());
        jpa.setEducation(domain.getEducation());
        jpa.setCvUrl(domain.getCvUrl());
        jpa.setAvatarUrl(domain.getAvatarUrl());
        jpa.setCreatedAt(domain.getCreatedAt());
        jpa.setIsSearchable(domain.isSearchable());

        return jpa;
    }

    public Candidate toDomain(CandidateJPA candidateJpa) throws Exception {
        if (candidateJpa == null) throw new Exception("jpa của candidate không được null");

        Candidate domain = new Candidate();
        UserJPA JpaUser = candidateJpa.getUser();

        domain.setUserId(JpaUser.getUserId());
        domain.setEmail(JpaUser.getEmail());
        domain.setPassword(JpaUser.getPassword());
        domain.setRole(JpaUser.getRole());
        domain.setStatus(JpaUser.getStatus());
        domain.setCreatedAt(JpaUser.getCreatedAt());
        domain.setUpdatedAt(JpaUser.getUpdatedAt());

        domain.setId(candidateJpa.getId());
        domain.setFullname(candidateJpa.getFullName());
        domain.setPhone(candidateJpa.getPhone());
        domain.setAddress(candidateJpa.getAddress());
        domain.setBirthDate(candidateJpa.getBirthDate());
        domain.setGender(candidateJpa.getGender());
        domain.setSkills(candidateJpa.getSkills());
        domain.setExperience(candidateJpa.getExperience());
        domain.setEducation(candidateJpa.getEducation());
        domain.setCvUrl(candidateJpa.getCvUrl());
        domain.setAvatarUrl(candidateJpa.getAvatarUrl());
        domain.setCreatedAt(candidateJpa.getCreatedAt());

        return domain;
    }

    public void mergeCandidateJPA(CandidateJPA jpa, Candidate domain) {
        if (domain.getFullname() != null) jpa.setFullName(domain.getFullname());
        if (domain.getPhone() != null) jpa.setPhone(domain.getPhone());
        if (domain.getAddress() != null) jpa.setAddress(domain.getAddress());
        if (domain.getBirthDate() != null) jpa.setBirthDate(domain.getBirthDate());
        if (domain.getGender() != null) jpa.setGender(domain.getGender());
        if (domain.getSkills() != null) jpa.setSkills(domain.getSkills());
        if (domain.getExperience() != null) jpa.setExperience(domain.getExperience());
        if (domain.getEducation() != null) jpa.setEducation(domain.getEducation());
        if (domain.getCvUrl() != null) jpa.setCvUrl(domain.getCvUrl());
        if (domain.getAvatarUrl() != null) jpa.setAvatarUrl(domain.getAvatarUrl());
    }
}
