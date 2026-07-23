package com.backend.Exceptions.CandidateService;

import com.backend.Exceptions.BusinessException;

public class AlreadySaved extends BusinessException {
    public AlreadySaved() {
        super("bạn đã lưu công việc này rồi", 400);
    }
}