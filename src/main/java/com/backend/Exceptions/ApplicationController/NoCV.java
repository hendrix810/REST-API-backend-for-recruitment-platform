package com.backend.Exceptions.ApplicationController;

import com.backend.Exceptions.BusinessException;

public class NoCV extends BusinessException {
    public NoCV() {
        super("bạn cần có CV để ứng tuyển", 400);
    }
}