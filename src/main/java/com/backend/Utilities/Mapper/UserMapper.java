package com.backend.Utilities.Mapper;

import com.backend.Entities.Domain.User;
import com.backend.Entities.JPA.UserJPA;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserJPA toJPA(User domain) throws RuntimeException {
        if (domain == null) throw new RuntimeException("domain của user không được null");
        UserJPA jpa = new UserJPA();

        if(domain.getUserId()!=0) jpa.setUserId(domain.getUserId());
        jpa.setEmail(domain.getEmail());
        jpa.setPassword(domain.getPassword());
        jpa.setRole(domain.getRole());
        jpa.setStatus(domain.getStatus());
        jpa.setCreatedAt(domain.getCreatedAt());
        jpa.setUpdatedAt(domain.getUpdatedAt());
        jpa.setTermsAcceptedAt(domain.getTermsAcceptedAt());
        jpa.setTermsVersion(domain.getTermsVersion());
        return jpa;
    }

    public User toDomain(UserJPA jpa) throws RuntimeException {
        if (jpa == null) throw new RuntimeException("jpa của user không được null");
        User domain = new User();

        domain.setUserId(jpa.getUserId());
        domain.setEmail(jpa.getEmail());
        domain.setPassword(jpa.getPassword());
        domain.setRole(jpa.getRole());
        domain.setStatus(jpa.getStatus());
        domain.setCreatedAt(jpa.getCreatedAt());
        domain.setUpdatedAt(jpa.getUpdatedAt());
        domain.setTermsAcceptedAt(jpa.getTermsAcceptedAt());
        domain.setTermsVersion(jpa.getTermsVersion());
        return domain;
    }

    public void merge(UserJPA jpa, User domain) {
        if (domain.getEmail() != null) jpa.setEmail(domain.getEmail());
        if (domain.getPassword() != null) jpa.setPassword(domain.getPassword());
        if (domain.getRole() != null) jpa.setRole(domain.getRole());
        if (domain.getStatus() != null) jpa.setStatus(domain.getStatus());
    }
}
