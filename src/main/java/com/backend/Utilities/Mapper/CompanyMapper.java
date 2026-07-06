package com.backend.Utilities.Mapper;

import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.User;
import com.backend.Entities.JPA.CompanyJPA;
import com.backend.Entities.JPA.UserJPA;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CompanyMapper {
    private final UserMapper userMapper;

    public CompanyJPA toJPA(Company domain) throws Exception {
        if (domain == null) throw new Exception("entity domain của company không được null");

        User domainUser = domain.getUser();

        CompanyJPA jpa = new CompanyJPA();

        if(domain.getId()!=0) jpa.setId(domain.getId());
        jpa.setUser(userMapper.toJPA(domainUser));
        jpa.setCompanyName(domain.getCompanyName());
        jpa.setTaxCode(domain.getTaxCode());
        jpa.setDescription(domain.getDescription());
        jpa.setLogoUrl(domain.getLogoUrl());
        jpa.setWebsite(domain.getWebsite());
        jpa.setAddress(domain.getAddress());
        jpa.setScale(domain.getScale());
        jpa.setStatus(domain.getCompanyStatus());
        jpa.setCreatedAt(domain.getCreatedAt());

        return jpa;
    }

    public Company toDomain(CompanyJPA companyJpa) throws Exception {
        if (companyJpa == null) throw new Exception("entity jpa của company không được null");

        Company domain = new Company();
        UserJPA userJPA = companyJpa.getUser();

        domain.setUserId(userJPA.getUserId());
        domain.setEmail(userJPA.getEmail());
        domain.setPassword(userJPA.getPassword());
        domain.setRole(userJPA.getRole());
        domain.setStatus(userJPA.getStatus());
        domain.setCreatedAt(userJPA.getCreatedAt());
        domain.setUpdatedAt(userJPA.getUpdatedAt());

        domain.setId(companyJpa.getId());
        domain.setCompanyName(companyJpa.getCompanyName());
        domain.setTaxCode(companyJpa.getTaxCode());
        domain.setDescription(companyJpa.getDescription());
        domain.setLogoUrl(companyJpa.getLogoUrl());
        domain.setWebsite(companyJpa.getWebsite());
        domain.setAddress(companyJpa.getAddress());
        domain.setScale(companyJpa.getScale());
        domain.setCompanyStatus(companyJpa.getStatus());
        domain.setCreatedAt(companyJpa.getCreatedAt());

        return domain;
    }

    public void mergeCompanyJPA(CompanyJPA jpa, Company domain) {
        if (domain.getCompanyName() != null) jpa.setCompanyName(domain.getCompanyName());
        if (domain.getTaxCode() != null) jpa.setTaxCode(domain.getTaxCode());
        if (domain.getDescription() != null) jpa.setDescription(domain.getDescription());
        if (domain.getLogoUrl() != null) jpa.setLogoUrl(domain.getLogoUrl());
        if (domain.getWebsite() != null) jpa.setWebsite(domain.getWebsite());
        if (domain.getAddress() != null) jpa.setAddress(domain.getAddress());
        if (domain.getScale() != null) jpa.setScale(domain.getScale());
        if (domain.getStatus() != null) jpa.setStatus(domain.getCompanyStatus());
    }
}
