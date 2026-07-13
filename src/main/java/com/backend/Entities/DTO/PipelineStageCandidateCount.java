package com.backend.Entities.DTO;

import com.backend.Enums.ApplicationStatus;
import lombok.Getter;

import java.util.HashMap;

@Getter
public class PipelineStageCandidateCount {
    private ApplicationStatus status;
    private int count;

    public PipelineStageCandidateCount(ApplicationStatus status, int count) {
        this.status = status;
        this.count = count;
    }
}
