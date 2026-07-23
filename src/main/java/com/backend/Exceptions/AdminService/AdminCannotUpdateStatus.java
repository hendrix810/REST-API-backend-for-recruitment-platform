package com.backend.Exceptions.AdminService;

import com.backend.Exceptions.BusinessException;

public class AdminCannotUpdateStatus extends BusinessException {
    public AdminCannotUpdateStatus() {
        super("tài khoản admin không được phép cập nhật trạng thái", 400);
    }
}