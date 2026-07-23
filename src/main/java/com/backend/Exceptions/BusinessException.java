package com.backend.Exceptions;

import lombok.Getter;

import java.util.Arrays;

@Getter
public class BusinessException extends Exception {
    public boolean isLogged;
    private final int statusCode;

    public BusinessException(String message,int StatusCode)
    {
        super(message);
        this.isLogged = false;
        this.statusCode = StatusCode;
    }
    public BusinessException(String message)
    {
        super(message);
        this.isLogged = false;
        this.statusCode = 400;
    }

    @Override
    public String getMessage() {
        this.isLogged = true;
        return super.getMessage();
    }

    public String getLocation() {
        StackTraceElement origin = Arrays.stream(this.getStackTrace())
                .filter(e -> e.getClassName().startsWith("com.backend"))
                .findFirst()
                .orElse(null);

        assert origin != null;
        return ("{"+origin.getClassName()+"}.{"+origin.getClassName()+"}({"+origin.getMethodName()+"}:{"+origin.getLineNumber()+"})");
    }
}

