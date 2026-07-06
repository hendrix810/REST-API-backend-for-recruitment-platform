package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.CategoryJPA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryJpaRepository extends JpaRepository<CategoryJPA, Integer> {
    Optional<CategoryJPA> findBySlug(String slug);
}
