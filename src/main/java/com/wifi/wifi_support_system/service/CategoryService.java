package com.wifi.wifi_support_system.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.wifi.wifi_support_system.exception.NotFoundException;
import com.wifi.wifi_support_system.model.Category;
import com.wifi.wifi_support_system.repository.CategoryRepository;

/** Category management (admin) and category list for the complaint form. */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getActiveCategories() {
        return categoryRepository.findActive();
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public void addCategory(Category c) {
        c.setCategoryName(Validator.required(c.getCategoryName(), "Category name"));
        categoryRepository.save(c);
    }

    public void updateCategory(int id, Category c) {
        categoryRepository.findById(id).orElseThrow(() -> new NotFoundException("Category " + id + " not found."));
        c.setCategoryName(Validator.required(c.getCategoryName(), "Category name"));
        categoryRepository.update(id, c);
    }

    public void deleteCategory(int id) {
        if (categoryRepository.delete(id) == 0) {
            throw new NotFoundException("Category " + id + " not found.");
        }
    }
}
