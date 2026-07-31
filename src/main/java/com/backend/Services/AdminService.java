package com.backend.Services;

import com.backend.Entities.DTO.*;
import com.backend.Entities.Domain.Application;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.Payment;
import com.backend.Entities.Domain.User;
import com.backend.Entities.JPA.ApplicationJPA;
import com.backend.Entities.JPA.CandidateJPA;
import com.backend.Entities.JPA.CompanyJPA;
import com.backend.Entities.JPA.CompanySubscriptionJPA;
import com.backend.Entities.JPA.JobJPA;
import com.backend.Entities.JPA.PaymentJPA;
import com.backend.Enums.*;
import com.backend.Exceptions.AdminService.AdminCannotUpdateStatus;
import com.backend.Exceptions.AdminService.AlreadyApproved;
import com.backend.Exceptions.AdminService.AlreadyRejected;
import com.backend.Exceptions.AdminService.CannotChangeToPending;
import com.backend.Exceptions.AdminService.CompanyNotFound;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.*;
import com.backend.Utilities.Mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final UserJpaRepository userJPARepository;
    private final CandidateJpaRepository candidateJpaRepository;
    private final CompanyJpaRepository companyJpaRepository;
    private final JobJpaRepository jobJpaRepository;
    private final ApplicationJpaRepository applicationJPARepository;
    private final UserMapper userMapper;
    private final CandidateMapper candidateMapper;
    private final CompanyMapper companyMapper;
    private final JobMapper jobMapper;
    private final ApplicationMapper applicationMapper;
    private final PaymentJpaRepository paymentJpaRepository;
    private final PaymentMapper paymentMapper;
    private final BucketService bucketService;
    private final CompanySubscriptionJpaRepository companySubscriptionJpaRepository;
    private final PackageJpaRepository packageJpaRepository;

    @Transactional(readOnly = true)
    public List<PaymentGetResponse> getAllPayments(){
        return paymentJpaRepository.findAllIncludeCompanyNPackage().stream().map(paymentJPA -> new PaymentGetResponse(paymentMapper.toDomain(paymentJPA))).toList();
    }

    public List<PaymentGetResponse> getAllPaymentsByStatus(String status){
        PaymentStatus paymentStatus = PaymentStatus.valueOf(status);
        return paymentJpaRepository.findAllByStatusIncludeCompanyNPackage(paymentStatus).stream().map(paymentJPA -> new PaymentGetResponse(paymentMapper.toDomain(paymentJPA))).toList();
    }

    public SystemStatsGetResponse getSystemStats(){
        SystemStatsGetResponse response = new SystemStatsGetResponse();

        long totalUsers = userJPARepository.count();
        List<CandidateJPA> candidateJPAList = candidateJpaRepository.findAll().stream().toList();
        List<CompanyJPA> companyJPAList = companyJpaRepository.findAll().stream().toList();
        List<JobJPA> jobJPAList = jobJpaRepository.findAll().stream().toList();
        List<ApplicationJPA> applicationJPAList = applicationJPARepository.findAll().stream().toList();

        response.setTotal_users((int) totalUsers);
        response.setTotal_candidates(candidateJPAList.size());
        response.setTotal_companies(companyJPAList.size());
        long totalPendingCompaniesLong = companyJPAList.stream().filter(companyJPA -> companyJPA.getStatus() == CompanyStatus.pending).count();
        response.setPending_companies((int) totalPendingCompaniesLong);
        response.setTotal_jobs(jobJPAList.size());
        long totalActiveJobs = jobJPAList.stream().filter(jobJPA -> jobJPA.getStatus() == JobStatus.active).count();
        response.setActive_jobs((int) totalActiveJobs);
        response.setTotal_applications(applicationJPAList.size());

        return response;
    }
    public void approveCompany(int companyId) throws BusinessException {
        Company targetCompany = companyMapper.toDomain(companyJpaRepository.findById(companyId).orElseThrow(CompanyNotFound::new));
        targetCompany.setCompanyStatus(CompanyStatus.approved);
        companyJpaRepository.save(companyMapper.toJPA(targetCompany));
    }

    @Transactional
    public void rejectCompany(int companyId) throws BusinessException {
        Company targetCompany = companyMapper.toDomain(companyJpaRepository.findById(companyId).orElseThrow(CompanyNotFound::new));
        targetCompany.setCompanyStatus(CompanyStatus.rejected);
        companyJpaRepository.save(companyMapper.toJPA(targetCompany));
    }

    @Transactional(readOnly = true)
    public List<UserGetBasicInfo> getSystemUsers(){
        return userJPARepository.findAll().stream().map(userJPA -> new UserGetBasicInfo(userMapper.toDomain(userJPA))).toList();
    }

    @Transactional
    public void changeUserStatus(int id, UserStatus newStatus) throws BusinessException {
        User targetUser = userMapper.toDomain(userJPARepository.findById(id).orElseThrow(() -> new BusinessException("tài khoản không tồn tại", 404)));
        if (targetUser.getRole()== UserRole.admin) throw new AdminCannotUpdateStatus();
        if (newStatus == UserStatus.pending) throw new CannotChangeToPending();
        targetUser.setStatus(newStatus);
        userJPARepository.save(userMapper.toJPA(targetUser));
    }

    @Transactional(readOnly = true)
    public List<CandidateGetResponse> getSystemCandidates(){
        String domain = bucketService.getDomain();
        return candidateJpaRepository.findAllWithUserEntity().stream().map(candidateJPA -> new CandidateGetResponse(candidateMapper.toDomain(candidateJPA), domain, bucketService.generatePresignedUrl(candidateJPA.getCvUrl()))).toList();
    }

    @Transactional
    public List<JobGetResponse> getSystemJobs(){
        String domain = bucketService.getDomain();
        return jobJpaRepository.getAllWithCompanyCategory().stream().map(jobJPA -> new JobGetResponse(jobMapper.toDomain(jobJPA),companyMapper.toDomain(jobJPA.getCompany()), domain)).toList();
    }

    @Transactional
    public Payment approvePayment(Integer paymentId) throws Exception{
        Payment targetPayment = paymentMapper.toDomain(paymentJpaRepository.findById(paymentId).orElseThrow(() -> new BusinessException("giao dịch này không tồn tại")));
        if (targetPayment.getMethod()!=PaymentMethod.demo){
            if (targetPayment.getStatus().equals(PaymentStatus.completed)&&targetPayment.getPaidAt()!=null) throw new BusinessException("đơn đã được thanh toán từ trước");
            if (targetPayment.getStatus().equals(PaymentStatus.failed)) throw new BusinessException("giao dịch bị từ chối từ trước");
        }
        targetPayment.setStatus(PaymentStatus.completed);
        targetPayment.setPaidAt(Instant.now());
        return paymentMapper.toDomain(paymentJpaRepository.save(paymentMapper.toJPA(targetPayment)));
    }

    @Transactional
    public Payment rejectPayment(Integer paymentId) throws Exception{
        Payment targetPayment = paymentMapper.toDomain(paymentJpaRepository.findById(paymentId).orElseThrow(() -> new BusinessException("giao dịch này không tồn tại")));
        if (targetPayment.getMethod()!=PaymentMethod.demo){
            if (targetPayment.getStatus().equals(PaymentStatus.completed)&&targetPayment.getPaidAt()!=null) throw new BusinessException("đơn đã được thanh toán từ trước");
            if (targetPayment.getStatus().equals(PaymentStatus.failed)) throw new BusinessException("giao dịch bị từ chối từ trước");
        }
        targetPayment.setStatus(PaymentStatus.failed);
        return paymentMapper.toDomain(paymentJpaRepository.save(paymentMapper.toJPA(targetPayment)));
    }

    @Transactional(readOnly = true)
    public RevenueGetResponse getRevenue() {
        RevenueGetResponse response = new RevenueGetResponse();

        List<PaymentJPA> completedPayments = paymentJpaRepository.findAllIncludeCompanyNPackage().stream()
                .filter(p -> p.getStatus() == PaymentStatus.completed)
                .toList();

        response.setTotalRevenue(completedPayments.stream()
                .map(PaymentJPA::getAmount)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));

        java.time.Instant now = java.time.Instant.now();
        java.time.Instant monthStart = now.minus(30, java.time.temporal.ChronoUnit.DAYS);
        response.setMonthRevenue(completedPayments.stream()
                .filter(p -> p.getPaidAt() != null && p.getPaidAt().isAfter(monthStart))
                .map(PaymentJPA::getAmount)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));

        response.setActiveSubscriptions((int) companySubscriptionJpaRepository.findAll().stream()
                .filter(s -> s.getStatus() == SubscriptionStatus.active && s.getExpiresAt().isAfter(now))
                .count());

        response.setPendingPayments((int) paymentJpaRepository.findAll().stream()
                .filter(p -> p.getStatus() == PaymentStatus.pending)
                .count());

        java.util.Map<String, RevenueGetResponse.MonthlyRevenue> monthlyMap = new java.util.LinkedHashMap<>();
        completedPayments.stream()
                .filter(p -> p.getPaidAt() != null && p.getPaidAt().isAfter(now.minus(180, java.time.temporal.ChronoUnit.DAYS)))
                .forEach(p -> {
                    String month = p.getPaidAt().atZone(java.time.ZoneId.systemDefault()).toLocalDate().withDayOfMonth(1).toString();
                    monthlyMap.computeIfAbsent(month, k -> new RevenueGetResponse.MonthlyRevenue(k, java.math.BigDecimal.ZERO, 0));
                    RevenueGetResponse.MonthlyRevenue mr = monthlyMap.get(month);
                    mr.setRevenue(mr.getRevenue().add(p.getAmount()));
                    mr.setCount(mr.getCount() + 1);
                });
        response.setMonthlyRevenue(new java.util.ArrayList<>(monthlyMap.values()));

        java.util.Map<String, RevenueGetResponse.PackageRevenue> packageMap = new java.util.LinkedHashMap<>();
        completedPayments.forEach(p -> {
            String pkgName = p.getPackageField().getName();
            String pkgCode = p.getPackageField().getCode();
            packageMap.computeIfAbsent(pkgCode, k -> new RevenueGetResponse.PackageRevenue(pkgName, pkgCode, 0, java.math.BigDecimal.ZERO));
            RevenueGetResponse.PackageRevenue pr = packageMap.get(pkgCode);
            pr.setRevenue(pr.getRevenue().add(p.getAmount()));
            pr.setCount(pr.getCount() + 1);
        });
        response.setByPackage(new java.util.ArrayList<>(packageMap.values()));

        return response;
    }
}