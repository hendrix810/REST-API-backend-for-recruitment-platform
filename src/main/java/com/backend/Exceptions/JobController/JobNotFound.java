package com.backend.Exceptions.JobController;

import com.backend.Exceptions.BusinessException;

public class JobNotFound extends BusinessException {
    public JobNotFound() {
        super("công việc không tồn tại", 404);
    }
}