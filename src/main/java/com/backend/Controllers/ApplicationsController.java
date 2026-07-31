package com.backend.Controllers;

import com.backend.Entities.DTO.ApplicationController.ApplicationPostRequest;
import com.backend.Entities.DTO.ApplicationController.ApplicationPostResponse;
import com.backend.Entities.DTO.ApplicationController.ApplicationStatusUpdateRequest;
import com.backend.Entities.Domain.Application;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.User;
import com.backend.Enums.ApplicationStatus;
import com.backend.Enums.UserRole;
import com.backend.Exceptions.ApplicationController.AlreadyApplied;
import com.backend.Exceptions.ApplicationController.JobClosed;
import com.backend.Exceptions.ApplicationController.JobExpired;
import com.backend.Exceptions.ApplicationController.JobNotFound;
import com.backend.Exceptions.ApplicationController.NoCV;
import com.backend.Exceptions.BusinessException;
import com.backend.Exceptions.NoPermission;
import com.backend.Repositories.JPA.CandidateJpaRepository;
import com.backend.Repositories.JPA.CompanyJpaRepository;
import com.backend.Repositories.JPA.JobJpaRepository;
import com.backend.Services.ApplicationService;
import com.backend.Services.JobService;
import com.backend.Utilities.Mapper.CandidateMapper;
import com.backend.Utilities.Mapper.CompanyMapper;
import com.backend.Utilities.Mapper.JobMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletRequest;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
@Slf4j
class ApplicationsController {
    private final ApplicationService applicationService;
    private final JobJpaRepository jobJPARepository;
    private final JobService jobService;
    private final JobMapper jobMapper;
    private final CandidateJpaRepository candidateJpaRepository;
    private final CandidateMapper candidateMapper;
    private final CompanyMapper companyMapper;
    private final CompanyJpaRepository companyJpaRepository;

    @PostMapping("/{jobId}")
    public ResponseEntity<?> newApplyccation (@PathVariable int jobId,@AuthenticationPrincipal User user, @RequestParam(required = false) MultipartFile cv_file, @RequestParam(required = false) String cover_letter, HttpServletRequest detailed) {
        try {
            if(user.getRole()!=UserRole.candidate) throw new NoPermission();
            ApplicationPostRequest request = new ApplicationPostRequest(jobId);
            request.setCandidate(candidateMapper.toDomain(candidateJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(NoPermission::new)));

            if(cv_file!=null&&!cv_file.isEmpty()) request.setFile(cv_file);
            if(cover_letter!=null&&!cover_letter.isBlank()) request.setCoverLetter(cover_letter);

            Application application = applicationService.CreateApplication(request);
            return ResponseEntity.ok(new ApplicationPostResponse(application));
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu ứng tuyển của {} không thành công do {}, vị trí: {}",detailed.getRemoteAddr(),e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể ứng tuyển do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu ứng tuyển của {} không thành công do {}, Stacktrace: ",detailed.getRemoteAddr(),e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/job/{job_id}")
    public ResponseEntity<?> getAppliedCandidate(@PathVariable int job_id,@AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try {
            return ResponseEntity.ok(applicationService.getAppliedCandidate(job_id,user));
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu lấy thông tin ứng tuyển của {} không thành công do {}, vị trí: {}",detailed.getRemoteAddr(),e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể lấy thông tin do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu lấy thông tin đơn ứng tuyển của {} không thành công do {}, Stacktrace: ",detailed.getRemoteAddr(),e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getCandidateCountBaseOnPipeLineStatus() {
        return ResponseEntity.ok(applicationService.getStats());
    }

    @PutMapping("/{application_id}/status")
    public ResponseEntity<?> updatePipeLineForCandidate(@AuthenticationPrincipal User user, @PathVariable int application_id,@RequestBody ApplicationStatusUpdateRequest request, HttpServletRequest detailed) {
        try {
            if (user==null) throw new BusinessException("yêu cầu không hợp lệ");
            try {
                ApplicationStatus newStatus = ApplicationStatus.valueOf(request.status());
                Company requestCompany = companyMapper.toDomain(companyJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(() -> new BusinessException("bạn không có thẩm quyền")));
                applicationService.UpdateApplicationStatus(application_id,request,requestCompany);

                return ResponseEntity.ok("Đã cập nhật trạng thái ứng viên thành công");
            } catch (IllegalArgumentException e) {
                throw new BusinessException("yêu cầu không hợp lệ");
            }
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu cập nhật trạng thái ứng viên {} không thành công do {}, vị trí: {}", application_id, e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể cập nhật trạng thái vì "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu cập nhật trạng thái ứng viên {} không thành công do {}, Stacktrace: ", application_id, e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/{application_id}/history")
    public ResponseEntity<?> getApplicationHistory(@PathVariable int application_id, @AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try {
            if (user==null) throw new BusinessException("yêu cầu không hợp lệ");
            return ResponseEntity.ok(applicationService.getApplicationHistory(application_id, user));
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu lấy lịch sử trạng thái đơn {} không thành công do {}, vị trí: {}", application_id, e.getMessage(),e.getLocation());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu lấy lịch sử trạng thái đơn {} không thành công do {}, Stacktrace: ", application_id, e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }
}