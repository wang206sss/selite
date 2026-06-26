package com.instrument.repository;

import com.instrument.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByNameAndType(String name, Category.CategoryType type);
    Optional<Category> findByCodeAndType(String code, Category.CategoryType type);
    List<Category> findByType(Category.CategoryType type);
    boolean existsByNameAndType(String name, Category.CategoryType type);
    void deleteByNameAndType(String name, Category.CategoryType type);
    long deleteByNameInAndType(List<String> names, Category.CategoryType type);
}