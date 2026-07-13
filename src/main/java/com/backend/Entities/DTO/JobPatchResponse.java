package com.backend.Entities.DTO;

import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.Job;

public record JobPatchResponse(
    String message,
    JobDetailed job
) {

    public JobPatchResponse(Job job, Company com) {
        this("Cập nhật thành công", new JobDetailed(job, com));
    }
}
