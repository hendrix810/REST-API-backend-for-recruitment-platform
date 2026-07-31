package com.backend.Entities.Domain;

import com.backend.Enums.CompanyStatus;
import com.backend.Enums.PaymentStatus;
import com.backend.Enums.SubscriptionStatus;
import com.backend.Exceptions.BusinessException;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class Subscription {
    private int id;
    private Company company;
    private Package requestPackage;
    private Integer paymentId;
    private Instant startedAt;
    private Instant expiresAt;
    private int jobPostsUsed;
    private int vipPostsUsed;
    private int cvViewsUsed;
    private SubscriptionStatus status;

    public Subscription() {
    }
    public Subscription(Company company, Package requestPackage) throws Exception {
        if (requestPackage.getPrice().equals(BigDecimal.ZERO)){
            this.company = company;
            this.requestPackage = requestPackage;
            this.paymentId = null;
            this.startedAt = Instant.now();
            this.expiresAt = Instant.now().plusSeconds(requestPackage.getDurationDays()* 86400L);
            this.status = SubscriptionStatus.active;
        }else if (company.getCompanyStatus().equals(CompanyStatus.pending)) throw new BusinessException("công ty chưa được duyệt");
    }

    public Subscription(Company company, Package requestPackage, Payment payment) throws Exception {
        this.company = company;
        this.requestPackage = requestPackage;
        //Set paymentId cần payment lấy từ repository (đã lưu trong db)
        if (payment.getId()!=0) this.paymentId = payment.getId();
        else throw new Exception("payment object này không có id, vui lòng sửa code để truyền vào một payment object được lấy repository");
        this.startedAt = payment.getPaidAt();

        // Số ngày của gói * số giây trong một ngày
        if (payment.getPaidAt()!=null) this.expiresAt = payment.getPaidAt().plusSeconds(requestPackage.getDurationDays() * 86400L);
        else{
            if(payment.getStatus() == PaymentStatus.completed) throw new Exception("payment object này chưa có value paid_at");
            else throw new BusinessException("giao dịch này chưa được thanh toán");
        }
        this.status = SubscriptionStatus.active;
    }
}
