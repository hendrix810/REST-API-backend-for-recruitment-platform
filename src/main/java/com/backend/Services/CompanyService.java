package com.backend.Services;

import com.backend.Entities.DTO.CompanyGetPublicResponse;
import com.backend.Entities.DTO.CompanyPatchRequest;
import com.backend.Entities.Domain.*;
import com.backend.Entities.Domain.Package;
import com.backend.Entities.JPA.CompanyJPA;
import com.backend.Entities.JPA.UserJPA;
import com.backend.Enums.CompanyStatus;
import com.backend.Enums.UserRole;
import com.backend.Enums.UserStatus;
import com.backend.Exceptions.BusinessException;
import com.backend.Exceptions.CompanyService.CompanyNotFound;
import com.backend.Exceptions.CompanyService.NotCompany;
import com.backend.Exceptions.PaymentService.PackageNotFound;
import com.backend.Repositories.JPA.CompanyJpaRepository;
import com.backend.Repositories.JPA.CompanySubscriptionJpaRepository;
import com.backend.Repositories.JPA.PackageJpaRepository;
import com.backend.Repositories.JPA.UserJpaRepository;
import com.backend.Utilities.Mapper.CompanyMapper;
import com.backend.Utilities.Mapper.PackageMapper;
import com.backend.Utilities.Mapper.SubscriptionMapper;
import com.backend.Utilities.Mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class CompanyService {
    private final UserJpaRepository userJpaRepository;
    private final CompanyJpaRepository companyJpaRepository;
    private final PaymentsService paymentsService;
    private final CompanyMapper companyMapper;
    private final BucketService bucketService;
    private final UserMapper userMapper;
    private final PackageJpaRepository packageJpaRepository;
    private final PackageMapper packageMapper;
    private final SubscriptionMapper subscriptionMapper;
    private final CompanySubscriptionJpaRepository companySubscriptionJpaRepository;

    @Transactional
    public Company CreateCompany(String email, String password, String companyName, String taxCode, String address) throws Exception {
        Company newCompany = new Company(email,password,UserRole.company,UserStatus.pending,companyName);
        newCompany.setTaxCode(taxCode);
        newCompany.setAddress(address);

        UserJPA userJpa = userJpaRepository.saveAndFlush(userMapper.toJPA(newCompany.getUser()));
        CompanyJPA companyJPA = companyMapper.toJPA(newCompany);
        companyJPA.setUser(userJpa);
        companyJPA = companyJpaRepository.saveAndFlush(companyJPA);

        return companyMapper.toDomain(companyJPA);
    }

    public Company ReadCompanyByUserId(int userId) throws CompanyNotFound, NotCompany {
        UserJPA userJpa = userJpaRepository.findById(userId).orElseThrow(CompanyNotFound::new);
        if (userJpa.getRole() != UserRole.company) throw new NotCompany();
        return companyMapper.toDomain(companyJpaRepository.findByUser_UserId(userId).orElseThrow(CompanyNotFound::new));
    }

    public Company ReadCompanyById(int id) throws CompanyNotFound {
        CompanyJPA companyJpa = companyJpaRepository.findById(id).orElseThrow(CompanyNotFound::new);
        return companyMapper.toDomain(companyJpa);
    }

    public Company ReadPublicCompanyById(int id) throws CompanyNotFound, BusinessException {
        Company targetCompany = companyMapper.toDomain(companyJpaRepository.findById(id).orElseThrow(CompanyNotFound::new));
        if (targetCompany.getCompanyStatus()!=CompanyStatus.approved) throw new BusinessException("công ty này chưa được phép hoạt động", 403);
        return targetCompany;
    }

    public List<Company> ReadAllCompanies() {
        return companyJpaRepository.findAll().stream().map(companyMapper::toDomain).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CompanyGetPublicResponse> getCompaniesWithFilter(){
        String domain = bucketService.getDomain();
        return companyJpaRepository.findAllWithUser().stream().map(companyJPA -> new CompanyGetPublicResponse(companyMapper.toDomain(companyJPA), domain)).toList();
    }
    @Transactional(readOnly = true)
    public List<CompanyGetPublicResponse> getCompaniesWithFilter(CompanyStatus filterStatus){
        String domain = bucketService.getDomain();
        return companyJpaRepository.findAllByStatus(filterStatus).stream().map(companyJPA -> new CompanyGetPublicResponse(companyMapper.toDomain(companyJPA), domain)).toList();
    }

    @Transactional
    public Company UpdateCompany(User user, CompanyPatchRequest request) throws CompanyNotFound {
        Company company = companyMapper.toDomain(companyJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(CompanyNotFound::new));

        if (request.isScaleProvided()) company.setScale(request.getScale());
        if (request.isCompanyNameProvided()) company.setCompanyName(request.getCompanyName());
        if (request.isAddressProvided()) company.setAddress(request.getAddress());
        if (request.isDescriptionProvided()) company.setDescription(request.getDescription());
        if (request.isTaxCodeProvided()) company.setTaxCode(request.getTaxCode());
        if (request.isWebsiteProvided()) company.setWebsite(request.getWebsite());

        CompanyJPA companyJpa = companyJpaRepository.saveAndFlush(companyMapper.toJPA(company));
        return companyMapper.toDomain(companyJpa);
    }

    public String uploadCandidateAvatar(User user, MultipartFile file) throws NotCompany, BusinessException, IOException {
        if (user.getRole()!=UserRole.company) throw new NotCompany();
        if (file==null) throw new BusinessException("không có ảnh để upload", 400);
        Company requestCompany = companyMapper.toDomain(companyJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(NotCompany::new));
        requestCompany.setLogoUrl(bucketService.uploadAvatar(file,requestCompany));
        companyJpaRepository.saveAndFlush(companyMapper.toJPA(requestCompany));
        return bucketService.getDomain()+requestCompany.getLogoUrl();
    }

    @Transactional
    public void DeleteCompany(int userId) {
        CompanyJPA companyJpa = companyJpaRepository.findByUser_UserId(userId).orElse(null);
        if (companyJpa != null) {
            companyJpaRepository.deleteById(companyJpa.getId());
            userJpaRepository.deleteById(userId);
        }
    }
}