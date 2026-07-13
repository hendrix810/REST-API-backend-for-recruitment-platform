package com.backend.Entities.Domain;

import com.backend.Enums.PaymentMethod;
import com.backend.Enums.PaymentStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class Payment {
    private int id;
    private Company paymentCompany;
    private Package paymentPackage;
    private BigDecimal amount;
    private PaymentStatus status;
    private PaymentMethod method;
    private String transactionCode;
    private String note;
    private Instant paidAt;
    private Instant createdAt;

    public Payment(Package requestPackage, Company requestCompany, PaymentMethod method, String transactionCode) {
        this.paymentPackage = requestPackage;
        this.paymentCompany = requestCompany;
        this.method = method;
        this.transactionCode = transactionCode;
        this.createdAt = Instant.now();

        if(this.method==PaymentMethod.demo){
            this.status = PaymentStatus.completed;
            this.paidAt = this.createdAt;
        }

        else this.status = PaymentStatus.pending;

        this.amount = requestPackage.getPrice();
    }

    public Payment(int id, Company paymentCompany, Package paymentPackage, BigDecimal amount, PaymentStatus status, PaymentMethod method, String transactionCode, String note, Instant paidAt, Instant createdAt) {
        this.id = id;
        this.paymentCompany = paymentCompany;
        this.paymentPackage = paymentPackage;
        this.amount = amount;
        this.status = status;
        this.method = method;
        this.transactionCode = transactionCode;
        this.note = note;
        this.paidAt = paidAt;
        this.createdAt = createdAt;
    }
}
