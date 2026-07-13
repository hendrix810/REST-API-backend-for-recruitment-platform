package com.backend.Services;

import com.backend.Entities.Domain.Category;
import com.backend.Entities.JPA.CategoryJPA;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.CategoryJpaRepository;
import com.backend.Utilities.Mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryJpaRepository categoryJpaRepository;
    private final CategoryMapper categoryMapper;

    public Category CreateCategory(String name) {
        String slug = name.toLowerCase().trim().replace(" ","-");
        Category category = new Category(name,slug);
        return categoryMapper.toDomain(categoryJpaRepository.save(categoryMapper.toJPA(category)));
    }

    public CategoryJPA ReadCategory(int id) {
        return categoryJpaRepository.findById(id).orElse(null);
    }

    public List<Category> ReadAllCategories() {
        return categoryJpaRepository.findAll().stream().map(categoryMapper::toDomain).sorted(Comparator.comparing(Category::getName)).toList();
    }

    public CategoryJPA UpdateCategory(int id, String name, String slug) {
        CategoryJPA category = categoryJpaRepository.findById(id).orElse(null);
        if (category == null) return null;
        if (name != null) category.setName(name);
        if (slug != null) category.setSlug(slug);
        return categoryJpaRepository.save(category);
    }

    public void DeleteCategory(int id) throws BusinessException {
        if(!categoryJpaRepository.existsById(id)) throw new BusinessException("danh mục công việc này không tồn tại");
        categoryJpaRepository.deleteById(id);
    }
}
