package com.backend.Services;

import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.Job;
import com.backend.Entities.JPA.CategoryJPA;
import com.backend.Entities.JPA.JobJPA;
import com.backend.Enums.JobStatus;
import com.backend.Enums.JobType;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.CategoryJpaRepository;
import com.backend.Repositories.JPA.CompanyJpaRepository;
import com.backend.Repositories.JPA.JobJpaRepository;
import com.backend.Utilities.Mapper.CompanyMapper;
import com.backend.Utilities.Mapper.JobMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class JobService {
    private final JobJpaRepository jobJpaRepository;
    private final CategoryJpaRepository categoryJpaRepository;
    private final CompanyJpaRepository companyJpaRepository;
    private final JobMapper jobMapper;
    private final CompanyMapper companyMapper;

    @Transactional
    public Job CreateJob(int companyId, int categoryId, String title, String description,
                         String requirements, String benefits, int salaryMin, int salaryMax,
                         boolean salaryNegotiable, String location, JobType type,
                         String experienceLevel, int vacancies, LocalDate deadline, boolean isVip) throws Exception {
        CategoryJPA categoryJpa = categoryJpaRepository.findById(categoryId).orElse(null);

        Job domain = new Job();
        domain.setCompany_id(companyId);
        domain.setTitle(title);
        domain.setDescription(description);
        domain.setRequirements(requirements);
        domain.setBenefits(benefits);
        domain.setSalaryMin(salaryMin);
        domain.setSalaryMax(salaryMax);
        domain.setSalaryNegotiable(salaryNegotiable ? 1 : 0);
        domain.setLocation(location);
        domain.setType(type);
        domain.setExperienceLevel(experienceLevel);
        domain.setVacanies(vacancies);
        domain.setDeadline(deadline);
        domain.setStatus(JobStatus.active);
        domain.setVip(isVip);
        domain.setFeatured(false);
        domain.setViews(0);

        Company jobCompany = null;
        JobJPA jpa = null;
        try {
            jobCompany = companyMapper.toDomain(companyJpaRepository.findById(domain.getCompany_id()).orElseThrow(Exception::new));
            jpa = jobMapper.toJpa(domain, jobCompany);
            jpa = jobJpaRepository.save(jpa);
            return domain;
        } catch (Exception e) {
            log.error("không thể tạo công việc mới do {}",e.getMessage());
            throw new Exception();
        }
    }

    public Job ReadJob(int id) throws Exception {
        JobJPA jpa = jobJpaRepository.findById(id).orElse(null);
        try {
            return jobMapper.toDomain(jpa);
        } catch (Exception e) {
            log.error("không thể truy xuất dữ liệu người dùng do {}",e.getMessage());
            throw new Exception();
        }
    }

    public List<Job> ReadJobsByCompany(int companyId) {
        return jobJpaRepository.findByCompanyId(companyId).stream()
                .map(jobMapper::toDomain)
                .collect(Collectors.toList());
    }

    public List<Job> ReadAllJobs() {
        return jobJpaRepository.findAll().stream()
                .map(jobMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Transactional
    public Job UpdateJob(int id, int categoryId, String title, String description,
                         String requirements, String benefits, int salaryMin, int salaryMax,
                         boolean salaryNegotiable, String location, JobType type,
                         String experienceLevel, int vacancies, LocalDate deadline, boolean isVip) {
        JobJPA jpa = jobJpaRepository.findById(id).orElse(null);
        if (jpa == null) return null;

        CategoryJPA categoryJpa = categoryJpaRepository.findById(categoryId).orElse(null);

        Job domain = new Job();
        domain.setTitle(title);
        domain.setDescription(description);
        domain.setRequirements(requirements);
        domain.setBenefits(benefits);
        domain.setSalaryMin(salaryMin);
        domain.setSalaryMax(salaryMax);
        domain.setSalaryNegotiable(salaryNegotiable ? 1 : 0);
        domain.setLocation(location);
        domain.setType(type);
        domain.setExperienceLevel(experienceLevel);
        domain.setVacanies(vacancies);
        domain.setDeadline(deadline);
        domain.setVip(isVip);

        jpa.setCategory(categoryJpa);
        jpa.setTitle(title);
        jpa.setDescription(description);
        jpa.setRequirements(requirements);
        jpa.setBenefits(benefits);
        jpa.setSalaryMin(salaryMin);
        jpa.setSalaryMax(salaryMax);
        jpa.setSalaryNegotiable(salaryNegotiable);
        jpa.setLocation(location);
        jpa.setJobType(type);
        jpa.setExperienceLevel(experienceLevel);
        jpa.setVacancies(vacancies);
        jpa.setDeadline(deadline);
        jpa.setIsVip(isVip);

        jpa = jobJpaRepository.save(jpa);
        return jobMapper.toDomain(jpa);
    }

    @Transactional
    public void DeleteJob(int id) {
        jobJpaRepository.deleteById(id);
    }
}
