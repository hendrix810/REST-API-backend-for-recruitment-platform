package com.backend.Entities.Domain;

import com.backend.Enums.ApplicationStatus;
import com.backend.Exceptions.BusinessException;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class ApplicationHistory {
    private Integer id;
    private Integer applicationId;
    private ApplicationStatus fromStatus;
    private ApplicationStatus toStatus;
    private String note;
    private Integer changedByUserId;
    private String changedByEmail;
    private Instant changedAt;

    public ApplicationHistory(Integer applicationId, ApplicationStatus oldStatus, ApplicationStatus newStatus, String note, User actionUser) throws BusinessException {
        this.applicationId = applicationId;
        this.fromStatus = oldStatus;
        this.toStatus = newStatus;
        this.note = note;
        if (newStatus.equals(ApplicationStatus.rejected)&&note==null||note.isBlank()) throw new BusinessException("vui lòng cung cấp lý do để từ chối");
        if (note.length()<=3) throw new BusinessException("lý do chưa đủ dài");
        this.changedByEmail = actionUser.getEmail();
        this.changedByUserId = actionUser.getUserId();
        this.changedAt = Instant.now();
    }

    public ApplicationHistory() {
    }
}
