package com.backend.Exceptions.ApplicationController;

import com.backend.Exceptions.BusinessException;

public class JobNotFound extends BusinessException {
    public JobNotFound() {
        super("không có công việc này",404);
    }
}
