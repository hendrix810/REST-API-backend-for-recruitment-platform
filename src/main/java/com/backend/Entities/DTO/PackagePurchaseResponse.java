package com.backend.Entities.DTO;

import com.backend.Entities.Domain.Payment;
import com.backend.Entities.Domain.Subscription;
import com.backend.Enums.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
public class PackagePurchaseResponse {
    private final int payment_id;
    private final String message;
    private final String transaction_code;
    private final PaymentStatus status;
    private final Integer subscription_id;
    private final BankInfo bank_info;

    public PackagePurchaseResponse(Payment payment) {
        this.payment_id = payment.getId();
        this.message = "Đã tạo đơn thanh toán, vui lòng chuyển khoản theo thông tin dưới đây";
        this.transaction_code = payment.getTransactionCode();
        this.status = payment.getStatus();
        this.subscription_id = null;
        this.bank_info = new BankInfo(payment);
    }

    public PackagePurchaseResponse(Payment payment, Subscription subscription) {
        this.payment_id = payment.getId();
        this.message = "Đã kích hoạt gói "+payment.getPaymentPackage().getName()+" thành công!, gói có hiệu lực trong "+payment.getPaymentPackage().getDurationDays()+" ngày";
        this.transaction_code = payment.getTransactionCode();
        this.status = payment.getStatus();
        this.subscription_id = subscription.getId();
        this.bank_info = null;
    }
}
