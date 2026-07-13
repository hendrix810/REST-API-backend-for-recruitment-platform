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
import com.backend.Repositories.JPA.CandidateJpaRepository;
import com.backend.Services.CandidateService;
import com.backend.Utilities.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

@RestController
@RequestMapping("/candidates")
@RequiredArgsConstructor
@Slf4j
class CandidateController {
    private final CandidateService candidateService;
    private final JwtUtil jwtUtil;

    @GetMapping("/me")
    public ResponseEntity<?> getInfo(@RequestHeader("Authorization") String token) {
        System.out.println("Nhận yêu cầu thành công");
        try {
            if(!jwtUtil.validateToken(token.substring(7))) throw new Exception("token không hợp lệ");
            int userId = jwtUtil.getUserIdFromToken(token.substring(7));

            System.out.println("Đang lấy dữ liệu");
            return ResponseEntity.ok(new CandidateGetResponse(candidateService.ReadCandidateByUserId(userId)));
        } catch (BusinessException e){
            log.error(e.getMessage());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e) {
            log.error(e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateInfo(@RequestBody HashMap<String,Object> input,@AuthenticationPrincipal User user) {
        try{
            CandidateUpdateRequest newInfo = new CandidateUpdateRequest();
            AtomicBoolean valid = new AtomicBoolean(true);

            try {
                input.forEach((key, value) -> {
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
                });
                if(!valid.get()) throw new BusinessException("body không hợp lệ");
            } catch (ClassCastException e){
                log.error("Yêu cầu cập nhật thông tin của ứng viên {} không thành công do {}",user.getUserId(),e.getMessage());
                throw new BusinessException("body không hợp lệ");
            }

            Candidate newCandiate = candidateService.UpdateCandidate(newInfo,user);
            return ResponseEntity.ok(new CandidatePutResponse(newCandiate));
        } catch (BusinessException e){
            log.error(e.getMessage());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e) {
            log.error(e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/me/applications")
    public ResponseEntity<?> getApplications(@AuthenticationPrincipal User user) {
        try {
            return ResponseEntity.ok(candidateService.getCandidateApplications(user.getUserId()));
        } catch (BusinessException e){
            log.error("không thể thực hiện yêu cầu lấy đơn ứng tuyển của user với id {} do {}", user.getUserId(), e.getMessage());
            return new ResponseEntity<>("không thể lấy đơn ứng tuyển của bạn do "+e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e){
            log.warn("không thể thực hiện yêu cầu lấy đơn ứng tuyển của user với id {} do {}, strack trace: {}",user.getUserId() , e.getMessage(),e.toString());
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/me/saved-jobs")
    public ResponseEntity<?> getSavedJobs(@AuthenticationPrincipal User user) {
        try {
            return ResponseEntity.ok(candidateService.getSavedJob(user.getUserId()));
        } catch (BusinessException e){
            log.error("không thể thực hiện yêu cầu lấy công việc đã lưu của user với id {} do {}", user.getUserId(), e.getMessage());
            return new ResponseEntity<>("không thể lấy công việc đã lưu của bạn do "+e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e){
            log.warn("không thể thực hiện yêu cầu lấy công việc đã lưu của user với id {} do {}, strack trace: {}",user.getUserId() , e.getMessage(),e.toString());
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @PostMapping("/me/saved-jobs/{jobId}")
    public ResponseEntity<?> saveJob(@AuthenticationPrincipal User user, @PathVariable int jobId) {
        try {
            candidateService.saveJob(jobId,user);
            return new ResponseEntity<>("Đã lưu tin tuyển dụng", HttpStatusCode.valueOf(200));
        } catch (BusinessException e){
            log.error("không thể thực hiện yêu cầu lưu công việc của user với id {} do {}", user.getUserId(), e.getMessage());
            return new ResponseEntity<>("không thể lưu công việc do "+e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e){
            log.warn("không thể thực hiện yêu cầu lưu công việc của user với id {} do {}, strack trace: {}",user.getUserId() , e.getMessage(),e.toString());
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @DeleteMapping("/me/saved-jobs/{jobId}")
    public ResponseEntity<?> unSaveJob(@AuthenticationPrincipal User user, @PathVariable int jobId) {
        try {
            candidateService.unSavejob(jobId,user);
            return ResponseEntity.ok("Bỏ lưu thông tin tuyển dụng thành công");
        } catch (BusinessException e){
            log.error("không thể thực hiện yêu cầu lấy công việc đã lưu của user với id {} do {}", user.getUserId(), e.getMessage());
            return new ResponseEntity<>("không thể lấy công việc đã lưu của bạn do "+e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e){
            log.warn("không thể thực hiện yêu cầu lấy công việc đã lưu của user với id {} do {}, strack trace: {}",user.getUserId() , e.getMessage(),e.toString());
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @PostMapping("/me/avatar")
    public ResponseEntity<?> uploadAvatar(@AuthenticationPrincipal User user, @RequestParam(required = false) MultipartFile newAvatar) {
        try {
            if (newAvatar==null|| newAvatar.isEmpty()) throw new BusinessException("yêu cầu không hợp lệ");
            return ResponseEntity.ok(candidateService.uploadCandidateAvatar(user,newAvatar));
        } catch (BusinessException e) {
            return new ResponseEntity<>("Không thể upload avatar do "+e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e) {
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @PostMapping("/me/cv")
    public ResponseEntity<?> uploadCv(@AuthenticationPrincipal User user,@RequestParam(required = false) MultipartFile file) {
        try {
            if(file==null||file.isEmpty()) throw new BusinessException("yêu cầu không hợp lệ");
            return ResponseEntity.ok(candidateService.uploadCv(user,file));
        } catch (BusinessException e) {
            log.error("Yêu cầu upload cv của người dùng {} không thành công do {}",user.getUserId(),e.getMessage());

            return new ResponseEntity<>("Không thể upload cv do " + e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e) {
            log.error("Yêu cầu upload cv của người dùng {} không thành công do {}",user.getUserId(),e.getMessage());
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }
}
