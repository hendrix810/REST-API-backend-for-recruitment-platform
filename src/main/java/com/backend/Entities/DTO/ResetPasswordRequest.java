package com.backend.Entities.DTO;

public record ResetPasswordRequest(String token, String password) {
}