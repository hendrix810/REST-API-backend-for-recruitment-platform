package com.backend.Exceptions.JobController;

import com.backend.Exceptions.BusinessException;

public class InvalidCategory extends BusinessException {
    public InvalidCategory() {
        super("danh mục công việc không hợp lệ", 400);
    }
}