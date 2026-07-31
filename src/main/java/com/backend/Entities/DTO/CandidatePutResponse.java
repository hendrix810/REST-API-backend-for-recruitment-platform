package com.backend.Entities.DTO;

import com.backend.Entities.Domain.Candidate;

public class CandidatePutResponse {
    public final String message = "Cập nhật thành công";
    public final CandidateGetResponse profile;

    public CandidatePutResponse(Candidate profile, String domain, String presignedCvUrl) {
        this.profile = new CandidateGetResponse(profile, domain, presignedCvUrl);
    }
}
