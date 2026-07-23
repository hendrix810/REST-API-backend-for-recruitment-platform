package com.backend.Exceptions.CandidateService;

import com.backend.Exceptions.BusinessException;

public class NotSavedAnyJob extends BusinessException {
    public NotSavedAnyJob() {
        super("bạn chưa lưu công việc nào", 400);
    }
}