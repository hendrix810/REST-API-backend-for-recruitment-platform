package com.backend.Exceptions.JobController;

import com.backend.Exceptions.BusinessException;

public class NotJobOwner extends BusinessException {
    public NotJobOwner() {
        super("bạn không sở hữu công việc này", 403);
    }
}