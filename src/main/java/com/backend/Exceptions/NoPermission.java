package com.backend.Exceptions;

public class NoPermission extends BusinessException {
    public NoPermission() {
        super("bạn không có quyền");
    }
}
