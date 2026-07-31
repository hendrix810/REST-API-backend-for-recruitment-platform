package com.backend.Utilities;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {

    private static final int LIMIT = 30; // 15 req
    private static final long WINDOW_SECONDS = 60; // per minute

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String ip = getClientIp(request);
        long now = Instant.now().getEpochSecond();
        Bucket bucket = buckets.computeIfAbsent(ip, k -> new Bucket(now));

        bucket.rollIfNeeded(now);
        int current = bucket.counter.incrementAndGet();

        if (current > LIMIT) {
            long resetInSeconds = bucket.resetAt - now;
            if (resetInSeconds < 0) resetInSeconds = 0;

            response.setStatus(429);
            response.setHeader(HttpHeaders.RETRY_AFTER, String.valueOf(resetInSeconds));
            response.getWriter().write("Rate limit!!!, limit " + LIMIT + " req/min.");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String getClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            // X-Forwarded-For: client, proxy1, proxy2
            int comma = xff.indexOf(',');
            return (comma >= 0 ? xff.substring(0, comma) : xff).trim();
        }
        String remoteAddr = request.getRemoteAddr();
        return remoteAddr != null ? remoteAddr : "unknown";
    }

    private static class Bucket {
        private volatile long resetAt;
        private final AtomicInteger counter;

        private Bucket(long nowSeconds) {
            this.resetAt = nowSeconds + WINDOW_SECONDS;
            this.counter = new AtomicInteger(0);
        }

        private synchronized void rollIfNeeded(long nowSeconds) {
            if (nowSeconds >= resetAt) {
                counter.set(0);
                resetAt = nowSeconds + WINDOW_SECONDS;
            }
        }
    }
}
