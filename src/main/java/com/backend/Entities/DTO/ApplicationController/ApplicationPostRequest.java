package com.backend.Entities.DTO.ApplicationController;

import com.backend.Entities.Domain.Candidate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class ApplicationPostRequest {
    private int jobId;
    private Candidate candidate;
    private MultipartFile file;
    private String coverLetter;

    public ApplicationPostRequest(int jobId) {
        this.jobId = jobId;
    }

    public ApplicationPostRequest() {
    }
}
