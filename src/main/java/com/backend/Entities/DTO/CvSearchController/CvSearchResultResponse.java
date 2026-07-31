package com.backend.Entities.DTO.CvSearchController;

import lombok.Getter;

import java.util.List;

@Getter
public class CvSearchResultResponse {
    private final List<CvSearchCandidateResponse> candidates;
    private final int total;
    private final int page;
    private final int totalPages;
    private final int cv_views_used;
    private final int cv_views_limit;

    public CvSearchResultResponse(List<CvSearchCandidateResponse> candidates, int total, int page, int totalPages,
                                   int cvViewsUsed, int cvViewsLimit) {
        this.candidates = candidates;
        this.total = total;
        this.page = page;
        this.totalPages = totalPages;
        this.cv_views_used = cvViewsUsed;
        this.cv_views_limit = cvViewsLimit;
    }
}
