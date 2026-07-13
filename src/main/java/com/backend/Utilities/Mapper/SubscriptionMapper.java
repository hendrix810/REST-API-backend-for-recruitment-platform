package com.backend.Utilities.Mapper;

import com.backend.Entities.Domain.Payment;
import com.backend.Entities.Domain.Subscription;
import com.backend.Entities.JPA.CompanyJPA;
import com.backend.Entities.JPA.CompanySubscriptionJPA;
import com.backend.Entities.JPA.PackageJPA;
import com.backend.Entities.JPA.PaymentJPA;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubscriptionMapper {
    private final CompanyMapper companyMapper;
    private final PackageMapper packageMapper;
    private final PaymentMapper paymentMapper;

    public CompanySubscriptionJPA toJPA(Subscription domain, Payment payment) {
        CompanySubscriptionJPA jpa = new CompanySubscriptionJPA();

        if (domain.getId() != 0) jpa.setId(domain.getId());
        jpa.setCompany(companyMapper.toJPA(domain.getCompany()));
        jpa.setPackageField(packageMapper.toJPA(domain.getRequestPackage()));
        jpa.setPayment(paymentMapper.toJPA(payment));
        jpa.setStartedAt(domain.getStartedAt());
        jpa.setExpiresAt(domain.getExpiresAt());
        jpa.setJobPostsUsed(domain.getJobPostsUsed());
        jpa.setVipPostsUsed(domain.getVipPostsUsed());
        jpa.setCvViewsUsed(domain.getCvViewsUsed());
        jpa.setStatus(domain.getStatus());

        return jpa;
    }

    public Subscription toDomain(CompanySubscriptionJPA jpa) {
        if (jpa == null) throw new RuntimeException("jpa của subscription không được null");

        Subscription domain = new Subscription();

        domain.setId(jpa.getId());
        domain.setCompany(companyMapper.toDomain(jpa.getCompany()));
        domain.setRequestPackage(packageMapper.toDomain(jpa.getPackageField()));
        domain.setPaymentId(jpa.getPayment().getId());
        domain.setStartedAt(jpa.getStartedAt());
        domain.setExpiresAt(jpa.getExpiresAt());
        domain.setJobPostsUsed(jpa.getJobPostsUsed());
        domain.setVipPostsUsed(jpa.getVipPostsUsed());
        domain.setCvViewsUsed(jpa.getCvViewsUsed());
        domain.setStatus(jpa.getStatus());

        return domain;
    }
}
