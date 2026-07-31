package com.backend.Services;

import com.backend.Entities.DTO.AuthControllerDTOs.AuthResponse;
import com.backend.Entities.DTO.CandidateRegisterRequest;
import com.backend.Entities.DTO.CompanyRegisterRequest;
import com.backend.Entities.DTO.LoginRequest;
import com.backend.Entities.Domain.Candidate;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.User;
import com.backend.Entities.JPA.PasswordResetTokenJPA;
import com.backend.Entities.JPA.UserJPA;
import com.backend.Enums.UserStatus;
import com.backend.Exceptions.AuthController.AccountBanned;
import com.backend.Exceptions.AuthController.AccountNotExited;
import com.backend.Exceptions.AuthController.ExitedEmail;
import com.backend.Exceptions.AuthController.InvalidCredential;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.PasswordResetTokenJpaRepository;
import com.backend.Repositories.JPA.UserJpaRepository;
import com.backend.Utilities.JwtUtil;
import com.backend.Utilities.Mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {
    private final UserJpaRepository userJpaRepository;
    private final PasswordResetTokenJpaRepository passwordResetTokenJpaRepository;
    private final CandidateService candidateService;
    private final CompanyService companyService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;

    public AuthResponse login(LoginRequest request,String ipAddr) throws Exception {
        try {
            User currAccount = userMapper.toDomain(userJpaRepository.findByEmail(request.email()).orElseThrow(AccountNotExited::new));
            if (currAccount.getStatus() == UserStatus.banned) throw new AccountBanned();
            if (!passwordEncoder.matches(request.password(), currAccount.getPassword())) throw new InvalidCredential();

            String token = jwtUtil.generateToken(currAccount);

            return new AuthResponse(token, currAccount);
        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu đăng nhập của {} không thành công do {}",ipAddr,e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Yêu cầu đăng nhập của {} không thành công do {}, Stacktrace: ",ipAddr,e.getMessage(),e);
            throw e;
        }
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
    public AuthResponse signupCandidate(CandidateRegisterRequest request, String remoteAddr) throws Exception {
        if (userJpaRepository.existsByEmail(request.email())) throw new ExitedEmail();

        String hashedPassword = passwordEncoder.encode(request.password());

        Candidate candidate = candidateService.CreateCandidate(request.email(), hashedPassword, request.full_name());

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

    @Transactional
    public void forgotPassword(String email) throws BusinessException {
        if (email == null || email.isBlank()) throw new BusinessException("vui lòng nhập địa chỉ email hợp lệ");
        Optional<UserJPA> userJpaOpt = userJpaRepository.findByEmail(email);
        if (userJpaOpt.isEmpty()) return;

        UserJPA userJpa = userJpaOpt.get();
        passwordResetTokenJpaRepository.findValidByUserId(userJpa.getUserId()).ifPresent(old -> {
            old.setUsedAt(Instant.now());
            passwordResetTokenJpaRepository.save(old);
        });

        String rawToken = generateSecureToken();
        String tokenHash = hashToken(rawToken);

        PasswordResetTokenJPA resetToken = new PasswordResetTokenJPA();
        resetToken.setUser(userJpa);
        resetToken.setTokenHash(tokenHash);
        resetToken.setExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES));
        resetToken.setCreatedAt(Instant.now());
        passwordResetTokenJpaRepository.save(resetToken);

        log.info("Password reset token for {}: {}", userJpa.getEmail(), rawToken);
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) throws BusinessException {
        if (rawToken == null || rawToken.isBlank()) throw new BusinessException("token không hợp lệ");
        if (newPassword == null || newPassword.isBlank()) throw new BusinessException("mật khẩu không được để trống");
        if (rawToken.length() != 64) throw new BusinessException("liên kết đặt lại mật khẩu không hợp lệ hoặc đã hết hạn");

        String tokenHash = hashToken(rawToken);
        PasswordResetTokenJPA resetToken = passwordResetTokenJpaRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BusinessException("liên kết đặt lại mật khẩu không hợp lệ hoặc đã hết hạn"));

        if (resetToken.getUsedAt() != null) throw new BusinessException("liên kết đặt lại mật khẩu đã được sử dụng");
        if (resetToken.getExpiresAt().isBefore(Instant.now())) throw new BusinessException("liên kết đặt lại mật khẩu đã hết hạn");

        UserJPA userJpa = resetToken.getUser();
        userJpa.setPassword(passwordEncoder.encode(newPassword));
        userJpaRepository.save(userJpa);

        resetToken.setUsedAt(Instant.now());
        passwordResetTokenJpaRepository.save(resetToken);
    }

    private String generateSecureToken() {
        byte[] bytes = new byte[32];
        ThreadLocalRandom.current().nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes());
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
