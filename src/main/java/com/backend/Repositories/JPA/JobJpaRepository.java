package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.JobJPA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobJpaRepository extends JpaRepository<JobJPA, Integer> {
    List<JobJPA> findByCompanyId(int companyId);
    List<JobJPA> findByIsFeaturedTrue();
}
