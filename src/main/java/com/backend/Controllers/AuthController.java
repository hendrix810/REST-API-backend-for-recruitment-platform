package com.backend.Controllers;

import com.backend.Entities.DTO.*;
import com.backend.Entities.DTO.AuthControllerDTOs.AuthResponse;
import com.backend.Entities.DTO.AuthControllerDTOs.InfoResponse;
import com.backend.Entities.Domain.User;
import com.backend.Entities.JPA.CandidateJPA;
import com.backend.Entities.JPA.CompanyJPA;
import com.backend.Enums.UserOauthProvider;
import com.backend.Exceptions.AuthController.AccountBanned;
import com.backend.Exceptions.AuthController.AccountNotExited;
import com.backend.Exceptions.AuthController.InvalidCredential;
import com.backend.Exceptions.BadRequest;
import com.backend.Services.CandidateService;
import com.backend.Services.CompanyService;
import com.backend.Enums.UserRole;
import com.backend.Exceptions.BusinessException;
import com.backend.Services.AuthService;
import com.backend.Services.UserService;
import com.backend.Utilities.JwtUtil;
import com.backend.Utilities.Mapper.CandidateMapper;
import com.backend.Utilities.Mapper.CompanyMapper;
import com.backend.Utilities.Validator;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@Slf4j
@RequestMapping("/auth")
@RequiredArgsConstructor
class AuthController {
    @Autowired
    private final Environment environment;
    private final AuthService authService;
    private final CompanyService companyService;
    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final CandidateService candidateService;
    private final CandidateMapper candidateMapper;
    private final CompanyMapper companyMapper;

