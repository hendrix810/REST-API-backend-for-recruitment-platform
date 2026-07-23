package com.backend.Entities.DTO.AuthControllerDTOs;

import com.backend.Entities.Domain.User;
import com.backend.Enums.UserRole;
import com.backend.Enums.UserStatus;
import lombok.Getter;

import java.time.Instant;

@Getter
public class InfoResponse <UserType>{
    private final InfoResposneUser user;
    public final UserType profile;

    public InfoResponse(User user, UserType profile) {
        this.user = new InfoResposneUser(user);
        this.profile = profile;
    }
}
class InfoResposneUser{
    public int id;
    public String email;
    public UserRole role;
    public UserStatus status;
    public Instant created_at;
    public InfoResposneUser(User user) {
        this.id = user.getUserId();
        this.email = user.getEmail();
        this.role = user.getRole();
        this.status = user.getStatus();
        this.created_at = user.getCreatedAt();
    }
}
