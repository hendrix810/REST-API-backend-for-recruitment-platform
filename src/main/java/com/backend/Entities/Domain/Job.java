package com.backend.Entities.Domain;

import com.backend.Entities.JPA.CategoryJPA;
import com.backend.Enums.JobStatus;
import com.backend.Enums.JobType;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
public class Job {
    private int id;
    private int company_id;
    private Category category;
    private String title;
    private String description;
    private String requirements;
    private String benefits;
    private int salaryMin;
    private int salaryMax;
    private int salaryNegotiable;
    private String location;
    private JobType type;
    private String experienceLevel;
    private int vacanies;
    private LocalDate deadline;
    private JobStatus status;
    private int views;
    private Instant createdAt;
    private Instant updatedAt;
    private boolean isVip;
    private boolean isFeatured;

    public void setCategory(CategoryJPA jpa) {
        this.category.name = jpa.getName();
        this.category.slug = jpa.getSlug();
    }
    public CategoryJPA getJpaCategory(){
        Category curr = this.getCategory();
        return new CategoryJPA(curr.getId(),curr.getName(), curr.getSlug());
    }
}

@Getter
@Setter
class Category {
    Integer id;
    String name;
    String slug;

    protected Category(String name, String slug) {
        this.name = name;
        this.slug = slug;
    }

    public Category(Integer id, String name, String slug) {
        this.id = id;
        this.name = name;
        this.slug = slug;
    }
}
