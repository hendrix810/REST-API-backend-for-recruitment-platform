package com.backend.Utilities;

import com.backend.Entities.Domain.User;
import com.backend.Enums.UserStatus;
import com.backend.Exceptions.BusinessException;
import com.backend.Services.UserService;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import java.text.ParseException;
import java.util.Date;

@Component
public class JwtUtil{

    private final String secret;
    private final long expirationMs;
    private final UserService userService;


//    public Authentication JWTFilterChain(String token) throws Exception {
//        this.validateToken(token);
//        int userId = this.getUserIdFromToken(token);
//        User user = userService.ReadUser(userId);
//        return new UsernamePasswordAuthenticationToken(user,null);
//    }

    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-ms:604800000}") long expirationMs, UserService userService) {
        this.secret = secret;
        this.expirationMs = expirationMs;
        this.userService = userService;
    }

    public String generateToken(User user) {
        try {
            Date now = new Date();
            Date expiry = new Date(now.getTime() + expirationMs);

            JWSHeader header = new JWSHeader(JWSAlgorithm.HS256);
            Payload payload = new Payload(
                    "{\"sub\":\"" + user.getUserId() +
                    "\",\"email\":\"" + user.getEmail() +
                    "\",\"role\":\"" + user.getRole() +
                    "\",\"iat\":" + (now.getTime() / 1000) +
                    ",\"exp\":" + (expiry.getTime() / 1000) + "}"
            );

            JWSObject jws = new JWSObject(header, payload);
            jws.sign(new MACSigner(secret.getBytes()));
            return jws.serialize();
        } catch (JOSEException e) {
            throw new RuntimeException("Failed to generate JWT", e);
        }
    }

    public boolean validateToken(String token) {
        if (token.startsWith("Bearer ")) token = token.substring(7);
        try {
            JWSObject jws = JWSObject.parse(token);
            jws.verify(new MACVerifier(secret.getBytes()));
            return jws.getPayload().toJSONObject().get("exp") != null &&
                    ((Number) jws.getPayload().toJSONObject().get("exp")).longValue() > (System.currentTimeMillis() / 1000);
        } catch (ParseException | JOSEException e) {
            return false;
        }
    }

    public int getUserIdFromToken(String token) throws Exception {
        try {
            JWSObject jws = JWSObject.parse(token);
            return Integer.parseInt(jws.getPayload().toJSONObject().get("sub").toString());
        } catch (ParseException e) {
            throw new Exception("token không hợp lệ");
        }
    }

}
