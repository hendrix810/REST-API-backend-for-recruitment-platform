package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.CompanySubscriptionJPA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Arrays;
import java.util.List;

public interface CompanySubscriptionJpaRepository extends JpaRepository<CompanySubscriptionJPA, Integer> {
    @Query("""
    SELECT subscription FROM CompanySubscriptionJPA subscription
    JOIN FETCH subscription.company company
    JOIN FETCH subscription.packageField package
    WHERE company.id = :companyID
""")
    List<CompanySubscriptionJPA> findSubscriptionsByCompanyID(@Param("companyID") Integer companyId);

    List<CompanySubscriptionJPA> findAllByCompany_Id(Integer companyId);
}
