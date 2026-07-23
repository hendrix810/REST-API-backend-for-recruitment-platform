package com.backend.Exceptions.AdminService;

import com.backend.Exceptions.BusinessException;

public class AlreadyApproved extends BusinessException {
    public AlreadyApproved() {
        super("công ty này đã được chấp thuận từ trước", 400);
    }
}