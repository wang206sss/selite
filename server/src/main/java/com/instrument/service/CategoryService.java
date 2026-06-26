package com.instrument.service;

import com.instrument.entity.Category;

import java.util.List;
import java.util.Set;

public interface CategoryService {
    // 添加分类（含描述+code）
    void addCategory(String name, String description, String code, Category.CategoryType type);

    // 添加分类（含描述，无code）
    void addCategory(String name, String description, Category.CategoryType type);

    // 添加分类（无描述，兼容旧代码）
    void addCategory(String name, Category.CategoryType type);

    // 删除分类
    void deleteCategory(String name, Category.CategoryType type);

    // 更新分类（含描述+code）
    void updateCategory(String oldName, String newName, String description, String code, Category.CategoryType type);

    // 更新分类（含描述，无code）
    void updateCategory(String oldName, String newName, String description, Category.CategoryType type);

    // 更新分类（无描述，兼容旧代码）
    void updateCategory(String oldName, String newName, Category.CategoryType type);

    // 根据code查找分类
    Category findByCode(String code, Category.CategoryType type);

    // 获取指定类型的所有分类名称
    List<String> getCategoriesByType(Category.CategoryType type);

    // 获取指定类型的分类实体列表（含描述）
    List<Category> getCategoryEntitiesByType(Category.CategoryType type);

    // 获取分类描述
    String getCategoryDescription(String name, Category.CategoryType type);

    // 检查分类是否存在
    boolean existsCategory(String name, Category.CategoryType type);

    // 批量删除分类
    int deleteCategories(List<String> names, Category.CategoryType type);

    // 单独更新标识码
    void updateCode(String name, String code, Category.CategoryType type);
}