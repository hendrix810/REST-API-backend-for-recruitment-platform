package com.backend.Exceptions.CandidateController;

import com.backend.Exceptions.BusinessException;

public class NoFileToUpload extends BusinessException {
    public NoFileToUpload() {
        super("không có file để upload", 400);
    }
}