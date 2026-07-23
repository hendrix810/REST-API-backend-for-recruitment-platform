package com.backend.Exceptions.ApplicationController;

import com.backend.Exceptions.BusinessException;

public class JobExpired extends BusinessException {
    public JobExpired() {
        super("công việc này đã hết hạn", 409);
    }
}
