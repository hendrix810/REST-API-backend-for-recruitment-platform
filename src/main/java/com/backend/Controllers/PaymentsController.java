package com.backend.Controllers;

import com.backend.Entities.DTO.PackagePurchaseRequest;
import com.backend.Entities.DTO.PaymentsController.SubscriptionGetResponse;
import com.backend.Entities.Domain.User;
import com.backend.Exceptions.BusinessException;
import com.backend.Exceptions.NoPermission;
import com.backend.Services.PaymentsService;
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
@RequestMapping("/payments")
class PaymentsController {
    private final PaymentsService paymentService;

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
            return new ResponseEntity<>(STR."Không thể mua gói do \{e.getMessage()}", HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu mua gói của {} không thành công do {}, Stacktrace: ", user.getUserId(), e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/my")
    public ResponseEntity<?> getRequestCompanyPayment(@AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try{
            if (user==null) throw new NoPermission();
            return ResponseEntity.ok(paymentService.getMyPayments(user));
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu lấy giao dịch của ip {} không thành công do {}, vị trí: {}", detailed.getRemoteAddr(), e.getMessage(),e.getLocation());
            return new ResponseEntity<>(STR."Không thể mua gói do \{e.getMessage()}", HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu lấy giao dịch của ip {} không thành công do {}, Stacktrace: ", detailed.getRemoteAddr(), e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/subscription")
    public ResponseEntity<?> getMySubscription(@AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try{
            if (user==null) throw new NoPermission();
            return ResponseEntity.ok(new SubscriptionGetResponse(paymentService.getCompanySubscription(user)));
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu lấy gói đăng ký của ip {} không thành công do {}, vị trí: {}", detailed.getRemoteAddr(), e.getMessage(),e.getLocation());
            return new ResponseEntity<>(STR."Không thể lấy gói đăng ký do \{e.getMessage()}", HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu lấy gói đăng ký của ip {} không thành công do {}, Stacktrace: ", detailed.getRemoteAddr(), e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<?> getAllPayments(@AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try{
            if (user==null) throw new NoPermission();
            return ResponseEntity.ok(paymentService.getMySubscriptions(user));
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu lấy lịch sử giao dịch của ip {} không thành công do {}, vị trí: {}", detailed.getRemoteAddr(), e.getMessage(),e.getLocation());
            return new ResponseEntity<>(STR."Không thể lấy lịch sử giao dịch do \{e.getMessage()}", HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu lấy lịch sử giao dịch của ip {} không thành công do {}, Stacktrace: ", detailed.getRemoteAddr(), e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }
}