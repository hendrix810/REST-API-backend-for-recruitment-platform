package com.backend.Services;

import com.backend.Entities.DTO.CompanyGetPublicResponse;
import com.backend.Entities.DTO.CompanyPatchRequest;
import com.backend.Entities.Domain.Candidate;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.User;
import com.backend.Entities.JPA.CompanyJPA;
import com.backend.Entities.JPA.UserJPA;
import com.backend.Enums.CompanyStatus;
import com.backend.Enums.UserRole;
import com.backend.Enums.UserStatus;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.CompanyJpaRepository;
import com.backend.Repositories.JPA.UserJpaRepository;
import com.backend.Utilities.Mapper.CompanyMapper;
import com.backend.Utilities.Mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.BufferOverflowException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class CompanyService {
    private final UserJpaRepository userJpaRepository;
    private final CompanyJpaRepository companyJpaRepository;
    private final CompanyMapper companyMapper;
    private final BucketService bucketService;
    private final UserMapper userMapper;

    @Transactional
    public Company CreateCompany(String email, String password, String companyName, String taxCode, String address) throws Exception {
        Company newCompany = new Company(email,password,UserRole.company,UserStatus.pending,companyName);
        assert !taxCode.isEmpty();
        newCompany.setTaxCode(taxCode);
        assert !address.isEmpty();
        newCompany.setAddress(address);

        try {
            UserJPA userJpa = userJpaRepository.saveAndFlush(userMapper.toJPA(newCompany.getUser()));
            System.out.println(userJpa.getUserId());
            CompanyJPA companyJPA = companyMapper.toJPA(newCompany);
            companyJPA.setUser(userJpa);
            System.out.println(companyJPA.getUser().getUserId());
            companyJPA = companyJpaRepository.saveAndFlush(companyJPA);
            System.out.println(companyJPA.getUser().getUserId());


            return companyMapper.toDomain(companyJPA);
        } catch (Exception e) {
            log.error("không thể tạo công ty mới do {}",e.getMessage());
            throw new Exception();
        }
    }

    public Company ReadCompanyByUserId(int userId) throws Exception {
        UserJPA userJpa = userJpaRepository.findById(userId).orElseThrow(() -> new BusinessException("người dùng không tồn tại"));
        if (userJpa.getRole() != UserRole.company) throw new BusinessException("bạn không phải là công ty để thực hiện yêu cầu");
        return companyMapper.toDomain(companyJpaRepository.findByUser_UserId(userId).orElseThrow(() -> new BusinessException("công ty không tồn tại")));
    }

    public Company ReadCompanyById(int id) throws Exception {
        CompanyJPA companyJpa = companyJpaRepository.findById(id).orElseThrow(() -> new BusinessException("công ty không tồn tại"));
        return companyMapper.toDomain(companyJpa);
    }

    public Company ReadPublicCompanyById(int id) throws Exception {
        Company targetCompany = companyMapper.toDomain(companyJpaRepository.findById(id).orElseThrow(() -> new BusinessException("công ty không tồn tại")));
        if (targetCompany.getCompanyStatus()!=CompanyStatus.approved) throw new BusinessException("công ty này chưa được phép hoạt đông");
        return targetCompany;
    }

    public List<Company> ReadAllCompanies() throws Exception {
            return companyJpaRepository.findAll().stream().map(cj -> {
                        try {
                            return companyMapper.toDomain(cj);
                        } catch (Exception e) {
                            log.error("không thể map từ jpa thành domain cho công ty {} do {}",cj.getId(),e.getMessage());
                            throw new RuntimeException();
                        }}).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CompanyGetPublicResponse> getCompaniesWithFilter(){
        return companyJpaRepository.findAllWithUser().stream().map(companyJPA -> new CompanyGetPublicResponse(companyMapper.toDomain(companyJPA))).toList();
    }
    @Transactional(readOnly = true)
    public List<CompanyGetPublicResponse> getCompaniesWithFilter(CompanyStatus filterStatus){
        return companyJpaRepository.findAllByStatus(filterStatus).stream().map(companyJPA -> new CompanyGetPublicResponse(companyMapper.toDomain(companyJPA))).toList();
    }

    @Transactional
    public Company UpdateCompany(User user, CompanyPatchRequest request) throws Exception {
        try {
            Company company = companyMapper.toDomain(companyJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(()->new BusinessException("tải khoản không tồn tại hoặc không phải là công ty")));

            if (request.isScaleProvided()) company.setScale(request.getScale());
            if (request.isCompanyNameProvided()) company.setCompanyName(request.getCompanyName());
            if (request.isAddressProvided()) company.setAddress(request.getAddress());
            if (request.isDescriptionProvided()) company.setDescription(request.getDescription());
            if (request.isTaxCodeProvided()) company.setTaxCode(request.getTaxCode());
            if (request.isWebsiteProvided()) company.setWebsite(request.getWebsite());

            CompanyJPA companyJpa = companyJpaRepository.saveAndFlush(companyMapper.toJPA(company));
            return companyMapper.toDomain(companyJpa);
        } catch (Exception e) {
            log.error("không thể cập nhật công ty do {}",e.getMessage());
            throw new Exception();
        }
    }

    public String uploadCandidateAvatar(User user, MultipartFile file) throws Exception {
        if (user.getRole()!=UserRole.company) throw new BusinessException("bạn không có quyền");
        if (file==null) throw new BusinessException("không có ảnh để upload");
        Company requestCompany = companyMapper.toDomain(companyJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(()->new BusinessException("bạn không có quyền")));
        try {
            requestCompany.setLogoUrl(bucketService.uploadAvatar(file,requestCompany));
            companyJpaRepository.saveAndFlush(companyMapper.toJPA(requestCompany));
            return bucketService.getDomain()+requestCompany.getLogoUrl();
        } catch (Exception e) {
            log.error("Yêu cầu upload avatar không thành công do {}", e.getMessage());
            throw new Exception(e);
        }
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
