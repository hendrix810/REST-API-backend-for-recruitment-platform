package com.backend.Entities.Domain;

import com.backend.Enums.UserOauthProvider;
import com.backend.Enums.UserRole;
import com.backend.Enums.UserStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class User {
    private int userId;
    private String email;
    private String password;
    private UserRole role;
    private UserStatus status;
    private UserOauthProvider provider;
    private Integer providerId;
    private String displayName;
    private String socialAvatar;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant termsAcceptedAt;
    private String termsVersion;

    //Constructor khi tạo account mới
    public User(String email, String password, UserRole role, UserStatus status) {
        this.email = email;
        this.password = password;
        this.role = role;
        this.status = status;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        termsAcceptedAt = Instant.now();
    }

    public User(int userId, String email, String password, UserRole role, UserStatus status, Instant createdAt, Instant updatedAt) {
        this.userId = userId;
        this.email = email;
        this.password = password;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public User() {
    }


    public User getUser(){
        return new User(this.getUserId(),this.getEmail(),this.getPassword(),this.getRole(),this.getStatus(),this.getCreatedAt(),this.getUpdatedAt());
    }
}

