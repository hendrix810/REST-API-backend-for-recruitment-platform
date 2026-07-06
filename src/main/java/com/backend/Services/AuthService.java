package com.backend.Services;

import com.backend.Entities.DTO.AuthResponse;
import com.backend.Entities.DTO.CandidateRegisterRequest;
import com.backend.Entities.DTO.CompanyRegisterRequest;
import com.backend.Entities.DTO.LoginRequest;
import com.backend.Entities.Domain.Candidate;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.User;
import com.backend.Entities.JPA.CandidateJPA;
import com.backend.Enums.UserRole;
import com.backend.Enums.UserStatus;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.CandidateJpaRepository;
import com.backend.Repositories.JPA.CompanyJpaRepository;
import com.backend.Repositories.JPA.UserJpaRepository;
import com.backend.Utilities.Mapper.CandidateMapper;
import com.backend.Utilities.Mapper.CompanyMapper;
import com.backend.Utilities.JwtUtil;
import com.backend.Utilities.Mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {
    private final UserJpaRepository userJpaRepository;
    private final CandidateService candidateService;
    private final CompanyService companyService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;

    public AuthResponse login(LoginRequest request) throws Exception {
        User currAccount = userMapper.toDomain(userJpaRepository.findByEmail(request.email()).orElseThrow(() -> new BusinessException("email hoặc password sai")));
        if (!passwordEncoder.matches(request.password(), currAccount.getPassword())) throw new BusinessException("email hoặc password sai");
        if (currAccount.getStatus() == UserStatus.banned) throw new BusinessException("tài khoản đã bị cấm truy cập");

        String token = jwtUtil.generateToken(currAccount);

        return new AuthResponse(token, currAccount);
    }

//    @Transactional
//    public void signup(RegisterRequest request) throws Exception {
//        UserRole role;
//        if (userJpaRepository.existsByEmail(request.email())) {throw new BusinessException("email đã tồn tại");}
//
//        try {
//            role = UserRole.valueOf(request.role());
//        } catch (IllegalArgumentException e) {
//            throw new BusinessException("chức danh không hợp lệ, chỉ có thể là candidate hoặc company");
//        }
//        if (role == UserRole.admin) {
//            throw new BusinessException("không được phép đăng ký với chức danh admin");
//        }
//
//        String hashedPassword = passwordEncoder.encode(request.password());
//
//        if (role == UserRole.candidate) {
//            Candidate newCandidate = candidateService.CreateCandidate(request.email(), hashedPassword, request.fullName());
//        } else {
//            Company newCompany = companyService.CreateCompany(request.email(), hashedPassword, request.fullName(), null, null);
//        }
//    }
//
//    public void logout() {
//        // JWT is stateless; token invalidation should be handled client-side
//    }

    @Transactional
    public AuthResponse signupCandidate(CandidateRegisterRequest request) throws Exception {
        if (userJpaRepository.existsByEmail(request.email())) {
            throw new BusinessException("email đã tồn tại");
        }

        String hashedPassword = passwordEncoder.encode(request.password());
        Candidate candidate = candidateService.CreateCandidate(request.email(), hashedPassword, request.fullname());

        User newAccountInfo = userMapper.toDomain(userJpaRepository.findById(candidate.getUserId()).orElse(null));

        if (newAccountInfo == null) throw new Exception();

        String token = jwtUtil.generateToken(newAccountInfo);

        return new AuthResponse(token, newAccountInfo);
    }

    @Transactional
    public AuthResponse signupCompany(CompanyRegisterRequest request) throws Exception {
        if (userJpaRepository.existsByEmail(request.email())) {
            throw new BusinessException("email đã tồn tại");
        }

        String hashedPassword = passwordEncoder.encode(request.password());
        Company company = companyService.CreateCompany(request.email(), hashedPassword, request.company_name(), request.tax_code(), request.address());

        User newAccountInfo = userMapper.toDomain(userJpaRepository.findById(company.getUserId()).orElse(null));

        if (newAccountInfo == null) throw new Exception();
        String token = jwtUtil.generateToken(newAccountInfo);

        return new AuthResponse(token, company);
    }
}
