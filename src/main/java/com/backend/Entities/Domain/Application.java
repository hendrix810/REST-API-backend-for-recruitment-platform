package com.backend.Entities.Domain;

import com.backend.Enums.ApplicationStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class Application {
    private int id;
    private int jobId;
    private int candidateId;
    private String cvUrl;
    private String coverLetter;
    private ApplicationStatus status;
    private Instant appliedAt;
    private Instant updatedAt;
}
