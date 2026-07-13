package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.PaymentJPA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PaymentJpaRepository extends JpaRepository<PaymentJPA, Integer> {
    @Query("""
    SELECT payment FROM PaymentJPA payment
    JOIN FETCH payment.company company
    JOIN FETCH payment.packageField package
""")
    List<PaymentJPA> findAllIncludeCompanyNPackage();
}
