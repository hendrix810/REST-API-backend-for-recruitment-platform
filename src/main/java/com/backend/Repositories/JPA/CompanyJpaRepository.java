package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.CompanyJPA;
import com.backend.Enums.CompanyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyJpaRepository extends JpaRepository<CompanyJPA, Integer> {
    @Query("""
    SELECT company FROM CompanyJPA company
    JOIN FETCH company.user user
    WHERE user.userId=:userId
""")
    Optional<CompanyJPA> findByUser_UserId(@Param("userId") int userId);

    @Query("""
    SELECT company FROM CompanyJPA company
    JOIN FETCH company.user user
""")
    List<CompanyJPA> findAllWithUser();

    @Query("""
    SELECT company FROM CompanyJPA company
    JOIN FETCH company.user user
    WHERE company.status=:status
""")
    List<CompanyJPA> findAllByStatus(@Param("status") CompanyStatus status);
}
