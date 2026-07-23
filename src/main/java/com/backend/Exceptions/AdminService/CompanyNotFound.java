package com.backend.Exceptions.AdminService;

import com.backend.Exceptions.BusinessException;

public class CompanyNotFound extends BusinessException {
    public CompanyNotFound() {
        super("công ty này không tồn tại", 404);
    }
}