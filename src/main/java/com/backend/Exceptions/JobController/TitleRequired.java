package com.backend.Exceptions.JobController;

import com.backend.Exceptions.BusinessException;

public class TitleRequired extends BusinessException {
    public TitleRequired() {
        super("title của job không được trống", 400);
    }
}