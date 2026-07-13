package com.backend.Utilities.Mapper;

import com.backend.Entities.Domain.Category;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.Job;
import com.backend.Entities.JPA.CategoryJPA;
import com.backend.Entities.JPA.JobJPA;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JobMapper {

    private final CompanyMapper companyMapper;
    private final CategoryMapper categoryMapper;

    public JobJPA toJpa(Job domain, Company company) throws Exception {
        if (domain == null) throw new RuntimeException("domain của job không được null");
        if (company == null) throw new RuntimeException("domain của company không được null");

        JobJPA jpa = new JobJPA();
        if (domain.getId()!=null&&domain.getId()!=0)jpa.setId(domain.getId());
        jpa.setCompany(companyMapper.toJPA(company));
        if (domain.getCategory()!=null)jpa.setCategory(categoryMapper.toJPA(domain.getCategory()));
        jpa.setTitle(domain.getTitle());
        jpa.setDescription(domain.getDescription());
        jpa.setRequirements(domain.getRequirements());
        jpa.setBenefits(domain.getBenefits());
        jpa.setSalaryMin(domain.getSalaryMin());
        jpa.setSalaryMax(domain.getSalaryMax());
        jpa.setSalaryNegotiable(domain.isSalaryNegotiable());
        jpa.setLocation(domain.getLocation());
        jpa.setJobType(domain.getType());
        jpa.setExperienceLevel(domain.getExperienceLevel());
        jpa.setVacancies(domain.getVacanies());
        jpa.setDeadline(domain.getDeadline());
        jpa.setStatus(domain.getStatus());
        jpa.setViews(domain.getViews());
        jpa.setCreatedAt(domain.getCreatedAt());
        jpa.setUpdatedAt(domain.getUpdatedAt());
        jpa.setIsVip(domain.isVip());
        jpa.setIsFeatured(domain.isFeatured());
        return jpa;
    }

    public Job toDomain(JobJPA jpa) throws RuntimeException {
        if (jpa == null) throw new RuntimeException("jpa của job không được null");

        Job domain = new Job();

        domain.setId(jpa.getId());
        domain.setCompany_id(jpa.getCompany().getId());
        if(jpa.getCategory()!=null) domain.setCategory(categoryMapper.toDomain(jpa.getCategory()));
        domain.setTitle(jpa.getTitle());
        domain.setDescription(jpa.getDescription());
        domain.setRequirements(jpa.getRequirements());
        domain.setBenefits(jpa.getBenefits());
        domain.setSalaryMin(jpa.getSalaryMin());
        domain.setSalaryMax(jpa.getSalaryMax());
        domain.setSalaryNegotiable(jpa.getSalaryNegotiable());
        domain.setLocation(jpa.getLocation());
        domain.setType(jpa.getJobType());
        domain.setExperienceLevel(jpa.getExperienceLevel());
        domain.setVacanies(jpa.getVacancies());
        domain.setDeadline(jpa.getDeadline());
        domain.setStatus(jpa.getStatus());
        domain.setViews(jpa.getViews());
        domain.setCreatedAt(jpa.getCreatedAt());
        domain.setUpdatedAt(jpa.getUpdatedAt());
        domain.setVip(jpa.getIsVip());
        domain.setFeatured(jpa.getIsFeatured());

        return domain;
    }
}
