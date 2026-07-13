package com.backend.Entities.DTO;

import com.backend.Entities.Domain.Company;

public record CompanyPatchResponse(String message, CompanyGetPublicResponse profile) {
    public CompanyPatchResponse(CompanyGetPublicResponse profile) {
        this("Cập nhật hồ sơ công ty thành công", profile);
    }
}
