package com.backend.Controllers;

import com.backend.Entities.DTO.CategoryPostRequest;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.User;
import com.backend.Enums.CompanyStatus;
import com.backend.Enums.UserStatus;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.CompanyJpaRepository;
import com.backend.Services.AdminService;
import com.backend.Services.CategoryService;
import com.backend.Services.CompanyService;
import com.backend.Services.JobService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
class AdminController {
    private final AdminService adminService;
    private final CompanyJpaRepository companyJPARepository;
    private final JobService jobService;
    private final CompanyService companyService;
    private final CategoryService categoryService;

    @GetMapping("/stats")
    public ResponseEntity<?> getSystemStats() {
        return ResponseEntity.ok(adminService.getSystemStats());
    }

    @PutMapping("/companies/{companyId}/approve")
    public ResponseEntity<?> approveCompany(@PathVariable int companyId) {
        try {
            adminService.approveCompany(companyId);
            return ResponseEntity.ok("Đã duyệt hồ sơ dooanh nghiệp");
        } catch (BusinessException e) {
            return new ResponseEntity<>("Không thể xét duyệt hồ sơ doanh nghiệp do " + e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e) {
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @PutMapping("/companies/{companyId}/reject")
    public ResponseEntity<?> rejectCompany(@PathVariable int companyId) {
        try {
            adminService.rejectCompany(companyId);
            return ResponseEntity.ok("Đã từ chối hồ sơ dooanh nghiệp");
        } catch (BusinessException e) {
            return new ResponseEntity<>("Không thể xét duyệt hồ sơ doanh nghiệp do " + e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e) {
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(adminService.getSystemUsers());
    }

    @PutMapping("/users/{id}/status")
    public ResponseEntity<?> changeUserStatus(@RequestBody updateUserStatusRequest request, @PathVariable int id) {
        try {
            UserStatus parsedStatus = null;
            try {
                System.out.println(request.getStatus());
                parsedStatus = UserStatus.valueOf(request.getStatus().toLowerCase());
            } catch (Exception e) {
                log.error("bat loi " + e.getMessage());
                throw new BusinessException("yêu cầu không hợp lệ");
            }
            adminService.changeUserStatus(id, parsedStatus);
            return ResponseEntity.ok("Đã cập nhật trạng thái tài khoản");
        } catch (BusinessException e) {
            return new ResponseEntity<>("Không thể cập nhật trạng thái người dùng do " + e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e) {
            log.error(e.getMessage());
            return new ResponseEntity<>("Loõi servẻ", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/candidates")
    public ResponseEntity<?> getAllCandidates() {
        return ResponseEntity.ok(adminService.getSystemCandidates());
    }

    @GetMapping("/jobs")
    public ResponseEntity<?> getSystemJobs() {
        return ResponseEntity.ok(adminService.getSystemJobs());
    }

    @DeleteMapping("/jobs/{jobId}")
    public ResponseEntity<?> delete(@PathVariable int jobId, @AuthenticationPrincipal User user) {
        try {
            jobService.DeleteJob(jobId, user);
            return ResponseEntity.ok("Xóa công việc thành công");
        } catch (BusinessException e) {
            return new ResponseEntity<>("Không thể xóa công việc do " + e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e) {
            log.error(e.getMessage());
            return new ResponseEntity<>("Loõi servẻ", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/companies")
    public ResponseEntity<?> getCompaniesWithFilter(@RequestParam(required = false) String status) {
        try {
            if (status == null || status.isBlank()) return ResponseEntity.ok(companyService.getCompaniesWithFilter());
            else {
                try {
                    CompanyStatus targetStatus = CompanyStatus.valueOf(status.toLowerCase());
                    return ResponseEntity.ok(companyService.getCompaniesWithFilter(targetStatus));
                } catch (Exception e) {
                    throw new BusinessException("body không hợp lệ");
                }
            }
        } catch (BusinessException e) {
            return new ResponseEntity<>("Không thể lấy danh sách công ty do " + e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e) {
            log.error(e.getMessage());
            return new ResponseEntity<>("Loõi servẻ", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/categories")
    public ResponseEntity<?> getAllCategories() {
        return ResponseEntity.ok(categoryService.ReadAllCategories());
    }

    @PostMapping("/categories")
    public ResponseEntity<?> createNewCategory(@RequestBody CategoryPostRequest request) {
        try {
            if (request.name() == null || request.name().isBlank()) throw new BusinessException("tên của danh mục mới không được trống");
            return ResponseEntity.ok(categoryService.CreateCategory(request.name()));

        } catch (BusinessException e) {
            return new ResponseEntity<>("Không thể tạo danh mục công việc do " + e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e) {
            log.error(e.getMessage());
            return new ResponseEntity<>("Loõi servẻ", HttpStatusCode.valueOf(500));
        }
    }

    @DeleteMapping("/categories/{category_id}")
    public ResponseEntity<?> deleteCategories(@PathVariable Integer category_id) {
        try{
            if (category_id==null||category_id==0) throw new BusinessException("id không hợp lệ");
            categoryService.DeleteCategory(category_id);
            return ResponseEntity.ok("Xóa danh mục công việc thành công");
        } catch (BusinessException e) {
            return new ResponseEntity<>("Không thể xóa danh mục công việc do " + e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e) {
            log.error(e.getMessage());
            return new ResponseEntity<>("Loõi servẻ", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/payments")
    public ResponseEntity<?> getAllPayments() {
        return ResponseEntity.ok(adminService.getAllPayments());
    }
}

@Getter
@Setter
class updateUserStatusRequest{
    String status;
}
