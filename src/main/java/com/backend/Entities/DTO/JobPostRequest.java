package com.backend.Entities.DTO;

import com.backend.Enums.JobType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

public record JobPostRequest (
    String title,
    String description,
    String requirements,
    String benefits,
    BigDecimal salary_min,
    BigDecimal salary_max,
    Boolean salary_negotiable,
    String location,
    String job_type,
    String experience_level,
    Integer vacancies,
    LocalDate deadline,
    Integer category_id,
    Boolean is_vip,
    Boolean is_featured
) { }
