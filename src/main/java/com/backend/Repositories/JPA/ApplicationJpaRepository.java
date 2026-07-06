package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.ApplicationJPA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationJpaRepository extends JpaRepository<ApplicationJPA, Integer> {
    List<ApplicationJPA> findByJobId(int jobId);
    List<ApplicationJPA> findByCandidateId(int candidateId);
    boolean existsByJobIdAndCandidateId(int jobId, int candidateId);
}
