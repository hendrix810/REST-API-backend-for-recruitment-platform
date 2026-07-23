package com.backend.Entities.DTO.AuthControllerDTOs;

import com.backend.Entities.Domain.User;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AuthResponse(
        String message,
        String token,
        reponseUser user) {
    public AuthResponse(String token, User user) {
        this("Đăng nhập thành công!", token, new reponseUser(user));
    }
}

@JsonInclude(JsonInclude.Include.NON_NULL)
class reponseUser{
    public int id;
    public String email;
    public String role;

    public reponseUser(User user) {
        this.id = user.getUserId();
        this.email = user.getEmail();
        this.role = user.getRole().toString();
    }
}
