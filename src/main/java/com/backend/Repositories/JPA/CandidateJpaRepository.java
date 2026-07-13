package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.CandidateJPA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CandidateJpaRepository extends JpaRepository<CandidateJPA, Integer> {
    @Query("""
    SELECT candidate FROM CandidateJPA candidate
    JOIN FETCH candidate.user user
    WHERE user.userId=:userId
""")
    Optional<CandidateJPA> findByUser_UserId(@Param("userId") int userId);

    @Query("""
    SELECT candidate FROM CandidateJPA candidate
    JOIN FETCH candidate.user user
""")
    List<CandidateJPA> findAllWithUserEntity();
}
