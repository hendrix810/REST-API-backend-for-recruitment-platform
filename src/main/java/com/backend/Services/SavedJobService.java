package com.backend.Services;

import com.backend.Entities.JPA.CandidateJPA;
import com.backend.Entities.JPA.JobJPA;
import com.backend.Entities.JPA.SavedJobJPA;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.CandidateJpaRepository;
import com.backend.Repositories.JPA.JobJpaRepository;
import com.backend.Repositories.JPA.SavedJobJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.repository.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SavedJobService {
    private final SavedJobJpaRepository savedJobJPARepository;
    private final CandidateJpaRepository candidateJpaRepository;
    private final JobJpaRepository jobJPARepository;


    @Transactional
    public SavedJobJPA CreateSavedJob(int candidateId, int jobId) throws Exception {
        if (savedJobJPARepository.existsByCandidateIdAndJobId(candidateId, jobId)) {
            throw new RuntimeException("Job already saved");
        }
        SavedJobJPA savedJob = new SavedJobJPA();
        CandidateJPA canJpa = candidateJpaRepository.findById(candidateId).orElseThrow(); new BusinessException("tài khoản không tồn tại");
        JobJPA jobJpa = jobJPARepository.findById(jobId).orElseThrow(); new BusinessException("công việc ứng tuyển không tồn tại");
        savedJob.setCandidate(canJpa);
        savedJob.setJob(jobJpa);
        return savedJobJPARepository.save(savedJob);
    }

    public SavedJobJPA ReadSavedJob(int id) {
        return savedJobJPARepository.findById(id).orElse(null);
    }

    public List<SavedJobJPA> ReadSavedJobsByCandidate(int candidateId) {
        return savedJobJPARepository.findByCandidateId(candidateId);
    }

    @Transactional
    public void DeleteSavedJob(int id) {
        savedJobJPARepository.deleteById(id);
    }

    @Transactional
    public void DeleteSavedJobByCandidateAndJob(int candidateId, int jobId) {
        savedJobJPARepository.deleteByCandidateIdAndJobId(candidateId, jobId);
    }

    public boolean IsSaved(int candidateId, int jobId) {
        return savedJobJPARepository.existsByCandidateIdAndJobId(candidateId, jobId);
    }
}