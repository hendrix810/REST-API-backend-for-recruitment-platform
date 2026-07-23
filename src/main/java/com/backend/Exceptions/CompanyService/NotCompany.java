package com.backend.Exceptions.CompanyService;

import com.backend.Exceptions.BusinessException;

public class NotCompany extends BusinessException {
    public NotCompany() {
        super("bạn không phải công ty", 403);
    }
}