package com.backend.Entities.DTO;

import java.math.BigDecimal;
import com.backend.Entities.Domain.Package;

public record PackageGetResponse(
    int id,
    String name,
    String code,
    BigDecimal price,
    int duration_days,
    int max_job_posts,
    int max_vip_posts,
    boolean can_search_cv,
    int max_cv_views,
    String description,
    boolean is_active,
    int sort_order
) {
    public PackageGetResponse(Package pac) {
        this(pac.getId(), pac.getName(), pac.getCode(), pac.getPrice(), pac.getDurationDays(), pac.getMaxJobPosts(), pac.getMaxVipPosts(), pac.isCanSearchCv(), pac.getMaxCvViews(), pac.getDescription(), pac.isActive(), pac.getSortOrder());
    }
}
