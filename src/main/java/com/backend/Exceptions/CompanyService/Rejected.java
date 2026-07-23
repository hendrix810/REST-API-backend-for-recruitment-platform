package com.backend.Exceptions.CompanyService;

import com.backend.Exceptions.BusinessException;

public class Rejected extends BusinessException {
    public Rejected() {
        super("bạn không có quyền để làm điều này", 403);
    }
}