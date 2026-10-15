package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.repository.CategoryRepository;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public void createCategory(String id, String displayName, UUID createdBy) {
        categoryRepository.saveCategory(new Category(id, displayName, createdBy));
    }

    public List<Category> getCategories() {
        return categoryRepository.getCategories();
    }

    public Category getCategoryById(String id) {

        if (categoryRepository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Category not found");
        }

        return categoryRepository.findById(id).get();
    }

    public List<Category> getAll() {
        return categoryRepository.getCategories();
    }

    public void removeCategory(String trummor) {
        categoryRepository.removeCategory(trummor);
    }
}
