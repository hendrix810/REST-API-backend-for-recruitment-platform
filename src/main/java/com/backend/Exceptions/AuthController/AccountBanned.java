package com.backend.Exceptions.AuthController;

import com.backend.Exceptions.BusinessException;

public class AccountBanned extends BusinessException {
    public AccountBanned() {
        super("tài khoản đã bị khóa",403);
    }
}
