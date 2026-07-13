package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.JobJPA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobJpaRepository extends JpaRepository<JobJPA, Integer> {
    List<JobJPA> findByCompanyId(int companyId);

    @Query("""
    SELECT job FROM JobJPA job
    JOIN FETCH job.category cat
    JOIN FETCH job.company com
""")
    List<JobJPA> getAllWithCompanyCategory();

    @Query("""
    SELECT job FROM JobJPA job
    JOIN FETCH job.company com
    JOIN FETCH com.user comUser
    JOIN FETCH job.category cat
    WHERE job.isFeatured = true
""")
    List<JobJPA> findByIsFeaturedTrue();
}
