package com.backend.Entities.DTO;

import com.backend.Entities.Domain.Category;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.Job;
import lombok.Getter;


@Getter
public class JobDetailed {
    private final Job job;
    private final Company com;

    public JobDetailed(Job job, Company com) {
        this.job = job;
        this.com = com;
    }
}
