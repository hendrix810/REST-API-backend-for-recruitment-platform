package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.CompanyJPA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompanyJpaRepository extends JpaRepository<CompanyJPA, Integer> {
    Optional<CompanyJPA> findByUser_UserId(int userId);
}
