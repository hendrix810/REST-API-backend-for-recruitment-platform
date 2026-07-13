package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.ApplicationJPA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationJpaRepository extends JpaRepository<ApplicationJPA, Integer> {
    @Query("""
    SELECT app from ApplicationJPA app
    JOIN FETCH app.candidate candidate
    JOIN FETCH app.job job
    WHERE app.job.id = :jobId
""")
    List<ApplicationJPA> findByJobId(@Param("jobId") int jobId);

    @Query("""
    SELECT app from ApplicationJPA app
    JOIN FETCH app.job job
    JOIN FETCH job.category category
    JOIN FETCH job.company company
    JOIN FETCH company.user companyUser
    WHERE app.candidate.id = :candidateId
""")
    List<ApplicationJPA> findByCandidateId(@Param("candidateId") int candidateId);
    boolean existsByJobIdAndCandidateId(int jobId, int candidateId);
}
