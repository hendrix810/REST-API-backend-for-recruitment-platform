package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.PackageJPA;
import org.springframework.data.jpa.repository.support.JpaRepositoryImplementation;

public interface PackageJpaRepository extends JpaRepositoryImplementation<PackageJPA, Integer> {
}
