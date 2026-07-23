package com.backend.Exceptions.CandidateService;

import com.backend.Exceptions.BusinessException;

public class NotCandidate extends BusinessException {
    public NotCandidate() {
        super("bạn không phải ứng viên", 403);
    }
}