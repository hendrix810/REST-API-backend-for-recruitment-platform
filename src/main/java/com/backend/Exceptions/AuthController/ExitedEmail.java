package com.backend.Exceptions.AuthController;

import com.backend.Exceptions.BusinessException;

public class ExitedEmail extends BusinessException {
    public ExitedEmail() {
        super("email này đã tồn tại",409);
    }
}
