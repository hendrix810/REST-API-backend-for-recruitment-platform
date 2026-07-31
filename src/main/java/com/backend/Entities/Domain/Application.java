package com.backend.Entities.Domain;

import com.backend.Enums.ApplicationStatus;
import com.backend.Exceptions.BusinessException;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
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
    private BigDecimal aiScore;
    private String aiLabel;
    private Instant aiAnalyzedAt;
    private String statusNote;

    public ApplicationHistory setStatus(ApplicationStatus status, String note, User user) throws BusinessException {
        ApplicationHistory history = new ApplicationHistory(this.id,this.status,status,note,user);
        this.status = status;
        return history;
    }
}
