package com.backend.Exceptions.AuthController;

import com.backend.Exceptions.BusinessException;
import com.backend.Services.BucketService;

public class AccountNotExited extends BusinessException {
    public AccountNotExited() {
        super("tài khoản không tồn tại",404);
    }
}
