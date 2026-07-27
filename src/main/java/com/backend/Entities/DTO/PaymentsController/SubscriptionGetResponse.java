package com.backend.Entities.DTO.PaymentsController;

import com.backend.Entities.Domain.Subscription;
import com.backend.Enums.SubscriptionStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record SubscriptionGetResponse(
        int id,
        int company_id,
        int package_id,
        int payment_id,
        Instant started_at,
        Instant expires_at,
        int job_posts_used,
        int vip_posts_used,
        int cv_views_used,
        SubscriptionStatus status,
        String package_name,
        String package_code,
        int max_job_posts,
        int max_vip_posts,
        boolean can_search_cv,
        int max_cv_views,
        BigDecimal price
) {
    public SubscriptionGetResponse(Subscription subscription) {
        this(subscription.getId(), subscription.getCompany().getId(), subscription.getRequestPackage().getId(), subscription.getPaymentId(), subscription.getStartedAt(), subscription.getExpiresAt(), subscription.getJobPostsUsed(), subscription.getVipPostsUsed(), subscription.getCvViewsUsed(), subscription.getStatus(), subscription.getRequestPackage().getName(), subscription.getRequestPackage().getCode(), subscription.getRequestPackage().getMaxJobPosts(), subscription.getRequestPackage().getMaxVipPosts(), subscription.getRequestPackage().isCanSearchCv(), subscription.getRequestPackage().getMaxCvViews(), subscription.getRequestPackage().getPrice());
    }
}
