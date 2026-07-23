package com.backend.Exceptions.AuthController;

import com.backend.Exceptions.BusinessException;

public class InvalidCredential extends BusinessException {
    public InvalidCredential() {
        super("email hoặc password sai",401);
    }
}
