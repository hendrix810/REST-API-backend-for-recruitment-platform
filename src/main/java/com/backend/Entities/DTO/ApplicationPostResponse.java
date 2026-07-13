package com.backend.Entities.DTO;

import com.backend.Entities.Domain.Application;

public record ApplicationPostResponse(
    String message,
    int ApplicationID
) {
    public ApplicationPostResponse(Application application) {
        this("ứng tuyển thành công", application.getId());
    }
}
