package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.SavedJobJPA;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.ArrayList;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavedJobJpaRepository extends JpaRepository<SavedJobJPA, Integer> {


    List<SavedJobJPA> findByCandidateId(int candidateId);
    Optional<SavedJobJPA> findByCandidateIdAndJobId(int candidateId, int jobId);
    boolean existsByCandidateIdAndJobId(int candidateId, int jobId);
    long deleteByCandidateIdAndJobId(int candidateId, int jobId);

    @Query("""
    SELECT sj FROM SavedJobJPA sj
    JOIN FETCH sj.job j
    JOIN FETCH j.company jc
    JOIN FETCH j.category jca
    WHERE sj.candidate.id = :id
""")
    ArrayList<SavedJobJPA> getDetailedByCandidate_Id(@Param("id") int candidateId);
}
