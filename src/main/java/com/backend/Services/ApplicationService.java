package com.backend.Services;

import com.backend.Entities.DTO.ApplicationCandidatesGetResponse;
import com.backend.Entities.DTO.ApplicationPostRequest;
import com.backend.Entities.DTO.PipelineStageCandidateCount;
import com.backend.Entities.Domain.*;
import com.backend.Entities.JPA.ApplicationJPA;
import com.backend.Entities.JPA.JobJPA;
import com.backend.Enums.ApplicationStatus;
import com.backend.Enums.JobStatus;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.ApplicationJpaRepository;
import com.backend.Repositories.JPA.CandidateJpaRepository;
import com.backend.Repositories.JPA.JobJpaRepository;
import com.backend.Utilities.Mapper.ApplicationMapper;
import com.backend.Utilities.Mapper.CandidateMapper;
import com.backend.Utilities.Mapper.JobMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        try {
            int jobId = request.getJobId();
            boolean candiateUpdate = false;
            Candidate candidate = request.getCandidate();

            JobJPA jobJPA = jobJpaRepositor.findById(jobId).orElseThrow(() -> new BusinessException("không có công việc này"));
            Job applyJob = jobMapper.toDomain(jobJPA);
            if (applyJob.getStatus() == JobStatus.closed) throw new BusinessException("công việc này đã đóng");
            if (applyJob.getStatus() == JobStatus.expired) throw new BusinessException("công việc này đã hết hạn");
            if (applicationJpaRepository.existsByJobIdAndCandidateId(jobId, candidate.getId())) {
                throw new BusinessException("bạn đã ứng tuyển công việc này");
            }

            Application newApplicaiton = new Application();

            newApplicaiton.setJobId(applyJob.getId());
            newApplicaiton.setCandidateId(candidate.getId());

            String cvUrl;
            if (request.getFile()==null||request.getFile().isEmpty()) {
                if (candidate.getCvUrl() == null || candidate.getCvUrl().isBlank()) throw new BusinessException("không có cv để ứng tuyển công việc");
                else cvUrl = bucketService.copyCandidateCvToJobFolder(candidate.getCvUrl(),applyJob.getId());
            } else {
                if (candidate.getCvUrl() == null || candidate.getCvUrl().isBlank()) {
                    cvUrl = bucketService.uploadCv(request.getFile(), candidate);
                    candidate.setCvUrl(cvUrl);
                    cvUrl = bucketService.uploadCv(request.getFile(),candidate,applyJob.getId());
                    candiateUpdate = true;
                }
                else cvUrl = bucketService.uploadCv(request.getFile(),candidate,applyJob.getId());
            }
            newApplicaiton.setCvUrl(cvUrl);

            if (request.getCoverLetter() != null && !request.getCoverLetter().isBlank())
                newApplicaiton.setCoverLetter(request.getCoverLetter());

            newApplicaiton.setStatus(ApplicationStatus.pending);

            if (candiateUpdate) {
                candidateJpaRepository.saveAndFlush(candidateMapper.toJPA(candidate));
            }

            ApplicationJPA jpa = applicationMapper.toJPA(newApplicaiton, candidateMapper.toJPA(candidate), jobJPA);
            jpa = applicationJpaRepository.save(jpa);

            return applicationMapper.toDomain(jpa);
        } catch (BusinessException e) {
            log.error("Yêu cầu ứng tuyển của {} không thành công do {}", request.getCandidate().getEmail(), e.getMessage());
            throw new BusinessException(e.getMessage());
        } catch (Exception e) {
            StackTraceElement origin = e.getStackTrace()[0];
            log.error("Yêu cầu ứng tuyển của {} không thành công do {}. Source location: {}.{}.{}", request.getCandidate().getEmail(), e.getMessage(), origin.getClassName(), origin.getMethodName(), origin.getLineNumber());
            throw new Exception(e);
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
    public void UpdateApplicationStatus(int id, ApplicationStatus status, Company requestCompany) throws BusinessException {
        ApplicationJPA targetApplicationJPA = applicationJpaRepository.findById(id).orElseThrow(() -> new BusinessException("bạn không có quyền để yêu cầu"));
        if (requestCompany.getId() != targetApplicationJPA.getJob().getCompany().getId()) throw new BusinessException("bạn không có quyền để chính sửa");
        targetApplicationJPA.setStatus(status);
        applicationJpaRepository.save(targetApplicationJPA);
    }

    @Transactional
    public void DeleteApplication(int id) {
        applicationJpaRepository.deleteById(id);
    }

    public List<ApplicationCandidatesGetResponse> getAppliedCandidate(int jobId, User user) throws BusinessException {
        int JobOwnerId = jobJpaRepositor.findById(jobId).orElseThrow(()->new BusinessException("công việc này không tồn tại")).getCompany().getUser().getUserId();
        if (user.getUserId()!=JobOwnerId) throw new BusinessException("bạn không có quyền");
        return applicationJpaRepository.findByJobId(jobId).stream().map(applicationJPA -> new ApplicationCandidatesGetResponse(applicationMapper.toDomain(applicationJPA),candidateMapper.toDomain(applicationJPA.getCandidate()),bucketService.getDomain())).toList();
    }
}
