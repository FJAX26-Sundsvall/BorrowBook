package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.AttributeDefinition;
import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.repository.CategoryRepository;

import java.util.List;
import java.util.UUID;

public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public void createCategory(String idName, String displayName, UUID createdBy, List<AttributeDefinition> attributes) {
        categoryRepository.saveCategory(new Category(idName, displayName, createdBy, attributes));
    }

    public List<Category> getCategories() {
        return categoryRepository.getCategories();
    }

    public Category getCategoryById(String idName) {

        if (categoryRepository.findById(idName).isEmpty()) {
            throw new IllegalArgumentException("Category not found");
        }

        return categoryRepository.findById(idName).get();
    }

    public List<Category> getAll() {
        return categoryRepository.getCategories();
    }

    public void removeCategory(String idName) {
        categoryRepository.removeCategory(idName);
    }

    public List<Category> getCategoryByName(String idName) {
        return categoryRepository.getCategories()
                .stream()
                .filter(category -> category.displayName()
                        .equals(idName))
                .toList();
    }
}
