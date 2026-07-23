package com.backend.Exceptions.JobController;

import com.backend.Exceptions.BusinessException;

public class DescriptionRequired extends BusinessException {
    public DescriptionRequired() {
        super("mô tả của job không được để trống", 400);
    }
}