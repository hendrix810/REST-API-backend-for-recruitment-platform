package com.backend.Services;

import com.backend.Entities.Domain.Company;
import com.backend.Entities.JPA.CompanyJPA;
import com.backend.Entities.JPA.UserJPA;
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

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class CompanyService {
    private final UserJpaRepository userJpaRepository;
    private final CompanyJpaRepository companyJpaRepository;
    private final CompanyMapper companyMapper;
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
        CompanyJPA companyJpa = companyJpaRepository.findByUser_UserId(userId).orElse(null);
        if (companyJpa == null) throw new BusinessException("công ty không tồn tại");

//        UserJPA userJpa = userJpaRepository.findById(userId).orElse(null);
        try {
            return companyMapper.toDomain(companyJpa);
        } catch (Exception e) {
            log.error("Không thể truy vấn dữ liệu do {}",e.getMessage());
            throw new Exception();
        }
    }

    public Company ReadCompanyById(int id) throws Exception {
        CompanyJPA companyJpa = companyJpaRepository.findById(id).orElse(null);
        if (companyJpa == null) throw new BusinessException("công ty không tồn tại");
//        UserJPA userJpa = userJpaRepository.findById(companyJpa.getUser().getUserId()).orElse(null);
        return companyMapper.toDomain(companyJpa);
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

    @Transactional
    public Company UpdateCompany(int userId, String companyName, String taxCode, String description,
                                 String logoUrl, String website, String address, String scale) throws Exception {
        CompanyJPA companyJpa = companyJpaRepository.findByUser_UserId(userId).orElse(null);
        if (companyJpa == null) return null;

        Company domain = new Company();
        domain.setCompanyName(companyName);
        domain.setTaxCode(taxCode);
        domain.setDescription(description);
        domain.setLogoUrl(logoUrl);
        domain.setWebsite(website);
        domain.setAddress(address);
        domain.setScale(scale);
        companyMapper.mergeCompanyJPA(companyJpa, domain);
        companyJpa = companyJpaRepository.save(companyJpa);

        UserJPA userJpa = userJpaRepository.findById(userId).orElse(null);
        try {
            return companyMapper.toDomain(companyJpa);
        } catch (Exception e) {
            log.error("không thể cập nhật công ty do {}",e.getMessage());
            throw new Exception();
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
