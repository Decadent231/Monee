package com.money.service;

import com.money.dto.CategoryRequest;
import com.money.entity.Category;
import com.money.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    private static final Long DEFAULT_USER_ID = 1L;

    public List<Category> getAllCategories() {
        return categoryMapper.selectByUserIdOrDefault(DEFAULT_USER_ID);
    }

    public List<Category> getCategoriesByType(String type) {
        return categoryMapper.selectByTypeAndUserIdOrDefault(type, DEFAULT_USER_ID);
    }

    public Optional<Category> getCategoryById(Long id) {
        return Optional.ofNullable(categoryMapper.selectById(id));
    }

    @Transactional
    public Category createCategory(CategoryRequest request) {
        Category category = new Category();
        category.setUserId(DEFAULT_USER_ID);
        category.setType(request.getType());
        category.setIcon(request.getIcon());
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setSort(request.getSort() == null ? 0 : request.getSort());
        LocalDateTime now = LocalDateTime.now();
        category.setCreatedAt(now);
        category.setUpdatedAt(now);
        
        categoryMapper.insert(category);
        return category;
    }

    @Transactional
    public Optional<Category> updateCategory(Long id, CategoryRequest request) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            return Optional.empty();
        }

        category.setType(request.getType());
        category.setIcon(request.getIcon());
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setSort(request.getSort() == null ? 0 : request.getSort());
        category.setUpdatedAt(LocalDateTime.now());

        categoryMapper.updateById(category);
        return Optional.of(category);
    }

    @Transactional
    public boolean deleteCategory(Long id) {
        return categoryMapper.deleteById(id) > 0;
    }
}
