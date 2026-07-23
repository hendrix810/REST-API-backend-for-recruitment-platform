package com.backend.Exceptions.CompanyService;

import com.backend.Exceptions.BusinessException;

public class CompanyNotFound extends BusinessException {
    public CompanyNotFound() {
        super("công ty không tồn tại", 404);
    }
}