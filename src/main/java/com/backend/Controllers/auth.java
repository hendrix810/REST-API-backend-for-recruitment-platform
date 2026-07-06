package com.backend.Controllers;

import com.backend.Entities.DTO.*;
import com.backend.Entities.Domain.Candidate;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.User;
import com.backend.Services.CandidateService;
import com.backend.Services.CompanyService;
import com.backend.Enums.UserRole;
import com.backend.Exceptions.BusinessException;
import com.backend.Services.AuthService;
import com.backend.Services.UserService;
import com.backend.Utilities.JwtUtil;
import com.cvmanagement.utilities.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@Slf4j
@RequestMapping("/auth")
@RequiredArgsConstructor
class auth {
    private final AuthService authService;
    private final CompanyService companyService;
    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final CandidateService candidateService;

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
                if (!jwtUtil.validateToken(token)) throw new Exception("token không hợp lệ");
                int userId = jwtUtil.getUserIdFromToken(token);
                User responseUser = userService.ReadUser(userId);

                Candidate canInfo = null;
                Company comInfo = null;

                if (responseUser.getRole().equals(UserRole.candidate)) {
                    canInfo = candidateService.ReadCandidateByUserId(responseUser.getUserId());
                    return ResponseEntity.ok(new InfoResponse<Candidate>(responseUser,canInfo));
                } else if (responseUser.getRole().equals(UserRole.company)) {
                    comInfo = companyService.ReadCompanyByUserId((responseUser.getUserId()));
                    return ResponseEntity.ok(new InfoResponse<Company>(responseUser,comInfo));
                }
        } catch (BusinessException e){
            log.error(e.getMessage());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(400));
        } catch (Exception e) {
            log.error(e.getMessage(),e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }
}
