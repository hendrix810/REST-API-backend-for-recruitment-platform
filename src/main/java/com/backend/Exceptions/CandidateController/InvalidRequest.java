package com.backend.Exceptions.CandidateController;

import com.backend.Exceptions.BusinessException;

public class InvalidRequest extends BusinessException {
    public InvalidRequest() {
        super("yêu cầu không hợp lệ", 400);
    }
}