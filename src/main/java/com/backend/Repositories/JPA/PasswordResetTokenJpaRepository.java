package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.PasswordResetTokenJPA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PasswordResetTokenJpaRepository extends JpaRepository<PasswordResetTokenJPA,Integer> {
    Optional<PasswordResetTokenJPA> findByTokenHash(String tokenHash);

    @Query("SELECT t FROM PasswordResetTokenJPA t WHERE t.user.userId = :userId AND t.usedAt IS NULL AND t.expiresAt > CURRENT_TIMESTAMP ORDER BY t.createdAt DESC")
    Optional<PasswordResetTokenJPA> findValidByUserId(@Param("userId") int userId);
}
