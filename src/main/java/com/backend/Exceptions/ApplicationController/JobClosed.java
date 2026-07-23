package com.backend.Exceptions.ApplicationController;

import com.backend.Exceptions.BusinessException;

public class JobClosed extends BusinessException {
    public JobClosed() {
        super("công việc đã đóng", 400);
    }
}