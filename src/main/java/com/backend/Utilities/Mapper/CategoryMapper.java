package com.backend.Utilities.Mapper;

import com.backend.Entities.Domain.Category;
import com.backend.Entities.JPA.CategoryJPA;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {
    public Category toDomain(CategoryJPA jpa){
        return new Category(jpa.getId(),jpa.getName(),jpa.getSlug());
    }
    public CategoryJPA toJPA(Category domain){
        return new CategoryJPA(domain.getId(),domain.getName(), domain.getSlug());
    }
}
