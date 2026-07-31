package com.backend.Controllers;

import com.backend.Entities.DTO.*;
import com.backend.Entities.Domain.Application;
import com.backend.Entities.Domain.Candidate;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.User;
import com.backend.Entities.JPA.CandidateJPA;
import com.backend.Entities.JPA.SavedJobJPA;
import com.backend.Enums.CandidateGender;
import com.backend.Exceptions.BusinessException;
import com.backend.Exceptions.CandidateController.InvalidRequest;
import com.backend.Exceptions.CandidateController.NoFileToUpload;
import com.backend.Exceptions.CandidateController.NoPermission;
import com.backend.Repositories.JPA.CandidateJpaRepository;
import com.backend.Services.BucketService;
import com.backend.Services.CandidateService;
import com.backend.Utilities.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

@RestController
@RequestMapping("/candidates")
@RequiredArgsConstructor
@Slf4j
class CandidateController {
    private final CandidateService candidateService;
    private final JwtUtil jwtUtil;
    private final BucketService bucketService;

    @GetMapping("/me")
    public ResponseEntity<?> getInfo(@RequestHeader("Authorization") String token, HttpServletRequest detailed) {
        try {
            if(!jwtUtil.validateToken(token.substring(7))) throw new BusinessException("token không hợp lệ");
            int userId = jwtUtil.getUserIdFromToken(token.substring(7));

            Candidate candidate = candidateService.ReadCandidateByUserId(userId);
            String domain = bucketService.getDomain();
            String presignedCvUrl = bucketService.generatePresignedUrl(candidate.getCvUrl());
            return ResponseEntity.ok(new CandidateGetResponse(candidate, domain, presignedCvUrl));
        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu lấy thông tin ứng viên của {} không thành công do {}, vị trí: {}",detailed.getRemoteAddr(),e.getMessage(),e.getLocation());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu lấy thông tin ứng viên của {} không thành công do {}, Stacktrace: ",detailed.getRemoteAddr(),e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateInfo(@RequestBody HashMap<String,Object> input,@AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try{
            CandidateUpdateRequest newInfo = new CandidateUpdateRequest();
            AtomicBoolean valid = new AtomicBoolean(true);

            try {
                input.forEach((key, value) -> {
                    if (value!=null) {
                        switch (key) {
                            case "full_name" -> newInfo.setFull_name((String) value);
                            case "phone" -> newInfo.setPhone((String) value);
                            case "address" -> newInfo.setAddress((String) value);
                            case "birth_date" -> newInfo.setBirth_date(LocalDate.parse(value.toString()));
                            case "gender" -> newInfo.setGender(CandidateGender.valueOf(value.toString()));
                            case "skills" -> newInfo.setSkills((String) value);
                            case "experience" -> newInfo.setExperience((String) value);
                            case "education" -> newInfo.setEducation((String) value);
                            case null, default -> valid.set(false);
                        }
                    }
                });
                if(!valid.get()) throw new BusinessException("body không hợp lệ");
            } catch (ClassCastException e){
                log.error("Yêu cầu cập nhật thông tin của ứng viên {} không thành công do {}",user.getUserId(),e.getMessage());
                throw new BusinessException("body không hợp lệ");
            }

            Candidate newCandiate = candidateService.UpdateCandidate(newInfo,user);
            String domain = bucketService.getDomain();
            String presignedCvUrl = bucketService.generatePresignedUrl(newCandiate.getCvUrl());
            return ResponseEntity.ok(new CandidatePutResponse(newCandiate, domain, presignedCvUrl));
        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu cập nhật thông tin ứng viên {} không thành công do {}, vị trí: {}",user.getUserId(),e.getMessage(),e.getLocation());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu cập nhật thông tin ứng viên {} không thành công do {}, Stacktrace: ",user.getUserId(),e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/me/applications")
    public ResponseEntity<?> getApplications(@AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try {
            return ResponseEntity.ok(candidateService.getCandidateApplications(user.getUserId()));
        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu lấy đơn ứng tuyển của user với id {} không thành công do {}, vị trí: {}", user.getUserId(), e.getMessage(),e.getLocation());
            return new ResponseEntity<>("không thể lấy đơn ứng tuyển của bạn do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e){
            log.warn("Yêu cầu lấy đơn ứng tuyển của user với id {} không thành công do {}, Stacktrace:",user.getUserId() , e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/me/saved-jobs")
    public ResponseEntity<?> getSavedJobs(@AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try {
            return ResponseEntity.ok(candidateService.getSavedJob(user.getUserId()));
        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu lấy công việc đã lưu của user với id {} không thành công do {}, vị trí: {}", user.getUserId(), e.getMessage(),e.getLocation());
            return new ResponseEntity<>("không thể lấy công việc đã lưu của bạn do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e){
            log.warn("Yêu cầu lấy công việc đã lưu của user với id {} không thành công do {}, Stacktrace:",user.getUserId() , e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @PostMapping("/me/saved-jobs/{jobId}")
    public ResponseEntity<?> saveJob(@AuthenticationPrincipal User user, @PathVariable int jobId, HttpServletRequest detailed) {
        try {
            candidateService.saveJob(jobId,user);
            return ResponseEntity.ok(Map.of("message", "Đã lưu tin tuyển dụng!"));
        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu lưu công việc của user với id {} không thành công do {}, vị trí: {}", user.getUserId(), e.getMessage(),e.getLocation());
            return new ResponseEntity<>("không thể lưu công việc do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e){
            log.warn("Yêu cầu lưu công việc của user với id {} không thành công do {}, Stacktrace:",user.getUserId() , e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @DeleteMapping("/me/saved-jobs/{jobId}")
    public ResponseEntity<?> unSaveJob(@AuthenticationPrincipal User user, @PathVariable int jobId, HttpServletRequest detailed) {
        try {
            candidateService.unSavejob(jobId,user);
            return ResponseEntity.ok(Map.of("message", "Đã bỏ lưu tin tuyển dụng."));
        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu bỏ lưu công việc của user với id {} không thành công do {}, vị trí: {}", user.getUserId(), e.getMessage(),e.getLocation());
            return new ResponseEntity<>("không thể bỏ lưu công việc do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e){
            log.warn("Yêu cầu bỏ lưu công việc của user với id {} không thành công do {}, Stacktrace:",user.getUserId() , e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @PostMapping("/me/avatar")
    public ResponseEntity<?> uploadAvatar(@AuthenticationPrincipal User user, @RequestParam(required = false) MultipartFile avatar, HttpServletRequest detailed) {
        try {
            if (avatar==null|| avatar.isEmpty()) throw new BusinessException("yêu cầu không hợp lệ");
            String avatarUrl = candidateService.uploadCandidateAvatar(user,avatar);
            return ResponseEntity.ok(Map.of("message", "Cập nhật ảnh đại diện thành công", "avatar_url", avatarUrl));
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu upload avatar của {} không thành công do {}, vị trí: {}",detailed.getRemoteAddr(),e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể upload avatar do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu upload avatar của {} không thành công do {}, Stacktrace: ",detailed.getRemoteAddr(),e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @PostMapping("/me/cv")
    public ResponseEntity<?> uploadCv(@AuthenticationPrincipal User user,@RequestParam(required = false) MultipartFile cv, HttpServletRequest detailed) {
        try {
            if(cv==null||cv.isEmpty()) throw new BusinessException("yêu cầu không hợp lệ");
            return ResponseEntity.ok(candidateService.uploadCv(user,cv));
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu upload cv của người dùng {} không thành công do {}, vị trí: {}",user.getUserId(),e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể upload cv do " + e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu upload cv của người dùng {} không thành công do {}, Stacktrace: ",user.getUserId(),e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }
}