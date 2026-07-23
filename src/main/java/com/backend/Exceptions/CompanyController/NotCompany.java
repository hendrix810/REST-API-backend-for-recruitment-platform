package com.backend.Exceptions.CompanyController;

import com.backend.Exceptions.BusinessException;

public class NotCompany extends BusinessException {
    public NotCompany() {
        super("bạn không phải là công ty", 403);
    }
}