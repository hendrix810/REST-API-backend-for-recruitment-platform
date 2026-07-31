package com.backend.Entities.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SystemStatsGetResponse {
    private int total_users;
    private int total_companies;
    private int total_candidates;
    private int pending_companies;
    private int total_jobs;
    private int active_jobs;
    private int total_applications;
}
