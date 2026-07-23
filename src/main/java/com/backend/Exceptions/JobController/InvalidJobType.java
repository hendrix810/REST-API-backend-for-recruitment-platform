package com.backend.Exceptions.JobController;

import com.backend.Exceptions.BusinessException;

public class InvalidJobType extends BusinessException {
    public InvalidJobType() {
        super("loại công việc không hợp lệ", 400);
    }
}