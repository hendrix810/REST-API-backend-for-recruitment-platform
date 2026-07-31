package com.backend.Controllers;

import com.backend.Entities.DTO.*;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.Job;
import com.backend.Entities.Domain.User;
import com.backend.Entities.JPA.JobJPA;
import com.backend.Exceptions.BusinessException;
import com.backend.Exceptions.CompanyController.AlreadyApproved;
import com.backend.Exceptions.CompanyController.AlreadyRejected;
import com.backend.Exceptions.CompanyController.CompanyNotFound;
import com.backend.Exceptions.CompanyController.NotApproved;
import com.backend.Exceptions.CompanyController.NotCompany;
import com.backend.Exceptions.CompanyController.Rejected;
import com.backend.Repositories.JPA.CompanyJpaRepository;
import com.backend.Services.BucketService;
import com.backend.Services.CompanyService;
import com.backend.Services.JobService;
import com.backend.Utilities.Mapper.CompanyMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/companies")
class CompanyController {
    private final CompanyService companyService;
    private final JobService jobService;
    private final CompanyMapper companyMapper;
    private final CompanyJpaRepository companyJpaRepository;
    private final BucketService bucketService;

    @GetMapping("/{companyId}")
    public ResponseEntity<?> getPublicInfo(@PathVariable int companyId, HttpServletRequest detailed) {
        try {
            Company company = companyService.ReadPublicCompanyById(companyId);
            return ResponseEntity.ok(new CompanyGetPublicResponse(company, bucketService.getDomain()));
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu lấy thông tin công khai của công ty {} không thành công do {}, vị trí: {}",companyId,e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể lấy thông tin công ty do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Gặp lỗi phía server khi đang lấy dữ liệu công ty {} do {}, Stacktrace:",companyId,e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/me/profile")
    public ResponseEntity<?> getUserCompanyProfile(@AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try {
            Company company = companyService.ReadCompanyByUserId(user.getUserId());
            return ResponseEntity.ok(new CompanyGetPublicResponse(company, bucketService.getDomain()));
        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu lấy thông tin công ty của người dùng {} không thành công do {}, vị trí: {}", user.getUserId(), e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể lấy thông tin công ty của bạn do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e){
            log.warn("Yêu cầu lấy thông tin công ty của người dùng {} không thành công do {}, Stacktrace:",user.getUserId() , e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @PutMapping("/me/profile")
    public ResponseEntity<?> updateCompany(@RequestBody HashMap<String,Object> input, @AuthenticationPrincipal User user, HttpServletRequest detailed) {
        CompanyPatchRequest request = new CompanyPatchRequest();
        AtomicBoolean valid = new AtomicBoolean(true);
        try {
            input.forEach((key,value) -> {
                switch (key) {
                    case "company_name" -> request.setCompany_name(value);
                    case "description" -> request.setDescription(value);
                    case "website" -> request.setWebsite(value);
                    case "address" -> request.setAddress(value);
                    case "scale" -> request.setScale(value);
                    case "tax_code" -> request.setTaxCode(value);
                    case null, default -> valid.set(false);
                }
            });
            if(!valid.get()) throw new BusinessException("body không hợp lệ");
            Company newInfo = companyService.UpdateCompany(user,request);
            return ResponseEntity.ok(new CompanyPatchResponse(new CompanyGetPublicResponse(newInfo, bucketService.getDomain())));
        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu cập nhật thông tin công ty của người dùng {} không thành công do {}, vị trí: {}", user.getUserId(), e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể cập nhật công ty của bạn do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e){
            log.warn("Yêu cầu cập nhật thông tin công ty của người dùng {} không thành công do {}, Stacktrace:",user.getUserId() , e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }
    @PostMapping("/me/logo")
    public ResponseEntity<?> uploadLogo(@AuthenticationPrincipal User user, @RequestParam(required = false) MultipartFile logo, HttpServletRequest detailed) {
        try {
            if (logo==null|| logo.isEmpty()) throw new BusinessException("yêu cầu không hợp lệ");
            String logoUrl = companyService.uploadCandidateAvatar(user,logo);
            return ResponseEntity.ok(Map.of("message", "Cập nhật logo công ty thành công", "logo_url", logoUrl));
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu upload logo của {} không thành công do {}, vị trí: {}",detailed.getRemoteAddr(),e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể upload logo do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu upload logo của {} không thành công do {}, Stacktrace: ",detailed.getRemoteAddr(),e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }
}