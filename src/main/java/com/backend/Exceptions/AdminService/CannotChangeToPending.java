package com.backend.Exceptions.AdminService;

import com.backend.Exceptions.BusinessException;

public class CannotChangeToPending extends BusinessException {
    public CannotChangeToPending() {
        super("không được chuyển về trạng thái chờ xét duyệt", 400);
    }
}