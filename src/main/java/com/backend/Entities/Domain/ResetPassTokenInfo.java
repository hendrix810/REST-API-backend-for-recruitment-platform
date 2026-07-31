package com.backend.Entities.Domain;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class ResetPassTokenInfo {
    private Integer id;
    private Integer userId;
    private String tokenHash;
    private Instant expiresAt;
    private Instant usedAt;
    private Instant createdAt;

    public ResetPassTokenInfo(User requestUser, String tokenHash) {
        this.tokenHash = tokenHash;
        this.userId = requestUser.getUserId();
        this.createdAt = Instant.now();
        this.expiresAt = createdAt.plusSeconds(1800);
    }

    public boolean isUsed() {
        return usedAt != null;
    }

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }
}
