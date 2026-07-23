package com.backend.Exceptions.ApplicationController;

import com.backend.Exceptions.BusinessException;

public class AlreadyApplied extends BusinessException {
    public AlreadyApplied() {
        super("bạn đã ứng tuyển công việc này", 400);
    }
}