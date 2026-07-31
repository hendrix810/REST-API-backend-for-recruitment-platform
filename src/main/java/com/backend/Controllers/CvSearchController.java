package com.backend.Controllers;

import com.backend.Entities.DTO.CvSearchController.CvSearchCandidateResponse;
import com.backend.Entities.DTO.CvSearchController.CvSearchDetailResponse;
import com.backend.Entities.DTO.CvSearchController.CvSearchResultResponse;
import com.backend.Entities.Domain.User;
import com.backend.Exceptions.BusinessException;
import com.backend.Services.BucketService;
import com.backend.Services.CvSearchService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/cv-search")
@RequiredArgsConstructor
public class CvSearchController {
    private final CvSearchService cvSearchService;
    private final BucketService bucketService;

    @GetMapping("")
    public ResponseEntity<?> searchCandidates(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String gender,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest detailed) {
        try {
            var result = cvSearchService.searchCandidates(user, keyword, location, gender, page, limit);
            String domain = bucketService.getDomain();
            List<CvSearchCandidateResponse> candidates = result.candidates().stream()
                    .map(c -> new CvSearchCandidateResponse(c, domain))
                    .toList();
            return ResponseEntity.ok(new CvSearchResultResponse(candidates, result.total(), result.page(),
                    result.totalPages(), result.cvViewsUsed(), result.cvViewsLimit()));
        } catch (BusinessException e) {
            if (!e.isLogged) log.error("Yêu cầu tìm CV của user {} không thành công do {}, vị trí: {}", user.getUserId(), e.getMessage(), e.getLocation());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu tìm CV của user {} không thành công do {}, Stacktrace: ", user.getUserId(), e.getMessage(), e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCandidateDetail(
            @AuthenticationPrincipal User user,
            @PathVariable int id,
            HttpServletRequest detailed) {
        try {
            var result = cvSearchService.getCandidateDetail(user, id);
            String domain = bucketService.getDomain();
            String presignedCvUrl = bucketService.generatePresignedUrl(result.candidate().getCvUrl());
            return ResponseEntity.ok(new CvSearchDetailResponse(result.candidate(), domain, presignedCvUrl,
                    result.cvViewsUsed(), result.cvViewsLimit()));
        } catch (BusinessException e) {
            if (!e.isLogged) log.error("Yêu cầu xem chi tiết CV {} của user {} không thành công do {}, vị trí: {}", id, user.getUserId(), e.getMessage(), e.getLocation());
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
        } catch (Exception e) {
            log.error("Yêu cầu xem chi tiết CV {} của user {} không thành công do {}, Stacktrace: ", id, user.getUserId(), e.getMessage(), e);
            return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
        }
    }
}
