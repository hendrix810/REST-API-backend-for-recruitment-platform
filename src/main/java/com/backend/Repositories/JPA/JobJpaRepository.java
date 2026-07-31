package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.CategoryJPA;
import com.backend.Entities.JPA.JobJPA;
import com.backend.Enums.JobStatus;
import com.backend.Enums.JobType;
import org.hibernate.annotations.Parameter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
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

    @Query("""
    SELECT job FROM JobJPA job
    JOIN FETCH job.company com
    JOIN FETCH job.category cat
    WHERE job.title LIKE CONCAT('%', :keyword, '%')
    OR job.description LIKE CONCAT('%', :keyword, '%')
    OR com.companyName LIKE CONCAT('%', :keyword, '%')
    AND job.status = active
""")
    List<JobJPA> findByKeyword(@Param("keyword") String keyword);

    @Query("""
    SELECT job FROM JobJPA job
    JOIN FETCH job.company com
    JOIN FETCH job.category cat
    WHERE cat.id = :categoryId AND job.status=active
""")
    List<JobJPA> findAllByCategoryIs(@Param("categoryId") Integer categoryId);

    List<JobJPA> findAllBySalaryMinAfterAndStatusIs(BigDecimal salaryMinAfter, JobStatus status);

    List<JobJPA> findAllByJobTypeIsAndStatus(JobType jobType, JobStatus status);

    List<JobJPA>  findAllByLocationContainingIgnoreCaseAndStatus(String location, JobStatus status);

    List<JobJPA> findAllByStatus(JobStatus status);
}
