package com.backend.Exceptions.AdminService;

import com.backend.Exceptions.BusinessException;

public class CompanyAlreadyRejected extends BusinessException {
    public CompanyAlreadyRejected() {
        super("công ty này đã bị từ chối từ trước", 400);
    }
}