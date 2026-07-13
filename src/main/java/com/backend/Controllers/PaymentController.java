package com.backend.Controllers;

import com.backend.Entities.DTO.PackagePurchaseRequest;
import com.backend.Entities.Domain.User;
import com.backend.Exceptions.BusinessException;
import com.backend.Services.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<?> purchasePackage(@RequestBody PackagePurchaseRequest request, @AuthenticationPrincipal User user) {
        try{
            return ResponseEntity.ok(paymentService.purchasePackage(request,user));
        } catch (BusinessException e) {
            return new ResponseEntity<>("Không thể mua gói do "+e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e) {
            log.error(e.getMessage());
            return new ResponseEntity<>("Loõi servẻ", HttpStatusCode.valueOf(500));
        }
    }
}
