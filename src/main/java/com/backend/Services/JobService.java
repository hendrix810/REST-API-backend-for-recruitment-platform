package com.backend.Services;

import com.backend.Entities.DTO.JobDetailed;
import com.backend.Entities.DTO.JobGetResponse;
import com.backend.Entities.DTO.JobPatchRequest;
import com.backend.Entities.DTO.JobPostRequest;
import com.backend.Entities.Domain.Category;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.Job;
import com.backend.Entities.Domain.User;
import com.backend.Entities.JPA.CategoryJPA;
import com.backend.Entities.JPA.JobJPA;
import com.backend.Enums.CompanyStatus;
import com.backend.Enums.JobStatus;
import com.backend.Enums.JobType;
import com.backend.Enums.UserRole;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.CategoryJpaRepository;
import com.backend.Repositories.JPA.CompanyJpaRepository;
import com.backend.Repositories.JPA.JobJpaRepository;
import com.backend.Utilities.Mapper.CategoryMapper;
import com.backend.Utilities.Mapper.CompanyMapper;
import com.backend.Utilities.Mapper.JobMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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
    private final CategoryMapper categoryMapper;
    private final CompanyMapper companyMapper;

    @Transactional
    public Job CreateJob(Company requestCompany, JobPostRequest newJobRequest) throws Exception {
        if(requestCompany.getCompanyStatus()== CompanyStatus.pending) throw new BusinessException("bạn chưa được duyệt");
        if(requestCompany.getCompanyStatus()== CompanyStatus.rejected) throw new BusinessException("bạn không có quyền để làm điều này");

        Job newJobDomain = new Job();
        if(newJobRequest.title()==null) throw new BusinessException("title của job không được trống");
        else newJobDomain.setTitle(newJobRequest.title());
        if(newJobRequest.description() == null) throw new BusinessException("mô tả của job không được để trống");
        else newJobDomain.setDescription(newJobRequest.description());

        if(newJobRequest.category_id()!=null&&newJobRequest.category_id()!=0){
            Category targetCategory = categoryMapper.toDomain(categoryJpaRepository.findById(newJobRequest.category_id()).orElseThrow(()-> new BusinessException("danh mục công việc không hợp lệ")));
            newJobDomain.setCategory(targetCategory);
        }

        newJobDomain.setRequirements(newJobRequest.requirements());
        newJobDomain.setBenefits(newJobRequest.benefits());
        newJobDomain.setSalaryMin(newJobRequest.salary_min());
        newJobDomain.setSalaryMax(newJobRequest.salary_max());

        if(newJobRequest.salary_negotiable()!=null) newJobDomain.setSalaryNegotiable(newJobRequest.salary_negotiable());
        else newJobDomain.setSalaryNegotiable(false);

        newJobDomain.setLocation(newJobRequest.location());

        try{
            if (newJobRequest.job_type()==null) newJobDomain.setType(JobType.full_time);
            else newJobDomain.setType(JobType.valueOf(newJobRequest.job_type().toLowerCase()));
        } catch (Exception e) {
            throw new BusinessException("loại công việc không hợp lệ");
        }

        newJobDomain.setExperienceLevel(newJobRequest.experience_level());

        if (newJobRequest.vacancies()==null||newJobRequest.vacancies()==0) newJobDomain.setVacanies(1);
        else newJobDomain.setVacanies(newJobRequest.vacancies());

        if (newJobRequest.deadline()!=null) newJobDomain.setDeadline(newJobRequest.deadline());

        if(newJobRequest.is_vip()==null) newJobDomain.setVip(false);
        else newJobDomain.setVip(newJobRequest.is_vip());
        //TODO:Thêm hàm check supscription

        if(newJobRequest.is_featured()==null) newJobDomain.setFeatured(false);
        else newJobDomain.setFeatured(newJobRequest.is_featured());

        newJobDomain.setStatus(JobStatus.active);
        return jobMapper.toDomain(jobJpaRepository.saveAndFlush(jobMapper.toJpa(newJobDomain,requestCompany)));
    }

    public JobDetailed ReadJob(int id) throws Exception {
        JobJPA jpa = jobJpaRepository.findById(id).orElseThrow(()-> new BusinessException("công việc không tồn tại"));
        try {
            jpa.setViews(jpa.getViews()+1);
            jobJpaRepository.save(jpa);
            return new JobDetailed(jobMapper.toDomain(jpa),companyMapper.toDomain(jpa.getCompany()));
        } catch (Exception e) {
            log.error("không thể truy xuất dữ liệu người dùng do {}",e.getMessage());
            throw new Exception();
        }
    }

    public List<JobDetailed> ReadJobsByCompany(int companyId) {
        return jobJpaRepository.findByCompanyId(companyId).stream().map(jobJPA -> new JobDetailed(jobMapper.toDomain(jobJPA),companyMapper.toDomain(jobJPA.getCompany()))).toList();
    }

    public List<Job> ReadAllJobs() {
        return jobJpaRepository.findAll().stream()
                .map(jobMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Transactional
    public JobDetailed UpdateJob(User user, int jobId, JobPatchRequest request) throws Exception {
        if (user.getRole()!= UserRole.company) throw new BusinessException("bạn không có quyền");
        JobJPA currJobJPA = jobJpaRepository.findById(jobId).orElseThrow(() -> new BusinessException("công việc này không tồn tại"));
        Job currJob = jobMapper.toDomain(currJobJPA);
        Company currCompany = companyMapper.toDomain(currJobJPA.getCompany());
        if (currCompany.getUserId()!= user.getUserId()) throw new BusinessException("bạn không sở hữu công việc này");

        if (request.isCategoryIdProvided()){
            Category newCategory = categoryMapper.toDomain(categoryJpaRepository.findById(request.getCategoryId()).orElseThrow(() -> new BusinessException("danh mục công việc bạn yêu cầu cập nhật không tồn tại")));
            currJob.setCategory(newCategory);
        }
        if (request.isTitleProvided()) currJob.setTitle(request.getTitle());
        if (request.isDescriptionProvided()) currJob.setDescription(request.getDescription());
        if (request.isRequirementsProvided()) currJob.setRequirements(request.getRequirements());
        if (request.isBenefitsProvided()) currJob.setBenefits(request.getBenefits());
        if (request.isSalaryMinProvided()) currJob.setSalaryMin(request.getSalaryMin());
        if (request.isSalaryMaxProvided()) currJob.setSalaryMax(request.getSalaryMax());
        if (request.isSalaryNegotiableProvided()) currJob.setSalaryNegotiable(request.getSalaryNegotiable());
        if (request.isLocationProvided()) currJob.setLocation(request.getLocation());
        if (request.isJobTypeProvided()) currJob.setType(request.getJobType());
        if (request.isExperienceLevelProvided()) currJob.setExperienceLevel(request.getExperienceLevel());
        if (request.isVacaniesProvided()) currJob.setVacanies(request.getVacanies());
        if (request.isDeadLineProvided()) currJob.setDeadline(request.getDeadLine());
        if (request.isStatusProvided()) currJob.setStatus(request.getStatus());

        jobJpaRepository.save(jobMapper.toJpa(currJob,currCompany));

        return new JobDetailed(currJob,currCompany);
    }

    @Transactional
    public void DeleteJob(int id,User user) throws Exception {
        JobJPA targetJobJPA = jobJpaRepository.findById(id).orElseThrow(()-> new BusinessException("công việc chưa tồn tại"));
        Job targetJob = jobMapper.toDomain(targetJobJPA);
        Company jobCompany = companyMapper.toDomain(targetJobJPA.getCompany());
        if ((
                user.getRole()==UserRole.company&&user.getUserId()!=jobCompany.getUserId())||
                user.getRole()==UserRole.candidate
        ) throw new BusinessException("bạn không có quyền");
        jobJpaRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<JobGetResponse> getFeaturedJobs(){
        return jobJpaRepository.findByIsFeaturedTrue().stream().map(jobJPA -> new JobGetResponse(jobMapper.toDomain(jobJPA),companyMapper.toDomain(jobJPA.getCompany()))).toList();
    }
}
