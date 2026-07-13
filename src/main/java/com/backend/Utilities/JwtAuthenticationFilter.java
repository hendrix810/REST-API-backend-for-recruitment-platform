package com.backend.Utilities;

import com.backend.Entities.Domain.User;
import com.backend.Exceptions.BusinessException;
import com.backend.Services.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.rmi.server.ExportException;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserService userService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        try {
            String token = request.getHeader(HttpHeaders.AUTHORIZATION);

            log.info("Xác minh token cơ bản");
            if (token == null || !token.startsWith("Bearer ")) {
                log.info("Xác nhận không có token, chuyển sang filter tiếp theo");
                filterChain.doFilter(request, response);
                return;
            }

            log.info("Xác minh nâng cao với validate token");
            if(!jwtUtil.validateToken(token)) throw new Exception("token không hợp lệ");


            token = token.substring(7);
            log.info("Lấy userId từ token");
            int userId = jwtUtil.getUserIdFromToken(token);
            log.info("Lấy thông tin người dùng từ userId");
            User user = userService.ReadUser(userId);

            log.info("Tạo security context");
            List<GrantedAuthority> authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
            );
            Authentication authentication =
                    new UsernamePasswordAuthenticationToken(
                            user,
                            null,
                            authorities
                    );
            SecurityContextHolder.getContext().setAuthentication(authentication);
            log.info("Tạo security context thành công");

            System.out.println(SecurityContextHolder.getContext().getAuthentication());

            log.info("Chuyển sang filter tiếp theo");
            filterChain.doFilter(request,response);
        } catch (BusinessException e){
            log.error(e.getMessage());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, e.getMessage());
        } catch (Exception e) {
            log.error(e.getMessage());

            response.sendError(500,"Lỗi server");
        }
    }
}
