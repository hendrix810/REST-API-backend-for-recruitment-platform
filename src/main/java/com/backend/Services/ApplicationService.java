package com.backend.Services;

import com.backend.Entities.Domain.Application;
import com.backend.Entities.JPA.ApplicationJPA;
import com.backend.Entities.JPA.CandidateJPA;
import com.backend.Entities.JPA.JobJPA;
import com.backend.Enums.ApplicationStatus;
import com.backend.Repositories.JPA.ApplicationJpaRepository;
import com.backend.Repositories.JPA.CandidateJpaRepository;
import com.backend.Repositories.JPA.JobJpaRepository;
import com.backend.Utilities.Mapper.ApplicationMapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ApplicationService {
    private final ApplicationJpaRepository applicationJpaRepository;
    private final ApplicationMapper applicationMapper;
    private final JobJpaRepository jobJpaRepositor;
    private final CandidateJpaRepository candidateJpaRepository;

    @Transactional
    public Application CreateApplication(int jobId, int candidateId, String cvUrl, String coverLetter) throws Exception {
        if (applicationJpaRepository.existsByJobIdAndCandidateId(jobId, candidateId)) {
            throw new RuntimeException("You have already applied to this job");
        }

        Application domain = new Application();
        domain.setJobId(jobId);
        domain.setCandidateId(candidateId);
        domain.setCvUrl(cvUrl);
        domain.setCoverLetter(coverLetter);
        domain.setStatus(ApplicationStatus.pending);

        CandidateJPA canJpa = candidateJpaRepository.getReferenceById(domain.getCandidateId());
        JobJPA jobJPA = jobJpaRepositor.getReferenceById(domain.getJobId());
        try {
            ApplicationJPA jpa = applicationMapper.toJPA(domain,canJpa,jobJPA);
            jpa = applicationJpaRepository.save(jpa);
            return applicationMapper.toDomain(jpa);
        } catch (Exception e) {
            log.error("khoong thể tạo đơn ứng tuyển do {}",e.getMessage());
            throw new Exception();
        }
    }

    public Application ReadApplication(int id) throws Exception {
        ApplicationJPA jpa = applicationJpaRepository.findById(id).orElse(null);
        try {
            return applicationMapper.toDomain(jpa);
        } catch (Exception e) {
            log.error("không thể tạo đơn ứng tuyển do {}",e.getMessage());
            throw new Exception();
        }
    }

    public List<Application> ReadApplicationsByJob(int jobId) {
        return applicationJpaRepository.findByJobId(jobId).stream()
                .map(applicationMapper::toDomain)
                .collect(Collectors.toList());
    }

    public List<Application> ReadApplicationsByCandidate(int candidateId) {
        return applicationJpaRepository.findByCandidateId(candidateId).stream()
                .map(applicationMapper::toDomain)
                .collect(Collectors.toList());
    }

    public List<Application> ReadAllApplications() {
        return applicationJpaRepository.findAll().stream()
                .map(applicationMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Transactional
    public Application UpdateApplicationStatus(int id, ApplicationStatus status) {
        ApplicationJPA jpa = applicationJpaRepository.findById(id).orElse(null);
        if (jpa == null) return null;

        jpa.setStatus(status);
        jpa = applicationJpaRepository.save(jpa);
        try {
            return applicationMapper.toDomain(jpa);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional
    public void DeleteApplication(int id) {
        applicationJpaRepository.deleteById(id);
    }

    public boolean HasApplied(int jobId, int candidateId) {
        return applicationJpaRepository.existsByJobIdAndCandidateId(jobId, candidateId);
    }
}
