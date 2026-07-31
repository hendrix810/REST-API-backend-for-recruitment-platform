package com.backend.Controllers;

import com.backend.Entities.DTO.JobController.GetJobsRequest;
import com.backend.Entities.DTO.JobDetailed;
import com.backend.Entities.DTO.JobGetResponse;
import com.backend.Entities.DTO.JobPatchRequest;
import com.backend.Entities.DTO.JobPostRequest;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.Job;
import com.backend.Entities.Domain.User;
import com.backend.Enums.JobStatus;
import com.backend.Enums.JobType;
import com.backend.Exceptions.BusinessException;
import com.backend.Exceptions.JobController.DescriptionRequired;
import com.backend.Exceptions.JobController.InvalidCategory;
import com.backend.Exceptions.JobController.InvalidJobType;
import com.backend.Exceptions.JobController.JobNotFound;
import com.backend.Exceptions.JobController.NotJobOwner;
import com.backend.Exceptions.JobController.TitleRequired;
import com.backend.Repositories.JPA.CompanyJpaRepository;
import com.backend.Services.BucketService;
import com.backend.Services.JobService;
import com.backend.Utilities.Mapper.CompanyMapper;
import com.sun.net.httpserver.HttpServer;
import jakarta.annotation.Nullable;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/jobs")
class JobController {
    private final CompanyMapper companyMapper;
    private final CompanyJpaRepository companyJpaRepository;
    private final JobService jobService;
    private final BucketService bucketService;

