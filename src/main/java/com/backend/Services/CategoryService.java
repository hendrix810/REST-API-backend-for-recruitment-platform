package com.backend.Services;

import com.backend.Entities.JPA.CategoryJPA;
import com.backend.Repositories.JPA.CategoryJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryJpaRepository categoryJpaRepository;

    public CategoryJPA CreateCategory(String name, String slug) {
        CategoryJPA category = new CategoryJPA();
        category.setName(name);
        category.setSlug(slug);
        return categoryJpaRepository.save(category);
    }

    public CategoryJPA ReadCategory(int id) {
        return categoryJpaRepository.findById(id).orElse(null);
    }

    public List<CategoryJPA> ReadAllCategories() {
        return categoryJpaRepository.findAll();
    }

    public CategoryJPA UpdateCategory(int id, String name, String slug) {
        CategoryJPA category = categoryJpaRepository.findById(id).orElse(null);
        if (category == null) return null;
        if (name != null) category.setName(name);
        if (slug != null) category.setSlug(slug);
        return categoryJpaRepository.save(category);
    }

    public void DeleteCategory(int id) {
        categoryJpaRepository.deleteById(id);
    }
}
