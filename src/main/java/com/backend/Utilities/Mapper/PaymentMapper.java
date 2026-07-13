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

    public Payment toDomain(PaymentJPA jpa){
        return new Payment(
                jpa.getId(),
                companyMapper.toDomain(jpa.getCompany()),
                packageMapper.toDomain(jpa.getPackageField()),
                jpa.getAmount(),
                jpa.getStatus(),
                jpa.getPaymentMethod(),
                jpa.getTransactionCode(),
                jpa.getNote(),
                jpa.getPaidAt(),
                jpa.getCreatedAt()
        );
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

        System.out.println(jpa.getId());

        return jpa;
    }
}
