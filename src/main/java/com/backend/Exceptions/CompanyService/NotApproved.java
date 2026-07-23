package com.backend.Exceptions.CompanyService;

import com.backend.Exceptions.BusinessException;

public class NotApproved extends BusinessException {
    public NotApproved() {
        super("bạn chưa được duyệt", 403);
    }
}