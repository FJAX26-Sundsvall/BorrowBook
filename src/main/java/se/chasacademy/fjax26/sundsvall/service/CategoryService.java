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

    public Category createCategory(String id, String displayName, UUID createdBy, List<AttributeDefinition> attributes) {
        Category category = new Category(id, displayName, createdBy, attributes);
        categoryRepository.saveCategory(category);
        return category;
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

    public void removeCategory(String id) {
        categoryRepository.removeCategory(id);
    }

    public List<Category> getCategoryByDisplayName(String displayName) {
        return categoryRepository.getCategories()
                .stream()
                .filter(category -> category.displayName()
                        .equals(displayName))
                .toList();
    }


    /// flatMap() flattens the attributes from each category.
    /// Instead of getting a stream of lists, it flattens them into a single stream of AttributeDefinitions.
    /// distinct() removes all duplicates based on equals/hashCode.
    ///
    /// @return a list of unique attribute definitions across all categories.
    /// Useful for front-end autocomplete when an Admin adds new categories,
    /// avoiding the need for a dedicated attribute repository.

    public List<AttributeDefinition> getExistingAttributeDefinitions() {
        return categoryRepository.getCategories().stream()
                .flatMap(category -> category.allowedAttributes().stream())
                .distinct()
                .toList();
    }
}
