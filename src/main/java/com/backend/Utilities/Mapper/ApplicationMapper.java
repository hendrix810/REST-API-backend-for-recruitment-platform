package com.backend.Utilities.Mapper;

import com.backend.Entities.Domain.Application;
import com.backend.Entities.JPA.ApplicationJPA;
import com.backend.Entities.JPA.CandidateJPA;
import com.backend.Entities.JPA.CompanyJPA;
import com.backend.Entities.JPA.JobJPA;
import org.springframework.stereotype.Component;

@Component
public class ApplicationMapper {

    public ApplicationJPA toJPA(Application domain, CandidateJPA canJpa, JobJPA jobJpa) throws RuntimeException {
        if (canJpa==null) throw new RuntimeException("object jpa candidate không được null");
        if (jobJpa==null) throw new RuntimeException("object jpa của job không được null");

        ApplicationJPA jpaEntity = new ApplicationJPA();

        if(domain.getId()!=0) jpaEntity.setId(domain.getId());
        else jpaEntity.setId(null);
        jpaEntity.setJob(jobJpa);
        jpaEntity.setCandidate(canJpa);
        jpaEntity.setCvUrl(domain.getCvUrl());
        jpaEntity.setCoverLetter(domain.getCoverLetter());
        jpaEntity.setStatus(domain.getStatus());
        jpaEntity.setAppliedAt(domain.getAppliedAt());
        jpaEntity.setUpdatedAt(domain.getUpdatedAt());

        return jpaEntity;
    }

    public Application toDomain(ApplicationJPA jpa) throws RuntimeException {
        if (jpa == null) throw new RuntimeException("object jpa của application không được null");

        Application domain = new Application();

        domain.setId(jpa.getId());
        domain.setJobId(jpa.getJob().getId());
        domain.setCandidateId(jpa.getCandidate().getId());
        domain.setCvUrl(jpa.getCvUrl());
        domain.setCoverLetter(jpa.getCoverLetter());
        domain.setStatus(jpa.getStatus());
        domain.setAppliedAt(jpa.getAppliedAt());
        domain.setUpdatedAt(jpa.getUpdatedAt());

        return domain;
    }

    public void merge(ApplicationJPA jpa, Application domain) {
        if (domain.getCvUrl() != null) jpa.setCvUrl(domain.getCvUrl());
        if (domain.getCoverLetter() != null) jpa.setCoverLetter(domain.getCoverLetter());
        if (domain.getStatus() != null) jpa.setStatus(domain.getStatus());
    }
}
