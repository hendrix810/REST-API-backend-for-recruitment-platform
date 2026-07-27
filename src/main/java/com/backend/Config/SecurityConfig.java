package com.backend.Config;

import com.backend.Enums.UserRole;
import com.backend.Utilities.JwtAuthenticationFilter;
import com.backend.Utilities.JwtUtil;
import com.backend.Utilities.RateLimitFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.bind.annotation.RequestHeader;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter, RateLimitFilter rateLimitFilter) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll() //Khi có lỗi trong quá trình thực hiện chain (SecurityFilterChain)
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers("/candidates/**").hasRole(UserRole.candidate.name())
                        .requestMatchers("/companies/{companyId}").permitAll()
                        .requestMatchers("/companies/me/**").hasRole(UserRole.company.name())
                        .requestMatchers("/jobs/featured").permitAll()
                        .requestMatchers(HttpMethod.GET, "/jobs").permitAll()
                        .requestMatchers("/jobs/**").hasRole(UserRole.company.name())
                        .requestMatchers("/applications/job/{job_id}").hasRole(UserRole.company.name())
                        .requestMatchers("/applications/**").permitAll()
                        .requestMatchers("/admin/**").hasRole(UserRole.admin.name())
                        .requestMatchers("/categories/**").permitAll()
                        .requestMatchers("/payments/**").hasRole(UserRole.company.name())
                );
        return http.build();
    }
}
