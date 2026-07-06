package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.CandidateJPA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CandidateJpaRepository extends JpaRepository<CandidateJPA, Integer> {
    Optional<CandidateJPA> findByUser_UserId(int userId);
}
