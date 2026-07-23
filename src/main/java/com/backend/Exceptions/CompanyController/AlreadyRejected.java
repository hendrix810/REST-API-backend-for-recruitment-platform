package com.backend.Exceptions.CompanyController;

import com.backend.Exceptions.BusinessException;

public class AlreadyRejected extends BusinessException {
    public AlreadyRejected() {
        super("công ty này đã bị từ chối từ trước", 400);
    }
}