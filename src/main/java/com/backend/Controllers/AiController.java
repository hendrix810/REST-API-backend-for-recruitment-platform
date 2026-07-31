package com.backend.Controllers;

import com.backend.Entities.Domain.User;
import com.backend.Exceptions.BusinessException;
import com.backend.Services.AiService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {
    private final AiService aiService;

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(aiService.health());
    }

    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody Map<String, Object> body, HttpServletRequest detailed) {
        try {
            String message = body.get("message") != null ? body.get("message").toString() : null;
            @SuppressWarnings("unchecked")
            List<Map<String, String>> history = (List<Map<String, String>>) body.get("history");
            return ResponseEntity.ok(aiService.chat(message, history));
        } catch (BusinessException e) {
            if (!e.isLogged) log.error("Yêu cầu chat AI không thành công do {}, vị trí: {}", e.getMessage(), e.getLocation());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu chat AI không thành công do {}, Stacktrace: ", e.getMessage(), e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/match/{jobId}")
    public ResponseEntity<?> matchJob(@AuthenticationPrincipal User user, @PathVariable int jobId, HttpServletRequest detailed) {
        try {
            return ResponseEntity.ok(aiService.matchJob(user, jobId));
        } catch (BusinessException e) {
            if (!e.isLogged) log.error("Yêu cầu match job {} của user {} không thành công do {}, vị trí: {}", jobId, user.getUserId(), e.getMessage(), e.getLocation());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu match job {} của user {} không thành công do {}, Stacktrace: ", jobId, user.getUserId(), e.getMessage(), e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/recommend")
    public ResponseEntity<?> recommend(@AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try {
            return ResponseEntity.ok(aiService.recommend(user));
        } catch (BusinessException e) {
            if (!e.isLogged) log.error("Yêu cầu gợi ý việc của user {} không thành công do {}, vị trí: {}", user.getUserId(), e.getMessage(), e.getLocation());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu gợi ý việc của user {} không thành công do {}, Stacktrace: ", user.getUserId(), e.getMessage(), e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/analyze-cv")
    public ResponseEntity<?> analyzeCv(@AuthenticationPrincipal User user, HttpServletRequest detailed) {
        try {
            return ResponseEntity.ok(aiService.analyzeCv(user));
        } catch (BusinessException e) {
            if (!e.isLogged) log.error("Yêu cầu phân tích CV của user {} không thành công do {}, vị trí: {}", user.getUserId(), e.getMessage(), e.getLocation());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu phân tích CV của user {} không thành công do {}, Stacktrace: ", user.getUserId(), e.getMessage(), e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/analyze-cv/{candidateId}")
    public ResponseEntity<?> analyzeCvByCandidateId(@AuthenticationPrincipal User user, @PathVariable int candidateId, HttpServletRequest detailed) {
        try {
            return ResponseEntity.ok(aiService.analyzeCvByCandidateId(user, candidateId));
        } catch (BusinessException e) {
            if (!e.isLogged) log.error("Yêu cầu phân tích CV ứng viên {} không thành công do {}, vị trí: {}", candidateId, e.getMessage(), e.getLocation());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu phân tích CV ứng viên {} không thành công do {}, Stacktrace: ", candidateId, e.getMessage(), e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/analyze-application/{applicationId}")
    public ResponseEntity<?> analyzeApplication(@AuthenticationPrincipal User user, @PathVariable int applicationId, HttpServletRequest detailed) {
        try {
            return ResponseEntity.ok(aiService.analyzeApplication(user, applicationId));
        } catch (BusinessException e) {
            if (!e.isLogged) log.error("Yêu cầu phân tích đơn ứng tuyển {} không thành công do {}, vị trí: {}", applicationId, e.getMessage(), e.getLocation());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu phân tích đơn ứng tuyển {} không thành công do {}, Stacktrace: ", applicationId, e.getMessage(), e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }
}
