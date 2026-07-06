package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.SavedJobJPA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavedJobJpaRepository extends JpaRepository<SavedJobJPA, Integer> {
    List<SavedJobJPA> findByCandidateId(int candidateId);
    Optional<SavedJobJPA> findByCandidateIdAndJobId(int candidateId, int jobId);
    boolean existsByCandidateIdAndJobId(int candidateId, int jobId);
    void deleteByCandidateIdAndJobId(int candidateId, int jobId);
}
