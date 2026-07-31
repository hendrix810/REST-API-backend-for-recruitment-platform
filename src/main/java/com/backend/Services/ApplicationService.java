package com.backend.Services;

import com.backend.Entities.DTO.ApplicationController.ApplicationCandidatesGetResponse;
import com.backend.Entities.DTO.ApplicationController.ApplicationPostRequest;
import com.backend.Entities.DTO.ApplicationController.ApplicationStatusUpdateRequest;
import com.backend.Entities.DTO.PipelineStageCandidateCount;
import com.backend.Entities.Domain.*;
import com.backend.Entities.JPA.ApplicationJPA;
import com.backend.Entities.JPA.ApplicationStatusHistoryJPA;
import com.backend.Entities.JPA.CompanyJPA;
import com.backend.Entities.JPA.JobJPA;
import com.backend.Enums.ApplicationStatus;
import com.backend.Enums.JobStatus;
import com.backend.Exceptions.ApplicationController.AlreadyApplied;
import com.backend.Exceptions.ApplicationController.JobClosed;
import com.backend.Exceptions.ApplicationController.JobExpired;
import com.backend.Exceptions.ApplicationController.JobNotFound;
import com.backend.Exceptions.ApplicationController.NoCV;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.ApplicationHistoryJpaRepository;
import com.backend.Repositories.JPA.ApplicationJpaRepository;
import com.backend.Repositories.JPA.CandidateJpaRepository;
import com.backend.Repositories.JPA.JobJpaRepository;
import com.backend.Utilities.Mapper.ApplicationHistoryMapper;
import com.backend.Utilities.Mapper.ApplicationMapper;
import com.backend.Utilities.Mapper.CandidateMapper;
import com.backend.Utilities.Mapper.JobMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ApplicationService {
    private final ApplicationJpaRepository applicationJpaRepository;
    private final ApplicationMapper applicationMapper;
    private final JobJpaRepository jobJpaRepositor;
    private final CandidateJpaRepository candidateJpaRepository;
    private final BucketService bucketService;
    private final CandidateMapper candidateMapper;
    private final JobMapper jobMapper;
    private final ApplicationHistoryJpaRepository applicationHistoryJpaRepository;
    private final ApplicationHistoryMapper applicationHistoryMapper;

    @Transactional(readOnly = true)
    public List<PipelineStageCandidateCount> getStats() {
        Map<ApplicationStatus, Integer> counter = new EnumMap<>(ApplicationStatus.class);

        for (ApplicationStatus status : ApplicationStatus.values()) {counter.put(status, 0);}

        List<ApplicationJPA> applications = applicationJpaRepository.findAll();

        applications.forEach(application -> counter.computeIfPresent(application.getStatus(), (k, v) -> v + 1));

        List<PipelineStageCandidateCount> result = new ArrayList<>();

        counter.forEach((status, count) -> result.add(new PipelineStageCandidateCount(status, count)));

        return result;
    }

    @Transactional
    public Application CreateApplication(ApplicationPostRequest request) throws Exception {
        int jobId = request.getJobId();
        Candidate candidate = request.getCandidate();

        JobJPA jobJPA = jobJpaRepositor.findById(jobId).orElseThrow(JobNotFound::new);

        Job applyJob = jobMapper.toDomain(jobJPA);

        if (applyJob.getStatus() == JobStatus.closed) throw new JobClosed();
        if (applyJob.getStatus() == JobStatus.expired) throw new JobExpired();
        if (applicationJpaRepository.existsByJobIdAndCandidateId(jobId, candidate.getId())) {
            throw new AlreadyApplied();
        }

        Application newApplication = new Application();

        newApplication.setJobId(applyJob.getId());
        newApplication.setCandidateId(candidate.getId());

        String cvUrl;
        if (request.getFile()==null||request.getFile().isEmpty()) {
            if (candidate.getCvUrl() == null || candidate.getCvUrl().isBlank()) throw new NoCV();
            else cvUrl = bucketService.copyCandidateCvToJobFolder(candidate.getCvUrl(),applyJob.getId());
        } else {
            cvUrl = bucketService.uploadCv(request.getFile(),candidate,applyJob.getId());
        }
        newApplication.setCvUrl(cvUrl);

        if (request.getCoverLetter() != null && !request.getCoverLetter().isBlank())
            newApplication.setCoverLetter(request.getCoverLetter());

        ApplicationHistory newHistory = newApplication.setStatus(ApplicationStatus.pending,null,null);

        ApplicationJPA jpa = applicationMapper.toJPA(newApplication, candidateMapper.toJPA(candidate), jobJPA);
        jpa = applicationJpaRepository.save(jpa);
        applicationHistoryJpaRepository.save(applicationHistoryMapper.toJpa(newHistory, null));

        return applicationMapper.toDomain(jpa);
    }
// Unused code
//    public Application ReadApplication(int id) throws BusinessException {
//        ApplicationJPA jpa = applicationJpaRepository.findById(id).orElseThrow(() -> new BusinessException("đơn ứng tuyển này không tồn tại"));
//        return applicationMapper.toDomain(jpa);
//    }
//
//    public List<Application> ReadApplicationsByJob(int jobId) {
//        return applicationJpaRepository.findByJobId(jobId).stream()
//                .map(applicationMapper::toDomain)
//                .collect(Collectors.toList());
//    }
//
//    public List<Application> ReadApplicationsByCandidate(int candidateId) {
//        return applicationJpaRepository.findByCandidateId(candidateId).stream()
//                .map(applicationMapper::toDomain)
//                .collect(Collectors.toList());
//    }
//
//    public List<Application> ReadAllApplications() {
//        return applicationJpaRepository.findAll().stream()
//                .map(applicationMapper::toDomain)
//                .collect(Collectors.toList());
//    }

    @Transactional
    public void UpdateApplicationStatus(int id, ApplicationStatusUpdateRequest request, Company requestCompany) throws BusinessException {
        ApplicationJPA targetApplicationJPA = applicationJpaRepository.findById(id).orElseThrow(() -> new BusinessException("bạn không có quyền để yêu cầu", 403));
        if (requestCompany.getId() != targetApplicationJPA.getJob().getCompany().getId()) throw new BusinessException("bạn không có quyền để chính sửa", 403);
        Application application = applicationMapper.toDomain(targetApplicationJPA);
        ApplicationHistory newHistory = application.setStatus(ApplicationStatus.valueOf(request.status()),request.note(),requestCompany.getUser());
        applicationJpaRepository.save(applicationMapper.toJPA(application,targetApplicationJPA.getCandidate(),targetApplicationJPA.getJob()));
        applicationHistoryJpaRepository.save(applicationHistoryMapper.toJpa(newHistory,requestCompany.getUser()));
    }

    @Transactional
    public void DeleteApplication(int id) {
        applicationJpaRepository.deleteById(id);
    }

    public List<ApplicationCandidatesGetResponse> getAppliedCandidate(int jobId, User user) throws BusinessException {
        int JobOwnerId = jobJpaRepositor.findById(jobId).orElseThrow(() -> new BusinessException("công việc này không tồn tại", 404)).getCompany().getUser().getUserId();
        if (user.getUserId()!=JobOwnerId) throw new BusinessException("bạn không có quyền", 403);
        return applicationJpaRepository.findByJobId(jobId).stream().map(applicationJPA -> new ApplicationCandidatesGetResponse(applicationMapper.toDomain(applicationJPA),candidateMapper.toDomain(applicationJPA.getCandidate()),bucketService.getDomain(),bucketService.generatePresignedUrl(applicationJPA.getCvUrl()))).toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationHistory> getApplicationHistory(int applicationId, User user) throws BusinessException {
        ApplicationJPA targetApplication = applicationJpaRepository.findById(applicationId).orElseThrow(() -> new BusinessException("đơn ứng tuyển không tồn tại", 404));
        if (user.getRole() == com.backend.Enums.UserRole.company) {
            CompanyJPA companyJPA = targetApplication.getJob().getCompany();
            if (companyJPA.getUser().getUserId() != user.getUserId()) throw new BusinessException("bạn không có quyền", 403);
        }
        return applicationHistoryJpaRepository.findAll().stream()
                .filter(h -> h.getApplication().getId() == applicationId)
                .sorted(Comparator.comparing(ApplicationStatusHistoryJPA::getChangedAt).reversed())
                .map(applicationHistoryMapper::toDomain)
                .toList();
    }
}