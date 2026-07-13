package com.backend.Controllers;

import com.backend.Entities.DTO.*;
import com.backend.Entities.Domain.User;
import com.backend.Entities.JPA.CandidateJPA;
import com.backend.Entities.JPA.CompanyJPA;
import com.backend.Enums.UserOauthProvider;
import com.backend.Services.CandidateService;
import com.backend.Services.CompanyService;
import com.backend.Enums.UserRole;
import com.backend.Exceptions.BusinessException;
import com.backend.Services.AuthService;
import com.backend.Services.UserService;
import com.backend.Utilities.JwtUtil;
import com.backend.Utilities.Mapper.CandidateMapper;
import com.backend.Utilities.Mapper.CompanyMapper;
import com.cvmanagement.utilities.Validator;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;

@Controller
@Slf4j
@RequestMapping("/auth")
@RequiredArgsConstructor
class auth {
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
    public ResponseEntity<?> post(@RequestBody LoginRequest request) throws BusinessException {
        try {
            Validator.isEmailValid(request.email());
            Validator.isPasswordValid(request.password());
        } catch (BusinessException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(400));
        }

        AuthResponse response;

        try {
            response = authService.login(request);
        } catch (BusinessException e){
            log.error(e.getMessage());
            return new ResponseEntity<>(e.getMessage(),HttpStatusCode.valueOf(401));
        } catch (Exception e) {
            log.error(e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server",HttpStatusCode.valueOf(500));
        }

        assert response!=null;
        return ResponseEntity.ok().header("Authorization","Bearer "+response.token()).body(response);
    }

    @PostMapping("/register/candidate")
    public ResponseEntity<?> postCandidate(@RequestBody CandidateRegisterRequest value) {
        try {
            Validator.isEmailValid(value.email());
            Validator.isPasswordValid(value.password());
            if (value.fullname()==null||value.fullname().isEmpty()) throw new BusinessException("tên không được để trống");
            AuthResponse response = authService.signupCandidate(value);
            return ResponseEntity.ok().header("Authorization","Bearer "+response.token()).body(response);
        } catch(BusinessException e){
            log.error(e.getMessage());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e) {
            log.error(e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @PostMapping("/register/company")
    public ResponseEntity<?> postCompany(@RequestBody CompanyRegisterRequest value) {
        try {
            Validator.isEmailValid(value.email());
            Validator.isPasswordValid(value.password());
            Validator.isCompanyNameValid(value.company_name());

            AuthResponse response = authService.signupCompany(value);

            return ResponseEntity.ok().header("Authorization","Bearer "+response.token()).body(response);
        } catch (BusinessException e){
            log.error(e.getMessage());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e) {
            log.error(e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getInfo(@RequestHeader("Authorization") String token) {
        try {
            System.out.println(token);
            token = token.substring(7);
                if (!jwtUtil.validateToken(token)) throw new Exception("token không hợp lệ");
                int userId = jwtUtil.getUserIdFromToken(token);
                User responseUser = userService.ReadUser(userId);

                CandidateJPA canInfo = null;
                CompanyJPA comInfo = null;

                if (responseUser.getRole().equals(UserRole.candidate)) {
                    canInfo = candidateMapper.toJPA(candidateService.ReadCandidateByUserId(responseUser.getUserId()));
                    canInfo.setUser(null);
                    return ResponseEntity.ok(new InfoResponse<CandidateJPA>(responseUser,canInfo));
                } else if (responseUser.getRole().equals(UserRole.company)) {
                    comInfo = companyMapper.toJPA(companyService.ReadCompanyByUserId((responseUser.getUserId())));
                    comInfo.setUser(null);
                    return ResponseEntity.ok(new InfoResponse<CompanyJPA>(responseUser,comInfo));
                } else {
                    log.error("role trong yêu cầu không hợp lệ");
                    return new ResponseEntity<>("Request không hợp lệ", HttpStatusCode.valueOf(400));
                }
        } catch (BusinessException e){
            log.error(e.getMessage());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e) {
            log.error(e.getMessage(),e);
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
            boolean value = (clientId != null && !clientId.isBlank()) && //Client id không null
                    (clientSecret != null && !clientSecret.isBlank()) && //Client secret không null
                    (clientId.length() > 2 && clientSecret.length() > 2);//Chiều dài tối thiểu của cả hai phải hơn 2
            result.put(provider, value);
        }
        return ResponseEntity.ok(result);
    }
}
