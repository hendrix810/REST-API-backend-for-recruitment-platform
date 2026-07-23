package com.backend.Exceptions.CandidateController;

import com.backend.Exceptions.BusinessException;

public class NoPermission extends BusinessException {
    public NoPermission() {
        super("bạn không có quyền", 403);
    }
}