package com.backend.Entities.DTO;

import com.backend.Entities.Domain.Payment;
import com.backend.Enums.PaymentMethod;
import com.backend.Enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentGetResponse (int id, int company_id, int package_id, BigDecimal amount, PaymentStatus status, PaymentMethod payment_method, String transaction_code, String note, Instant paid_at, Instant created_at, String company_name, String email, String package_nam) {
    public PaymentGetResponse(Payment response) {
        this(response.getId(),response.getPaymentCompany().getId(),response.getPaymentPackage().getId(),response.getAmount(),response.getStatus(),response.getMethod(),response.getTransactionCode(),response.getNote(),response.getPaidAt(),response.getCreatedAt(),response.getPaymentCompany().getCompanyName(),response.getPaymentCompany().getEmail(),response.getPaymentPackage().getName());
    }
}
