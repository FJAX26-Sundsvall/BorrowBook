package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.repository.CategoryRepository;

import java.util.List;
import java.util.UUID;

public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public void createCategory(String name, String displayName, UUID createdBy) {
        categoryRepository.saveCategory(new Category(categoryRepository.generateRandomId(), name, displayName, createdBy));
    }

    public List<Category> getCategories() {
        return categoryRepository.getCategories();
    }

    public Category getCategoryById(UUID id) {

        if (categoryRepository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Category not found");
        }

        return categoryRepository.findById(id).get();
    }

    public List<Category> getAll() {
        return categoryRepository.getCategories();
    }

    public void removeCategory(UUID name) {
        categoryRepository.removeCategory(name);
    }

    public List<Category> getCategoryByName(String name) {
        return categoryRepository.getCategories()
                .stream()
                .filter(category -> category.getDisplayName()
                        .equals(name))
                .toList();
    }
}
