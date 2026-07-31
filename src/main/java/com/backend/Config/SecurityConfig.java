package com.backend.Config;

import com.backend.Enums.UserRole;
import com.backend.Utilities.JwtAuthenticationFilter;
import com.backend.Utilities.JwtUtil;
import com.backend.Utilities.RateLimitFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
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
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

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
                .cors(Customizer.withDefaults())
                .addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll() //Khi có lỗi trong quá trình thực hiện chain (SecurityFilterChain)
                        //Authorize controller
                        .requestMatchers("/auth/**").permitAll()
                        //Candidate controller
                        .requestMatchers("/candidates/**").hasRole(UserRole.candidate.name())
                        //Company controller
                        .requestMatchers("/companies/*").permitAll()
                        .requestMatchers("/companies/me/**").hasRole(UserRole.company.name())
                        //Job controller
                        .requestMatchers("/jobs/featured").permitAll()
                        .requestMatchers(HttpMethod.GET, "/jobs").permitAll()
                        .requestMatchers(HttpMethod.GET, "/jobs/*").permitAll()
                        .requestMatchers("/jobs/**").hasRole(UserRole.company.name())
                        //Application controller
                        .requestMatchers("/applications/job/{job_id}").hasRole(UserRole.company.name())
                        .requestMatchers("/applications/**").permitAll()
                        //Admin controller
                        .requestMatchers("/admin/users").permitAll()
                        .requestMatchers("/admin/jobs").permitAll()
                        .requestMatchers("/admin/**").hasRole(UserRole.admin.name())
                        //Category controller
                        .requestMatchers("/categories/**").permitAll()
                        //Payment controller
                        .requestMatchers("/payments/checkout-config").permitAll()
                        .requestMatchers("/payments/packages").permitAll()
                        .requestMatchers("/payments/**").hasRole(UserRole.company.name())
                );
        return http.build();
    }
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of("http://localhost:3000"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
