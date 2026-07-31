package com.backend.Services;

import com.backend.Entities.DTO.JobController.GetJobsRequest;
import com.backend.Entities.DTO.JobController.GetJobsResponse;
import com.backend.Entities.DTO.JobDetailed;
import com.backend.Entities.DTO.JobGetResponse;
import com.backend.Entities.DTO.JobPatchRequest;
import com.backend.Entities.DTO.JobPostRequest;
import com.backend.Entities.Domain.*;
import com.backend.Entities.JPA.CategoryJPA;
import com.backend.Entities.JPA.CompanySubscriptionJPA;
import com.backend.Entities.JPA.JobJPA;
import com.backend.Enums.*;
import com.backend.Exceptions.BusinessException;
import com.backend.Exceptions.CompanyService.NotApproved;
import com.backend.Exceptions.CompanyService.Rejected;
import com.backend.Exceptions.JobController.DescriptionRequired;
import com.backend.Exceptions.JobController.InvalidCategory;
import com.backend.Exceptions.JobController.InvalidJobType;
import com.backend.Exceptions.JobController.JobNotFound;
import com.backend.Exceptions.JobController.NotJobOwner;
import com.backend.Exceptions.JobController.TitleRequired;
import com.backend.Repositories.JPA.CategoryJpaRepository;
import com.backend.Repositories.JPA.CompanyJpaRepository;
import com.backend.Repositories.JPA.CompanySubscriptionJpaRepository;
import com.backend.Repositories.JPA.JobJpaRepository;
import com.backend.Utilities.Mapper.CategoryMapper;
import com.backend.Utilities.Mapper.CompanyMapper;
import com.backend.Utilities.Mapper.JobMapper;
import com.backend.Utilities.Mapper.SubscriptionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class JobService {
    private final JobJpaRepository jobJpaRepository;
    private final CategoryJpaRepository categoryJpaRepository;
    private final CompanyJpaRepository companyJpaRepository;
    private final CompanySubscriptionJpaRepository companySubscriptionJpaRepository;
    private final PaymentsService paymentsService;
    private final JobMapper jobMapper;
    private final CategoryMapper categoryMapper;
    private final CompanyMapper companyMapper;
    private final BucketService bucketService;
    private final SubscriptionMapper subscriptionMapper;

    @Transactional
    public Job CreateJob(Company requestCompany, JobPostRequest newJobRequest) throws BusinessException, Exception {
        if(requestCompany.getCompanyStatus()== CompanyStatus.pending) throw new NotApproved();
        if(requestCompany.getCompanyStatus()== CompanyStatus.rejected) throw new Rejected();

        Subscription companyCurrentSubscription = paymentsService.getCompanySubscription(requestCompany.getUser());
        if (companyCurrentSubscription==null) throw new BusinessException("bạn đang không đăng ký bất cứ gói nào");
        if (companyCurrentSubscription.getStatus()== SubscriptionStatus.active) throw new BusinessException("gói đăng ký của bạn đã hết hạn");
        if (companyCurrentSubscription.getJobPostsUsed()==companyCurrentSubscription.getRequestPackage().getMaxJobPosts()) throw new BusinessException("bạn đã sử dụng hết lượt đăng bài của gói");
        Job newJobDomain = new Job();
        if(newJobRequest.title()==null) throw new TitleRequired();
        else newJobDomain.setTitle(newJobRequest.title());
        if(newJobRequest.description() == null) throw new DescriptionRequired();
        else newJobDomain.setDescription(newJobRequest.description());

        if(newJobRequest.category_id()!=null&&newJobRequest.category_id()!=0){
            Category targetCategory = categoryMapper.toDomain(categoryJpaRepository.findById(newJobRequest.category_id()).orElseThrow(InvalidCategory::new));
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
            throw new InvalidJobType();
        }

        newJobDomain.setExperienceLevel(newJobRequest.experience_level());

        if (newJobRequest.vacancies()==null||newJobRequest.vacancies()==0) newJobDomain.setVacanies(1);
        else newJobDomain.setVacanies(newJobRequest.vacancies());

        if (newJobRequest.deadline()!=null) newJobDomain.setDeadline(newJobRequest.deadline());

        if(newJobRequest.is_vip()==null) newJobDomain.setVip(false);
        else newJobDomain.setVip(newJobRequest.is_vip());

        if(newJobRequest.is_featured()==null) newJobDomain.setFeatured(false);
        else newJobDomain.setFeatured(newJobRequest.is_featured());

        newJobDomain.setStatus(JobStatus.active);
        return jobMapper.toDomain(jobJpaRepository.saveAndFlush(jobMapper.toJpa(newJobDomain,requestCompany)));
    }

    public JobDetailed ReadJob(int id) throws JobNotFound, BusinessException {
        JobJPA jpa = jobJpaRepository.findById(id).orElseThrow(JobNotFound::new);
        jpa.setViews(jpa.getViews()+1);
        jobJpaRepository.save(jpa);
        return new JobDetailed(jobMapper.toDomain(jpa),companyMapper.toDomain(jpa.getCompany()));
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
    public JobDetailed UpdateJob(User user, int jobId, JobPatchRequest request) throws BusinessException, JobNotFound, NotJobOwner, InvalidCategory, Exception {
        if (user.getRole()!= UserRole.company) throw new BusinessException("bạn không có quyền", 403);
        JobJPA currJobJPA = jobJpaRepository.findById(jobId).orElseThrow(JobNotFound::new);
        Job currJob = jobMapper.toDomain(currJobJPA);
        Company currCompany = companyMapper.toDomain(currJobJPA.getCompany());
        if (currCompany.getUserId()!= user.getUserId()) throw new NotJobOwner();

        if (request.isCategoryIdProvided()){
            Category newCategory = categoryMapper.toDomain(categoryJpaRepository.findById(request.getCategoryId()).orElseThrow(InvalidCategory::new));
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
    public void DeleteJob(int id,User user) throws BusinessException, JobNotFound, NotJobOwner {
        JobJPA targetJobJPA = jobJpaRepository.findById(id).orElseThrow(JobNotFound::new);
        Job targetJob = jobMapper.toDomain(targetJobJPA);
        Company jobCompany = companyMapper.toDomain(targetJobJPA.getCompany());
        if ((
                user.getRole()==UserRole.company&&user.getUserId()!=jobCompany.getUserId())||
                user.getRole()==UserRole.candidate
        ) throw new BusinessException("bạn không có quyền", 403);
        jobJpaRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<JobGetResponse> getFeaturedJobs(){
        String domain = bucketService.getDomain();
        return jobJpaRepository.findByIsFeaturedTrue().stream().map(jobJPA -> new JobGetResponse(jobMapper.toDomain(jobJPA),companyMapper.toDomain(jobJPA.getCompany()), domain)).toList();
    }

    public Map<String, Object> checkJobAvailability(int jobId) {
        java.util.Optional<JobJPA> jobJpaOpt = jobJpaRepository.findById(jobId);
        if (jobJpaOpt.isEmpty()) return Map.of("exists", false, "active", false);
        JobJPA jobJpa = jobJpaOpt.get();
        boolean active = jobJpa.getStatus() == JobStatus.active;
        return Map.of("exists", true, "active", active, "status", jobJpa.getStatus().toString());
    }

    public GetJobsResponse getAllJobs(GetJobsRequest request){
        String domain = bucketService.getDomain();
        int total;
        int page;
        int limit;
        int total_page;

        if (!request.isLimitProvided()) limit = 10;
        else limit = request.getLimit();

        if (!request.isPageProvided()) page = 1;
        else page = request.getPage();

        LinkedHashMap<Job,Company> requestJobs = null;

        if (request.isKeywordProvided()){
            requestJobs = new LinkedHashMap<>();
            for (JobJPA jpa: jobJpaRepository.findByKeyword(request.getKeyword())){
                requestJobs.put(jobMapper.toDomain(jpa), companyMapper.toDomain(jpa.getCompany()));
            }
        }

        if (request.isCategory_idProvided()){
            if (requestJobs==null){
                requestJobs = new LinkedHashMap<>();
                for (JobJPA jpa: jobJpaRepository.findAllByCategoryIs(request.getCategory_id())){
                    requestJobs.put(jobMapper.toDomain(jpa), companyMapper.toDomain(jpa.getCompany()));
                }

            }else{
                requestJobs = (LinkedHashMap<Job, Company>) requestJobs.entrySet().stream()
                        .filter(jobCompanyEntry -> Objects.equals(jobCompanyEntry.getKey().getCategory().getId(), request.getCategory_id()))
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                Map.Entry::getValue,
                                (oldVal, newVal) -> newVal,
                                LinkedHashMap::new
                        ));
            }
        }

        if (request.isLocationProvided()){
            if (requestJobs==null){
                requestJobs = new LinkedHashMap<>();
                for (JobJPA jpa: jobJpaRepository.findAllByLocationContainingIgnoreCaseAndStatus((request.getLocation()),JobStatus.active)){
                    requestJobs.put(jobMapper.toDomain(jpa), companyMapper.toDomain(jpa.getCompany()));
                }

            }else{
                requestJobs = (LinkedHashMap<Job, Company>) requestJobs.entrySet().stream()
                        .filter(jobCompanyEntry -> jobCompanyEntry.getKey().getLocation().equalsIgnoreCase(request.getLocation()))
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                Map.Entry::getValue,
                                (oldVal, newVal) -> newVal,
                                LinkedHashMap::new
                        ));
            }
        }

        if (request.isJob_typeProvided()){
            if (requestJobs==null){
                requestJobs = new LinkedHashMap<>();
                for (JobJPA jpa: jobJpaRepository.findAllByJobTypeIsAndStatus((request.getJob_type()),JobStatus.active)){
                    requestJobs.put(jobMapper.toDomain(jpa), companyMapper.toDomain(jpa.getCompany()));
                }

            }else{
                requestJobs = (LinkedHashMap<Job, Company>) requestJobs.entrySet().stream()
                        .filter(jobCompanyEntry -> jobCompanyEntry.getKey().getType().equals(request.getJob_type()))
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                Map.Entry::getValue,
                                (oldVal, newVal) -> newVal,
                                LinkedHashMap::new
                        ));
            }
        }

        if (request.isSalary_minProvided()){
            if (requestJobs==null){
                requestJobs = new LinkedHashMap<>();
                for (JobJPA jpa: jobJpaRepository.findAllBySalaryMinAfterAndStatusIs((BigDecimal.valueOf(request.getSalary_min())),JobStatus.active)){
                    requestJobs.put(jobMapper.toDomain(jpa), companyMapper.toDomain(jpa.getCompany()));
                }

            }else{
                requestJobs = (LinkedHashMap<Job, Company>) requestJobs.entrySet().stream()
                        .filter(jobCompanyEntry -> jobCompanyEntry.getKey().getSalaryMin().compareTo(BigDecimal.valueOf(request.getSalary_min()))>=0)
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                Map.Entry::getValue,
                                (oldVal, newVal) -> newVal,
                                LinkedHashMap::new
                        ));
            }
        }

        if (requestJobs==null) {
            requestJobs = new LinkedHashMap<>();
            List<JobJPA> jpaList = jobJpaRepository.findAllByStatus(JobStatus.active);
            for (JobJPA jpa:jpaList){
                requestJobs.put(jobMapper.toDomain(jpa),companyMapper.toDomain(jpa.getCompany()));
            }
        }

        total = requestJobs.size();
        total_page = (int) Math.ceil((double) total / limit);
//        if (page>total_page) return null;
        //Sắp xếp lại
        requestJobs = requestJobs.entrySet().stream()
                .sorted(Comparator
                        .comparing((Map.Entry<Job, Company> entry) -> entry.getKey().isVip()).reversed()
                        .thenComparing(entry -> entry.getKey().getCreatedAt(), Comparator.reverseOrder())
                )
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (oldVal, newVal) -> newVal,
                        LinkedHashMap::new
                ));

        //Cắt theo page, limit
        if (requestJobs.size()<limit){
            requestJobs = requestJobs.entrySet().stream()
                    .skip(Long.parseLong(String.valueOf(page*limit-limit)))
                    .limit(Long.parseLong(String.valueOf(page*limit)))
                    .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (oldVal, newVal) -> newVal,
                        LinkedHashMap::new
            ));
        }

        return new GetJobsResponse(requestJobs,total,limit,page,total_page, domain);
    }
}