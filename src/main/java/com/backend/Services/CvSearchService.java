package com.backend.Services;

import com.backend.Entities.Domain.*;
import com.backend.Entities.JPA.CandidateJPA;
import com.backend.Entities.JPA.CompanyJPA;
import com.backend.Entities.JPA.CompanySubscriptionJPA;
import com.backend.Enums.SubscriptionStatus;
import com.backend.Enums.UserRole;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.CandidateJpaRepository;
import com.backend.Repositories.JPA.CompanyJpaRepository;
import com.backend.Repositories.JPA.CompanySubscriptionJpaRepository;
import com.backend.Utilities.Mapper.CandidateMapper;
import com.backend.Utilities.Mapper.CompanyMapper;
import com.backend.Utilities.Mapper.SubscriptionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CvSearchService {
    private final CandidateJpaRepository candidateJpaRepository;
    private final CompanyJpaRepository companyJpaRepository;
    private final CompanySubscriptionJpaRepository companySubscriptionJpaRepository;
    private final CandidateMapper candidateMapper;
    private final CompanyMapper companyMapper;
    private final SubscriptionMapper subscriptionMapper;

    public record CvSearchResult(List<Candidate> candidates, int total, int page, int totalPages,
                                   int cvViewsUsed, int cvViewsLimit) {}

    public record CvSearchDetailResult(Candidate candidate, int cvViewsUsed, int cvViewsLimit) {}

    private Subscription getActiveSubscription(int companyId) {
        return companySubscriptionJpaRepository.findSubscriptionsByCompanyID(companyId).stream()
                .map(subscriptionMapper::toDomain)
                .filter(s -> s.getStatus() == SubscriptionStatus.active)
                .filter(s -> s.getStartedAt().isBefore(Instant.now()) && s.getExpiresAt().isAfter(Instant.now()))
                .min(Comparator.comparing(Subscription::getStartedAt))
                .orElse(null);
    }

    private void checkSearchAccess(User user) throws BusinessException {
        if (user.getRole() != UserRole.company) throw new BusinessException("bạn không có quyền truy cập", 403);
        CompanyJPA companyJpa = companyJpaRepository.findByUser_UserId(user.getUserId())
                .orElseThrow(() -> new BusinessException("Không tìm thấy hồ sơ công ty.", 404));
        Subscription sub = getActiveSubscription(companyJpa.getId());
        if (sub == null || !sub.getRequestPackage().isCanSearchCv()) {
            throw new BusinessException("Tính năng Kho CV chỉ dành cho gói Pro và Enterprise. Vui lòng nâng cấp gói.", 403);
        }
        if (sub.getRequestPackage().getMaxCvViews() != 999 && sub.getCvViewsUsed() >= sub.getRequestPackage().getMaxCvViews()) {
            throw new BusinessException("Bạn đã xem hết " + sub.getRequestPackage().getMaxCvViews() + " CV trong tháng này.", 403);
        }
    }

    public CvSearchResult searchCandidates(User user, String keyword, String location, String gender, int page, int limit) throws BusinessException {
        checkSearchAccess(user);

        List<Candidate> allCandidates = candidateJpaRepository.findAllWithUserEntity().stream()
                .filter(c -> c.getIsSearchable())
                .filter(c -> keyword == null || keyword.isBlank() || c.getFullName().toLowerCase().contains(keyword.toLowerCase())
                        || (c.getSkills() != null && c.getSkills().toLowerCase().contains(keyword.toLowerCase())))
                .filter(c -> location == null || location.isBlank() || (c.getAddress() != null && c.getAddress().toLowerCase().contains(location.toLowerCase())))
                .filter(c -> gender == null || gender.isBlank() || (c.getGender() != null && c.getGender().name().equalsIgnoreCase(gender)))
                .map(candidateMapper::toDomain)
                .toList();

        int total = allCandidates.size();
        int totalPages = (int) Math.ceil((double) total / limit);
        int offset = (page - 1) * limit;

        List<Candidate> paged = allCandidates.stream()
                .skip(offset)
                .limit(limit)
                .toList();

        CompanyJPA companyJpa = companyJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow();
        Subscription sub = getActiveSubscription(companyJpa.getId());

        return new CvSearchResult(paged, total, page, totalPages,
                sub != null ? sub.getCvViewsUsed() : 0,
                sub != null && sub.getRequestPackage().getMaxCvViews() == 999 ? 999 :
                sub != null ? sub.getRequestPackage().getMaxCvViews() : 0);
    }

    public CvSearchDetailResult getCandidateDetail(User user, int candidateId) throws BusinessException {
        checkSearchAccess(user);

        CandidateJPA candidateJpa = candidateJpaRepository.findById(candidateId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy ứng viên.", 404));
        if (!candidateJpa.getIsSearchable()) {
            throw new BusinessException("Không tìm thấy ứng viên.", 404);
        }

        Candidate candidate = candidateMapper.toDomain(candidateJpa);

        CompanyJPA companyJpa = companyJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow();
        Subscription sub = getActiveSubscription(companyJpa.getId());
        if (sub != null && sub.getRequestPackage().getMaxCvViews() != 999) {
            if (sub.getCvViewsUsed() >= sub.getRequestPackage().getMaxCvViews()) {
                throw new BusinessException("Bạn đã xem hết " + sub.getRequestPackage().getMaxCvViews() + " CV trong tháng này.", 403);
            }
            sub.setCvViewsUsed(sub.getCvViewsUsed() + 1);
            CompanySubscriptionJPA subJpa = companySubscriptionJpaRepository.findById(sub.getId()).orElseThrow();
            subJpa.setCvViewsUsed(sub.getCvViewsUsed());
            companySubscriptionJpaRepository.save(subJpa);
        }

        int viewsUsed = sub != null ? sub.getCvViewsUsed() : 0;
        int viewsLimit = sub != null && sub.getRequestPackage().getMaxCvViews() == 999 ? 999 :
                sub != null ? sub.getRequestPackage().getMaxCvViews() : 0;

        return new CvSearchDetailResult(candidate, viewsUsed, viewsLimit);
    }
}
