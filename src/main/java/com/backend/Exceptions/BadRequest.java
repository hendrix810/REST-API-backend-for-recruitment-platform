package com.backend.Exceptions;

public class BadRequest extends BusinessException {
    public BadRequest() {
        super("yêu cầu không hợp lệ");
    }
}
