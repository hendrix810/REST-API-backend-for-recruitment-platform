package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.PaymentJPA;
import com.backend.Enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PaymentJpaRepository extends JpaRepository<PaymentJPA, Integer> {
    @Query("""
    SELECT payment FROM PaymentJPA payment
    JOIN FETCH payment.company company
    JOIN FETCH payment.packageField package
""")
    List<PaymentJPA> findAllIncludeCompanyNPackage();

    @Query("""
    SELECT payment FROM PaymentJPA payment
    JOIN FETCH payment.company company
    JOIN FETCH payment.packageField package
    WHERE payment.status=:status
""")
    List<PaymentJPA> findAllByStatusIncludeCompanyNPackage(@Param("status") PaymentStatus status);

    @Query("""
    SELECT payment FROM PaymentJPA payment
    JOIN FETCH payment.company company
    JOIN FETCH payment.packageField package
    WHERE payment.id=:paymentId
""")
    Optional<PaymentJPA> findByIdIncludeCompanyNPackage(@Param("paymentId") Integer paymentId);

    @Query("""
    SELECT payment FROM PaymentJPA payment
    JOIN FETCH payment.company company
    JOIN FETCH payment.packageField package
    WHERE company.id=:companyId
""")
    List<PaymentJPA> findBy_CompanyID(@Param("companyId") int companyId);
}