    @PostMapping("/login")
    public ResponseEntity<?> Login(@RequestBody LoginRequest request, HttpServletRequest detailed) {
        try {
            if (request.email()==null) throw new BusinessException("trường email không được để trống");
            if (request.password()==null) throw new BusinessException("trường password không được để trống");

            Validator.isEmailValid(request.email());

            AuthResponse response = authService.login(request, detailed.getRemoteAddr());
            return ResponseEntity.ok().header("Authorization","Bearer "+response.token()).body(response);

        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu đăng nhập của {} không thành công do {}, vị trí: {}",detailed.getRemoteAddr(),e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Đăng nhập không thành công do "+e.getMessage(),HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu đăng nhập của {} không thành công do {}, Stacktrace: ",detailed.getRemoteAddr(),e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server",HttpStatusCode.valueOf(500));
        }
    }

    @PostMapping("/register/candidate")
    public ResponseEntity<?> postCandidate(@RequestBody CandidateRegisterRequest request, HttpServletRequest detailed) {
        try {
            if (request.terms_accepted() == null || !request.terms_accepted()) throw new BusinessException("bạn cần đồng ý với Điều khoản sử dụng trước khi đăng ký");
            Validator.isEmailValid(request.email());
            Validator.isPasswordValid(request.password());
            Validator.isFullNameValid(request.full_name());

            AuthResponse response = authService.signupCandidate(request, detailed.getRemoteAddr());
            return ResponseEntity.status(201).header("Authorization","Bearer "+response.token()).body(response);
        } catch(BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu đăng ký của {} không thành công do {}, vị trí: {}",detailed.getRemoteAddr(),e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Đăng ký không thành công do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu đăng ký của {} không thành công do {}, Stacktrace: ",detailed.getRemoteAddr(),e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @PostMapping("/register/company")
    public ResponseEntity<?> postCompany(@RequestBody CompanyRegisterRequest value, HttpServletRequest detailed) {
        try {
            if (value.terms_accepted() == null || !value.terms_accepted()) throw new BusinessException("bạn cần đồng ý với Điều khoản sử dụng trước khi đăng ký");
            Validator.isEmailValid(value.email());
            Validator.isPasswordValid(value.password());
            Validator.isCompanyNameValid(value.company_name());

            AuthResponse response = authService.signupCompany(value);

            return ResponseEntity.status(201).header("Authorization","Bearer "+response.token()).body(response);
        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu đăng ký của {} không thành công do {}, vị trí: {}",detailed.getRemoteAddr(),e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Đăng ký không thành công do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu đăng ký của {} không thành công do {}, Stacktrace: ",detailed.getRemoteAddr(),e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getInfo(@AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try {
                if(user==null) throw new AccountNotExited();

                CandidateJPA canInfo = null;
                CompanyJPA comInfo = null;

                if (user.getRole().equals(UserRole.candidate)) {
                    canInfo = candidateMapper.toJPA(candidateService.ReadCandidateByUserId(user.getUserId()));
                    canInfo.setUser(null);
                    return ResponseEntity.ok(new InfoResponse<CandidateJPA>(user,canInfo));
                } else if (user.getRole().equals(UserRole.company)) {
                    comInfo = companyMapper.toJPA(companyService.ReadCompanyByUserId((user.getUserId())));
                    comInfo.setUser(null);
                    return ResponseEntity.ok(new InfoResponse<CompanyJPA>(user,comInfo));
                } else {
                    throw new BadRequest();
                }

        } catch (BusinessException e){
            if(!e.isLogged) log.error("Yêu cầu lấy thông tin của {} không thành công do {}, vị trí: {}",detailed.getRemoteAddr(),e.getMessage(),e.getLocation());
            return new ResponseEntity<>("Không thể lấy thông tin do "+e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu lấy thông tin của {} không thành công do {}, Stacktrace: ",detailed.getRemoteAddr(),e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/providers")
    public ResponseEntity<?> getProviders() {
        LinkedHashMap<String, Boolean> result = new LinkedHashMap<>();
        ArrayList<String> currentProviders = Arrays.stream(UserOauthProvider.values()).map(UserOauthProvider::toString).collect(Collectors.toCollection(ArrayList::new));
        for(String provider:currentProviders){
            String clientId = environment.getProperty("spring.security.oauth2.client.registration."+provider+".client-id");
            String clientSecret = environment.getProperty("spring.security.oauth2.client.registration."+provider+".client-secret");
            boolean value = (clientId != null && !clientId.isBlank()) &&
                    (clientSecret != null && !clientSecret.isBlank()) &&
                    (clientId.length() > 2 && clientSecret.length() > 2);
            result.put(provider, value);
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request, HttpServletRequest detailed) {
        try {
            if (request.email() == null) throw new BusinessException("trường email không được để trống");
            Validator.isEmailValid(request.email());
            authService.forgotPassword(request.email());
            return ResponseEntity.ok(Map.of("message", "Nếu email tồn tại trong hệ thống, JobLink đã tạo hướng dẫn đặt lại mật khẩu."));
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu quên mật khẩu của {} không thành công do {}, vị trí: {}", detailed.getRemoteAddr(), e.getMessage(), e.getLocation());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu quên mật khẩu của {} không thành công do {}, Stacktrace: ", detailed.getRemoteAddr(), e.getMessage(), e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request, HttpServletRequest detailed) {
        try {
            if (request.token() == null) throw new BusinessException("trường token không được để trống");
            if (request.password() == null) throw new BusinessException("trường password không được để trống");
            Validator.isPasswordValid(request.password());
            authService.resetPassword(request.token(), request.password());
            return ResponseEntity.ok(Map.of("message", "Cập nhật mật khẩu thành công."));
        } catch (BusinessException e) {
            if(!e.isLogged) log.error("Yêu cầu đặt lại mật khẩu của {} không thành công do {}, vị trí: {}", detailed.getRemoteAddr(), e.getMessage(), e.getLocation());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu đặt lại mật khẩu của {} không thành công do {}, Stacktrace: ", detailed.getRemoteAddr(), e.getMessage(), e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/google")
    public ResponseEntity<?> googleAuth() {
        String clientId = environment.getProperty("spring.security.oauth2.client.registration.google.client-id");
        if (clientId == null || clientId.isBlank() || clientId.length() <= 2) {
            return ResponseEntity.status(302).header("Location", "/login.html?error=provider_not_configured").build();
        }
        return ResponseEntity.status(302).header("Location", "/oauth2/authorization/google").build();
    }

    @GetMapping("/google/callback")
    public ResponseEntity<?> googleCallback(@RequestParam(required = false) String code, @RequestParam(required = false) String error) {
        if (error != null) {
            return ResponseEntity.status(302).header("Location", "/login.html?error=oauth_failed").build();
        }
        return ResponseEntity.status(302).header("Location", "/login.html?error=oauth_callback_missing").build();
    }

    @GetMapping("/github")
    public ResponseEntity<?> githubAuth() {
        String clientId = environment.getProperty("spring.security.oauth2.client.registration.github.client-id");
        if (clientId == null || clientId.isBlank() || clientId.length() <= 2) {
            return ResponseEntity.status(302).header("Location", "/login.html?error=provider_not_configured").build();
        }
        return ResponseEntity.status(302).header("Location", "/oauth2/authorization/github").build();
    }

    @GetMapping("/github/callback")
    public ResponseEntity<?> githubCallback(@RequestParam(required = false) String code, @RequestParam(required = false) String error) {
        if (error != null) {
            return ResponseEntity.status(302).header("Location", "/login.html?error=oauth_failed").build();
        }
        return ResponseEntity.status(302).header("Location", "/login.html?error=oauth_callback_missing").build();
    }

    @GetMapping("/facebook")
    public ResponseEntity<?> facebookAuth() {
        String clientId = environment.getProperty("spring.security.oauth2.client.registration.facebook.client-id");
        if (clientId == null || clientId.isBlank() || clientId.length() <= 2) {
            return ResponseEntity.status(302).header("Location", "/login.html?error=provider_not_configured").build();
        }
        return ResponseEntity.status(302).header("Location", "/oauth2/authorization/facebook").build();
    }

    @GetMapping("/facebook/callback")
    public ResponseEntity<?> facebookCallback(@RequestParam(required = false) String code, @RequestParam(required = false) String error) {
        if (error != null) {
            return ResponseEntity.status(302).header("Location", "/login.html?error=oauth_failed").build();
        }
        return ResponseEntity.status(302).header("Location", "/login.html?error=oauth_callback_missing").build();
    }
}