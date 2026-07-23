package com.backend.Controllers;

import com.backend.Entities.DTO.PackagePurchaseRequest;
import com.backend.Entities.DTO.PackagePurchaseResponse;
import com.backend.Entities.Domain.User;
import com.backend.Exceptions.BusinessException;
import com.backend.Exceptions.PaymentService.PackageNotFound;
import com.backend.Services.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/payment")
class PaymentController {
    private final PaymentService paymentService;

    @GetMapping("/packages")
    public ResponseEntity<?> getAllPackages() {
        return ResponseEntity.ok(paymentService.getPackages());
    }

    @PostMapping("/purchase")
    public ResponseEntity<?> purchasePackage(@RequestBody PackagePurchaseRequest request, @AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try{
            return ResponseEntity.ok(paymentService.purchasePackage(request,user));
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu mua gói của {} không thành công do {}, vị trí: {}", user.getUserId(), e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể mua gói do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu mua gói của {} không thành công do {}, Stacktrace: ", user.getUserId(), e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }
}