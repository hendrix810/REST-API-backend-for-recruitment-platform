package com.backend.Exceptions.CompanyController;

import com.backend.Exceptions.BusinessException;

public class NotApproved extends BusinessException {
    public NotApproved() {
        super("bạn chưa được duyệt", 403);
    }
}