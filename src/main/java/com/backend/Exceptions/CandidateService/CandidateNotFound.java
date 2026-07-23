package com.backend.Exceptions.CandidateService;

import com.backend.Exceptions.BusinessException;

public class CandidateNotFound extends BusinessException {
    public CandidateNotFound() {
        super("ứng viên không tồn tại", 404);
    }
}