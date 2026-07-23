package com.backend.Exceptions.PaymentService;

import com.backend.Exceptions.BusinessException;

public class PackageNotFound extends BusinessException {
    public PackageNotFound() {
        super("gói không tồn tại", 404);
    }
}