package com.backend.Entities.DTO.JobController;

import com.backend.Entities.DTO.JobGetResponse;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.Job;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class GetJobsResponse {
    private List<JobGetResponse> jobs;
    private int total;
    private int page;
    private int limit;
    private int total_page;
    public GetJobsResponse(HashMap<Job, Company> requestJobs, Integer total, Integer limit, Integer page, Integer total_page) {
        this.jobs = new ArrayList<>();
        for (Map.Entry<Job,Company> entry:requestJobs.entrySet()) {
            this.jobs.add(new JobGetResponse(entry.getKey(),entry.getValue()));
        }
        this.total = total;
        this.page = page;
        this.limit = limit;
        this.total_page = total_page;
        System.out.println(this.jobs==null);
    }
}
