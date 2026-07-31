package com.backend.Utilities.Mapper;

import com.backend.Entities.Domain.Application;
import com.backend.Entities.JPA.ApplicationJPA;
import com.backend.Entities.JPA.CandidateJPA;
import com.backend.Entities.JPA.CompanyJPA;
import com.backend.Entities.JPA.JobJPA;
import org.springframework.stereotype.Component;

@Component
public class ApplicationMapper {

    public ApplicationJPA toJPA(Application domain, CandidateJPA canJpa, JobJPA jobJpa) {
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
        jpaEntity.setAiScore(domain.getAiScore());
        jpaEntity.setAiLabel(domain.getAiLabel());
        jpaEntity.setAiAnalyzedAt(domain.getAiAnalyzedAt());
        jpaEntity.setStatusNote(domain.getStatusNote());

        return jpaEntity;
    }

    public Application toDomain(ApplicationJPA jpa) {
        Application domain = new Application();

        domain.setId(jpa.getId());
        domain.setJobId(jpa.getJob().getId());
        domain.setCandidateId(jpa.getCandidate().getId());
        domain.setCvUrl(jpa.getCvUrl());
        domain.setCoverLetter(jpa.getCoverLetter());
        domain.setStatus(jpa.getStatus());
        domain.setAppliedAt(jpa.getAppliedAt());
        domain.setUpdatedAt(jpa.getUpdatedAt());
        domain.setAiAnalyzedAt(jpa.getAiAnalyzedAt());
        domain.setAiLabel(jpa.getAiLabel());
        domain.setAiScore(jpa.getAiScore());
        domain.setStatusNote(jpa.getStatusNote());

        return domain;
    }
}
