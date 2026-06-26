package com.instrument.service.impl;

import com.instrument.entity.Category;
import com.instrument.repository.CategoryRepository;
import com.instrument.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void addCategory(String name, Category.CategoryType type) {
        addCategory(name, "", null, type);
    }

    @Override
    public void addCategory(String name, String description, Category.CategoryType type) {
        addCategory(name, description, null, type);
    }

    @Override
    public void addCategory(String name, String description, String code, Category.CategoryType type) {
        if (!existsCategory(name, type)) {
            Category category = new Category(name, type);
            if (description != null) category.setDescription(description);
            if (code != null && !code.isBlank()) category.setCode(code);
            categoryRepository.save(category);
        } else {
            throw new RuntimeException("分类已存在");
        }
    }

    @Override
    @Transactional
    public void deleteCategory(String name, Category.CategoryType type) {
        String normalized = name == null ? null : name.trim();
        if (normalized != null && existsCategory(normalized, type)) {
            categoryRepository.deleteByNameAndType(normalized, type);
        } else {
            throw new RuntimeException("分类不存在");
        }
    }

    @Override
    @Transactional
    public int deleteCategories(List<String> names, Category.CategoryType type) {
        if (names == null || names.isEmpty()) return 0;
        List<String> normalized = names.stream()
                .filter(n -> n != null)
                .map(String::trim)
                .filter(n -> !n.isEmpty())
                .distinct()
                .collect(java.util.stream.Collectors.toList());
        if (normalized.isEmpty()) return 0;
        long deleted = categoryRepository.deleteByNameInAndType(normalized, type);
        return (int) deleted;
    }

    @Override
    public void updateCategory(String oldName, String newName, Category.CategoryType type) {
        updateCategory(oldName, newName, null, null, type);
    }

    @Override
    public void updateCategory(String oldName, String newName, String description, Category.CategoryType type) {
        updateCategory(oldName, newName, description, null, type);
    }

    @Override
    public void updateCategory(String oldName, String newName, String description, String code, Category.CategoryType type) {
        if (!existsCategory(oldName, type)) {
            throw new RuntimeException("原分类不存在");
        }
        if (!oldName.equals(newName) && existsCategory(newName, type)) {
            throw new RuntimeException("新分类已存在");
        }
        Category category = categoryRepository.findByNameAndType(oldName, type)
                .orElseThrow(() -> new RuntimeException("分类不存在"));
        category.setName(newName);
        if (description != null) category.setDescription(description);
        if (code != null) category.setCode(code);
        categoryRepository.save(category);
    }

    @Override
    public Category findByCode(String code, Category.CategoryType type) {
        return categoryRepository.findByCodeAndType(code, type).orElse(null);
    }

    @Override
    public List<String> getCategoriesByType(Category.CategoryType type) {
        return categoryRepository.findByType(type).stream()
                .map(Category::getName)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsCategory(String name, Category.CategoryType type) {
        return categoryRepository.existsByNameAndType(name, type);
    }

    @Override
    public List<Category> getCategoryEntitiesByType(Category.CategoryType type) {
        return categoryRepository.findByType(type);
    }

    @Override
    public String getCategoryDescription(String name, Category.CategoryType type) {
        return categoryRepository.findByNameAndType(name, type)
                .map(Category::getDescription)
                .orElse("");
    }

    @Override
    public void updateCode(String name, String code, Category.CategoryType type) {
        Category category = categoryRepository.findByNameAndType(name, type)
                .orElseThrow(() -> new RuntimeException("分类不存在: " + name));
        category.setCode(code);
        categoryRepository.save(category);
    }
}