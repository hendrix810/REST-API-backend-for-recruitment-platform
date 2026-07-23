package com.backend.Exceptions.CompanyController;

import com.backend.Exceptions.BusinessException;

public class CompanyNotFound extends BusinessException {
    public CompanyNotFound() {
        super("công ty không tồn tại", 404);
    }
}