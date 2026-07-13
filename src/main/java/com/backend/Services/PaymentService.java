package com.backend.Services;

import com.backend.Entities.DTO.PackageGetResponse;
import com.backend.Entities.DTO.PackagePurchaseRequest;
import com.backend.Entities.DTO.PackagePurchaseResponse;
import com.backend.Entities.Domain.*;
import com.backend.Entities.Domain.Package;
import com.backend.Entities.JPA.PaymentJPA;
import com.backend.Enums.CompanyStatus;
import com.backend.Enums.PaymentMethod;
import com.backend.Enums.PaymentStatus;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.CompanyJpaRepository;
import com.backend.Repositories.JPA.CompanySubscriptionJpaRepository;
import com.backend.Repositories.JPA.PackageJpaRepository;
import com.backend.Repositories.JPA.PaymentJpaRepository;
import com.backend.Utilities.Mapper.CompanyMapper;
import com.backend.Utilities.Mapper.PackageMapper;
import com.backend.Utilities.Mapper.PaymentMapper;
import com.backend.Utilities.Mapper.SubscriptionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    private final CompanySubscriptionJpaRepository companySubscriptionJpaRepository;
    private final PackageJpaRepository packageJpaRepository;
    private final PackageMapper packageMapper;
    private final SubscriptionMapper subscriptionMapper;
    private final CompanyMapper companyMapper;
    private final PaymentMapper paymentMapper;
    private final CompanyJpaRepository companyJpaRepository;
    private final PaymentJpaRepository paymentJpaRepository;

    @Transactional(readOnly = true)
    public List<PackageGetResponse> getPackages(){
        return packageJpaRepository.findAll().stream().map(packageJPA -> new PackageGetResponse(packageMapper.toDomain(packageJPA))).toList();
    }

    @Transactional
    public PackagePurchaseResponse purchasePackage(PackagePurchaseRequest request, User user) throws Exception {
        Company requestCompany = companyMapper.toDomain(companyJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(()-> new BusinessException("bạn không có quyền")));
        Package requestPackage = packageMapper.toDomain(packageJpaRepository.findById(request.package_id()).orElseThrow(()-> new BusinessException("gói bạn mua không khả dụng")));
        
        if(requestCompany.getCompanyStatus()!= CompanyStatus.approved) throw new BusinessException("bạn không có thẩm quyền");
        if(!requestPackage.isActive()) throw new BusinessException("gói "+requestPackage.getName()+" hiện không khả dụng");

        if(requestPackage.getCode().equalsIgnoreCase("free")||requestPackage.getPrice().equals(BigDecimal.valueOf(0.0))) throw new BusinessException("gói free không cần mua");

        PaymentMethod method;
        try {
            method = PaymentMethod.valueOf(request.payment_method().toLowerCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("yêu cầu không hợp lệ");
        }

        String newTransactionCode = "JL"+ Instant.now().toEpochMilli() + ThreadLocalRandom.current().nextInt(1000,9999);

        Payment newPaymentRequest = new Payment(requestPackage, requestCompany, method, newTransactionCode);

        try {
            if (newPaymentRequest.getMethod() != PaymentMethod.demo) {
                System.out.println(newPaymentRequest.getAmount());
                Payment savedPayment = paymentMapper.toDomain(paymentJpaRepository.saveAndFlush(paymentMapper.toJPA(newPaymentRequest)));
                return new PackagePurchaseResponse(savedPayment);
            } else {
                newPaymentRequest.setStatus(PaymentStatus.completed);
                Payment savedPayment = paymentMapper.toDomain(paymentJpaRepository.saveAndFlush(paymentMapper.toJPA(newPaymentRequest)));
                Subscription newSubscription = subscriptionMapper.toDomain(companySubscriptionJpaRepository.save(subscriptionMapper.toJPA(new Subscription(requestCompany, requestPackage, savedPayment),savedPayment)));
                return new PackagePurchaseResponse(savedPayment,newSubscription);
            }
        } catch (BusinessException e){
            throw new BusinessException(e.getMessage());
        } catch (Exception e) {
            log.error("Yêu cầu mua gói thất bại do "+e.getMessage());
            throw new Exception();
        }
    }
}