    @PostMapping("")
    public ResponseEntity<?> post(@RequestBody JobPostRequest request,@AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try{
            Company requestCompanyProfile = companyMapper.toDomain(companyJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(()-> new BusinessException("bạn không phải là công ty")));
            Job newJob = jobService.CreateJob(requestCompanyProfile,request);
            String domain = bucketService.getDomain();
            return ResponseEntity.status(201).body(Map.of("message", "Đăng tin tuyển dụng thành công!", "job", new JobGetResponse(newJob, requestCompanyProfile, domain)));
        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu tạo công việc mới của người dùng {} không thành công do {}, vị trí: {}", user.getUserId(), e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể tạo công việc mới do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e){
            log.warn("Yêu cầu tạo công việc mới của người dùng {} không thành công do {}, Stacktrace:",user.getUserId() , e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/company/my-jobs")
    public ResponseEntity<?> getCompanyJobs(@AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try {
            Company targetCompany = companyMapper.toDomain(companyJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(() -> new BusinessException("bạn không phải là công ty")));
            List<JobDetailed> result = jobService.ReadJobsByCompany(targetCompany.getId());
            String domain = bucketService.getDomain();
            return ResponseEntity.ok(result.stream().map(jobDetailed -> new JobGetResponse(jobDetailed.getJob(), jobDetailed.getCom(), domain)).collect(Collectors.toCollection(ArrayList::new)));
        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu lấy danh sách công việc của người dùng {} không thành công do {}, vị trí: {}", user.getUserId(), e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể lấy danh sách công việc do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e){
            log.warn("Yêu cầu lấy danh sách công việc của người dùng {} không thành công do {}, Stacktrace:",user.getUserId() , e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<?> getJob(@PathVariable int jobId, HttpServletRequest detailed) {
        try {
            JobDetailed result = jobService.ReadJob(jobId);
            String domain = bucketService.getDomain();
            return ResponseEntity.ok(new JobGetResponse(result.getJob(),result.getCom(), domain));
        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu lấy thông tin công việc {} không thành công do {}, vị trí: {}", jobId, e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể lấy thông tin công việc do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e){
            log.warn("Yêu cầu lấy thông tin công việc {} không thành công do {}, Stacktrace:", jobId , e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/{jobId}/availability")
    public ResponseEntity<?> getJobAvailability(@PathVariable int jobId) {
        try {
            return ResponseEntity.ok(jobService.checkJobAvailability(jobId));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("exists", false, "active", false));
        }
    }

    @PutMapping("/{jobId}")
    public ResponseEntity<?> updateJob(@AuthenticationPrincipal User user, @RequestBody HashMap<String,Object> input,@PathVariable int jobId, HttpServletRequest detailed){
        try {
            JobPatchRequest request = new JobPatchRequest();
            AtomicBoolean valid = new AtomicBoolean(true);
            try {
            input.forEach((key, value) -> {
                    switch (key) {
                        case "title" -> request.setTitle((String) value);
                        case "description" -> request.setDescription((String) value);
                        case "requirements" -> request.setRequirements((String) value);
                        case "benefits" -> request.setBenefits((String) value);
                        case "salary_min" -> request.setSalaryMin(new BigDecimal(value.toString()));
                        case "salary_max" -> request.setSalaryMax(new BigDecimal(value.toString()));
                        case "salary_negotiable" -> request.setSalaryNegotiable((Boolean) value);
                        case "location" -> request.setLocation((String) value);
                        case "job_type" -> request.setJobType(JobType.valueOf(value.toString()));
                        case "experience_level" -> request.setExperienceLevel((String) value);
                        case "vacancies" -> request.setVacanies(Integer.parseInt(value.toString()));
                        case "dead_line" -> request.setDeadLine(LocalDate.parse(value.toString()));
                        case "category_id" -> request.setCategoryId(((Number) value).intValue());
                        case "status" -> request.setStatus(JobStatus.valueOf(value.toString()));
                        case null, default -> valid.set(false);
                    }
            });
                } catch (ClassCastException e) {
                    throw new BusinessException("body không hợp lệ");
                }
            if (!valid.get())
                throw new BusinessException("body không hợp lệ");

            JobDetailed newJobInfo = jobService.UpdateJob(user,jobId,request);
            String domain = bucketService.getDomain();
            return ResponseEntity.ok(new JobGetResponse(newJobInfo.getJob(),newJobInfo.getCom(), domain));
        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu cập nhật thông tin công việc {} không thành công do {}, vị trí: {}", jobId, e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể cập nhật công việc do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e){
            log.warn("Yêu cầu cập nhật thông tin công việc {} không thành công do {}, Stacktrace:", jobId , e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @DeleteMapping("/{jobId}")
    public ResponseEntity<?> deleteJob(@PathVariable int jobId, @AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try {
            jobService.DeleteJob(jobId,user);
            return new ResponseEntity<>("đã xóa tin tuyển dụng", HttpStatusCode.valueOf(200));
        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu xóa công việc {} không thành công do {}, vị trí: {}", user.getUserId(), e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể xóa công việc do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e){
            log.warn("Yêu cầu xóa công việc {} không thành công do {}, Stacktrace:",user.getUserId() , e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/featured")
    public ResponseEntity<?> get(HttpServletRequest detailed) {
        return ResponseEntity.ok(jobService.getFeaturedJobs());
    }

    @GetMapping("")
    public ResponseEntity<?> getAllJob(HttpServletRequest detailed, @RequestParam(required = false) String keyword, @RequestParam(required = false) Integer category_id, @RequestParam(required = false) String location, @RequestParam(required = false) String job_type, @RequestParam(required = false) Integer salary_min, @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer limit ) {
        try{
            GetJobsRequest request = new GetJobsRequest(keyword, category_id, location, job_type, salary_min, page, limit);
            return ResponseEntity.ok(jobService.getAllJobs(request));
        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu lấy toàn bộ công việc của ip {} không thành công do {}, vị trí: {}", detailed.getRemoteAddr(), e.getMessage(),e.getLocation());
            return new ResponseEntity<>(STR."Không thể lấy công việc do \{e.getMessage()}", HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e){
            log.warn("Yêu cầu lấy toàn bộ công việc của ip {} không thành công do {}, Stacktrace: ",detailed.getRemoteAddr() , e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }
}