package com.backend.Controllers;

import com.backend.Entities.DTO.BankInfo;
import com.backend.Entities.DTO.PackagePurchaseRequest;
import com.backend.Entities.DTO.PaymentsController.SubscriptionGetResponse;
import com.backend.Entities.Domain.Subscription;
import com.backend.Entities.Domain.User;
import com.backend.Exceptions.BusinessException;
import com.backend.Exceptions.NoPermission;
import com.backend.Services.PaymentsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/payments")
class PaymentsController {
    private final PaymentsService paymentService;

    @Value("${bankinfo.bank:MB Bank}")
    private String bankName;

    @Value("${bankinfo.account-name:CONG TY TNHH JOBLINK}")
    private String accountName;

    @Value("${bankinfo.account-number:0123456789}")
    private String accountNumber;

    @GetMapping("/packages")
    public ResponseEntity<?> getAllPackages() {
        return ResponseEntity.ok(paymentService.getPackages());
    }

    @GetMapping("/checkout-config")
    public ResponseEntity<?> getCheckoutConfig() {
        return ResponseEntity.ok(Map.of(
                "payment_methods", java.util.List.of("bank_transfer"),
                "terms_version", "2026-07-21",
                "privacy_version", "2026-07-21",
                "payment_window_hours", 24,
                "bank_configured", true,
                "bank", Map.of(
                        "name", bankName,
                        "account_name", accountName,
                        "account_number", accountNumber
                )
        ));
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

    @GetMapping("/{paymentId}")
    public ResponseEntity<?> getPaymentDetail(@PathVariable Integer paymentId, @AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try{
            if (user==null) throw new NoPermission();
            return ResponseEntity.ok(paymentService.getPaymentDetail(paymentId, user));
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu lấy chi tiết giao dịch {} không thành công do {}, vị trí: {}", paymentId, e.getMessage(),e.getLocation());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu lấy chi tiết giao dịch {} không thành công do {}, Stacktrace: ", paymentId, e.getMessage(),e);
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
            Subscription result = paymentService.getCompanySubscription(user);
            if (paymentService.getCompanySubscription(user)==null) return null;
            return ResponseEntity.ok(new SubscriptionGetResponse(result));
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