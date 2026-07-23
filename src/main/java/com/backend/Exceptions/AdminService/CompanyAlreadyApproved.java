package com.backend.Exceptions.AdminService;

import com.backend.Exceptions.BusinessException;

public class CompanyAlreadyApproved extends BusinessException {
    public CompanyAlreadyApproved() {
        super("công ty này đã được chấp thuận từ trước", 400);
    }
}