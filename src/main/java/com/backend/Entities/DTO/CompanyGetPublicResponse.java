package com.backend.Entities.DTO;

import com.backend.Entities.Domain.Company;
import com.backend.Enums.CompanyStatus;
import lombok.Getter;

import java.time.Instant;

public record CompanyGetPublicResponse(
    int id,
    int user_id,
    String company_name,
    String tax_code,
    String description,
    String logo_url,
    String website,
    String address,
    String scale,
    CompanyStatus status,
    Instant created_at,
    String email
) {

    public CompanyGetPublicResponse(Company com, String domain) {
        this(com.getId(), com.getUserId(), com.getCompanyName(), com.getTaxCode(), com.getDescription(),
             (com.getLogoUrl() != null && !com.getLogoUrl().isBlank()) ? domain + com.getLogoUrl() : null,
             com.getWebsite(), com.getAddress(), com.getScale(), com.getCompanyStatus(), com.getCreatedAt(), com.getEmail());
    }
}
