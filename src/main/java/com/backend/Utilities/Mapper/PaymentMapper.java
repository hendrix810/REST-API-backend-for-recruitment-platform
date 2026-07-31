package com.backend.Utilities.Mapper;

import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.Payment;
import com.backend.Entities.JPA.PaymentJPA;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@RequiredArgsConstructor
@Component
public class PaymentMapper {
    private final CompanyMapper companyMapper;
    private final PackageMapper packageMapper;

    public Payment toDomain(PaymentJPA jpa) {
        Payment domain = new Payment();
        domain.setId(jpa.getId());
        domain.setPaymentCompany(companyMapper.toDomain(jpa.getCompany()));
        domain.setPaymentPackage(packageMapper.toDomain(jpa.getPackageField()));
        domain.setAmount(jpa.getAmount());
        domain.setStatus(jpa.getStatus());
        domain.setMethod(jpa.getPaymentMethod());
        domain.setTransactionCode(jpa.getTransactionCode());
        domain.setNote(jpa.getNote());
        domain.setPaidAt(jpa.getPaidAt());
        domain.setCreatedAt(jpa.getCreatedAt());
        domain.setExpiresAt(jpa.getExpiresAt());
        domain.setTermsAcceptedAt(jpa.getTermsAcceptedAt());
        domain.setTermsVersion(jpa.getTermsVersion());
        domain.setPrivacyVersion(jpa.getPrivacyVersion());
        domain.setAcceptedIp(jpa.getAcceptedIp());
        domain.setAcceptedUserAgent(jpa.getAcceptedUserAgent());

        return domain;
    }

    public PaymentJPA toJPA(Payment domain){
        PaymentJPA jpa = new PaymentJPA();
        if (domain.getId()!=0) jpa.setId(domain.getId());
        jpa.setCompany(companyMapper.toJPA(domain.getPaymentCompany()));
        jpa.setPackageField(packageMapper.toJPA(domain.getPaymentPackage()));
        if (domain.getAmount()!=null) jpa.setAmount(domain.getAmount());
        jpa.setStatus(domain.getStatus());
        jpa.setPaymentMethod(domain.getMethod());
        jpa.setTransactionCode(domain.getTransactionCode());
        jpa.setNote(domain.getNote());
        if(domain.getPaidAt()!=null) jpa.setPaidAt(domain.getPaidAt());
        if(domain.getCreatedAt()!=null) jpa.setCreatedAt(domain.getCreatedAt());
        jpa.setExpiresAt(domain.getExpiresAt());
        jpa.setTermsAcceptedAt(domain.getTermsAcceptedAt());
        jpa.setTermsVersion(domain.getTermsVersion());
        jpa.setPrivacyVersion(domain.getPrivacyVersion());
        jpa.setAcceptedIp(domain.getAcceptedIp());
        jpa.setAcceptedUserAgent(domain.getAcceptedUserAgent());

        return jpa;
    }
}
