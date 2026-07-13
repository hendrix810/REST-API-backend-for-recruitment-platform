package com.backend.Entities.Domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class Package {
    private int id;
    private String name;
    private String code;
    private BigDecimal price;
    private int durationDays;
    private int maxJobPosts;
    private int maxVipPosts;
    private boolean canSearchCv;
    private int maxCvViews;
    private String description;
    private boolean isActive;
    private int sortOrder;
    private Instant createdAt;

    public Package(
            int id,
            String name,
            String code,
            BigDecimal price,
            int durationDays,
            int maxJobPosts,
            int maxVipPosts,
            boolean canSearchCv,
            int maxCvViews,
            String description,
            boolean isActive,
            int sortOrder,
            Instant createdAt
    ) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.price = price;
        this.durationDays = durationDays;
        this.maxJobPosts = maxJobPosts;
        this.maxVipPosts = maxVipPosts;
        this.canSearchCv = canSearchCv;
        this.maxCvViews = maxCvViews;
        this.description = description;
        this.isActive = isActive;
        this.sortOrder = sortOrder;
        this.createdAt = createdAt;
    }
}
