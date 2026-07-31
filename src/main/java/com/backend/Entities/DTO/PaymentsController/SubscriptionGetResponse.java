package com.backend.Entities.DTO.PaymentsController;

import com.backend.Entities.Domain.Subscription;
import com.backend.Enums.SubscriptionStatus;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
public class SubscriptionGetResponse{
    private int id;
    private int company_id;
    private int package_id;
    private int payment_id;
    private Instant started_at;
    private Instant expires_at;
    private int job_posts_used;
    private int vip_posts_used;
    private int cv_views_used;
    private SubscriptionStatus status;
    private String package_name;
    private String package_code;
    private int max_job_posts;
    private int max_vip_posts;
    private boolean can_search_cv;
    private int max_cv_views;
    private BigDecimal price;
    public SubscriptionGetResponse(Subscription subscription) {
        if(subscription!=null){
            this.id = subscription.getId();
            this.company_id = subscription.getCompany().getId();
            this.package_id = subscription.getRequestPackage().getId();
            this.payment_id = subscription.getPaymentId();
            this.started_at = subscription.getStartedAt();
            this.expires_at = subscription.getExpiresAt();
            this.job_posts_used = subscription.getJobPostsUsed();
            this.vip_posts_used = subscription.getVipPostsUsed();
            this.cv_views_used = subscription.getCvViewsUsed();
            this.status = subscription.getStatus();
            this.package_name = subscription.getRequestPackage().getName();
            this.package_code = subscription.getRequestPackage().getCode();
            this.max_job_posts = subscription.getRequestPackage().getMaxJobPosts();
            this.max_vip_posts = subscription.getRequestPackage().getMaxVipPosts();
            this.can_search_cv = subscription.getRequestPackage().isCanSearchCv();
            this.max_cv_views = subscription.getRequestPackage().getMaxCvViews();
            this.price = subscription.getRequestPackage().getPrice();
        }
    }
}
