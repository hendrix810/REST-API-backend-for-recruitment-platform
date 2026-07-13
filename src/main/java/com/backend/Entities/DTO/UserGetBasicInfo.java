package com.backend.Entities.DTO;

import com.backend.Entities.Domain.User;
import com.backend.Enums.UserRole;
import com.backend.Enums.UserStatus;
import lombok.Getter;

import java.time.Instant;

@Getter
public class UserGetBasicInfo {
    private final int id;
    private final String email;
    private final UserRole role;
    private final UserStatus status;
    private final Instant created_at;

    public UserGetBasicInfo(User user) {
        this.id = user.getUserId();
        this.email = user.getEmail();
        this.role = user.getRole();
        this.status = user.getStatus();
        this.created_at = user.getCreatedAt();
    }
}
