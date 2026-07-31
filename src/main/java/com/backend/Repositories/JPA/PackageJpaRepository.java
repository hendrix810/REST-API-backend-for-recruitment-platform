package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.PackageJPA;
import org.springframework.data.jpa.repository.support.JpaRepositoryImplementation;

import java.math.BigDecimal;

public interface PackageJpaRepository extends JpaRepositoryImplementation<PackageJPA, Integer> {
    PackageJPA findByPrice(BigDecimal price);
}
