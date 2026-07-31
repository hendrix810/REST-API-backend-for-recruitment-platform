package com.backend.Controllers;

import com.backend.Entities.DTO.CategoryPostRequest;
import com.backend.Entities.DTO.SystemStatsGetResponse;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.Payment;
import com.backend.Entities.Domain.User;
import com.backend.Enums.CompanyStatus;
import com.backend.Enums.UserStatus;
import com.backend.Exceptions.AdminService.AdminCannotUpdateStatus;
import com.backend.Exceptions.AdminService.AlreadyApproved;
import com.backend.Exceptions.AdminService.AlreadyRejected;
import com.backend.Exceptions.AdminService.CannotChangeToPending;
import com.backend.Exceptions.AdminService.CompanyNotFound;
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
import jakarta.servlet.http.HttpServletRequest;

import java.time.Instant;
import java.util.List;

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
    public ResponseEntity<?> approveCompany(@PathVariable int companyId, HttpServletRequest detailed) {
        try {
            adminService.approveCompany(companyId);
            return ResponseEntity.ok("Đã duyệt hồ sơ doanh nghiệp");
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu duyệt công ty {} không thành công do {}, vị trí: {}", companyId, e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể xét duyệt hồ sơ doanh nghiệp do " + e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu duyệt công ty {} không thành công do {}, Stacktrace: ", companyId, e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @PutMapping("/companies/{companyId}/reject")
    public ResponseEntity<?> rejectCompany(@PathVariable int companyId, HttpServletRequest detailed) {
        try {
            adminService.rejectCompany(companyId);
            return ResponseEntity.ok("Đã từ chối hồ sơ doanh nghiệp");
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu từ chối công ty {} không thành công do {}, vị trí: {}", companyId, e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể xét duyệt hồ sơ doanh nghiệp do " + e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu từ chối công ty {} không thành công do {}, Stacktrace: ", companyId, e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(adminService.getSystemUsers());
    }

    @PutMapping("/users/{id}/status")
    public ResponseEntity<?> changeUserStatus(@RequestBody updateUserStatusRequest request, @PathVariable int id, HttpServletRequest detailed) {
        try {
            UserStatus parsedStatus = null;
            try {
                parsedStatus = UserStatus.valueOf(request.getStatus().toLowerCase());
            } catch (Exception e) {
                log.error("bat loi " + e.getMessage());
                throw new BusinessException("yêu cầu không hợp lệ");
            }
            adminService.changeUserStatus(id, parsedStatus);
            return ResponseEntity.ok("Đã cập nhật trạng thái tài khoản");
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu cập nhật trạng thái tài khoản {} không thành công do {}, vị trí: {}", id, e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể cập nhật trạng thái người dùng do " + e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu cập nhật trạng thái tài khoản {} không thành công do {}, Stacktrace: ", id, e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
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
    public ResponseEntity<?> delete(@PathVariable int jobId, @AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try {
            jobService.DeleteJob(jobId, user);
            return ResponseEntity.ok("Xóa công việc thành công");
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu xóa công việc {} không thành công do {}, vị trí: {}", jobId, e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể xóa công việc do " + e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu xóa công việc {} không thành công do {}, Stacktrace: ", jobId, e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/companies")
    public ResponseEntity<?> getCompaniesWithFilter(@RequestParam(required = false) String status, HttpServletRequest detailed) {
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
            if(!e.isLogged) log.error("Yêu cầu lấy danh sách công ty không thành công do {}, vị trí: {}", e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể lấy danh sách công ty do " + e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu lấy danh sách công ty không thành công do {}, Stacktrace: ", e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/categories")
    public ResponseEntity<?> getAllCategories() {
        return ResponseEntity.ok(categoryService.ReadAllCategories());
    }

    @PostMapping("/categories")
    public ResponseEntity<?> createNewCategory(@RequestBody CategoryPostRequest request, HttpServletRequest detailed) {
        try {
            if (request.name() == null || request.name().isBlank()) throw new BusinessException("Vui lòng nhập tên ngành nghề.");
            var category = categoryService.CreateCategory(request.name());
            return ResponseEntity.status(201).body(java.util.Map.of("message", "Đã thêm ngành nghề mới.", "id", category.getId()));

        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu tạo danh mục công việc không thành công do {}, vị trí: {}", e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể tạo danh mục công việc do " + e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu tạo danh mục công việc không thành công do {}, Stacktrace: ", e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @DeleteMapping("/categories/{category_id}")
    public ResponseEntity<?> deleteCategories(@PathVariable Integer category_id, HttpServletRequest detailed) {
        try{
            if (category_id==null||category_id==0) throw new BusinessException("id không hợp lệ");
            categoryService.DeleteCategory(category_id);
            return ResponseEntity.ok("Xóa danh mục công việc thành công");
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu xóa danh mục công việc {} không thành công do {}, vị trí: {}", category_id, e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể xóa danh mục công việc do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu xóa danh mục công việc {} không thành công do {}, Stacktrace: ", category_id, e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/payments")
    public ResponseEntity<?> getAllPayments(@RequestParam(required = false) String status) {
        if (status != null && !status.isBlank()) {
            return ResponseEntity.ok(adminService.getAllPaymentsByStatus(status));
        }
        return ResponseEntity.ok(adminService.getAllPayments());
    }

    @GetMapping("/revenue")
    public ResponseEntity<?> getRevenue() {
        return ResponseEntity.ok(adminService.getRevenue());
    }

    @PutMapping("/payments/{paymentId}/approve")
    public ResponseEntity<?> approvePayment(@PathVariable Integer paymentId) {
        try{
            Payment payment = adminService.approvePayment(paymentId);
            return ResponseEntity.ok(STR."Đã xác nhận thanh toán và kích hoạt gói \{payment.getPaymentPackage().getName().toLowerCase()} cho công ty \{payment.getPaymentCompany().getCompanyName()}.");
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu xét duyệt giao dịch với id {} không thành công do {}, vị trí: {}", paymentId, e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể chấp thuận giao dịch do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("êu cầu xét duyệt giao dịch với id {} không thành công do {}, Stacktrace: ", paymentId, e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @PutMapping("/payments/{paymentId}/reject")
    public ResponseEntity<?> rejectPayment(@PathVariable Integer paymentId) {
        try{
            Payment payment = adminService.rejectPayment(paymentId);
            return ResponseEntity.ok(STR."Đã từ chối giao dịch cho \{payment.getPaymentCompany().getCompanyName()}.");
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu từ chối giao dịch với id {} không thành công do {}, vị trí: {}", paymentId, e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể từ chối giao dịch do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu từ chối giao dịch với id {} không thành công do {}, Stacktrace: ", paymentId, e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }
}

@Getter
@Setter
class updateUserStatusRequest{
    String status;
}