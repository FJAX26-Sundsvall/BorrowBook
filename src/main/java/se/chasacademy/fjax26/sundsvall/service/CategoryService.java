package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.AttributeDefinition;
import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.repository.CategoryRepository;

import java.util.List;
import java.util.UUID;

/// Service layer for managing [Category] definitions and their allowed [AttributeDefinition]s.
///
/// Persistence goes through a [CategoryRepository].
public class CategoryService {
    private final CategoryRepository categoryRepository;

    /// Creates a new service backed by the given repository.
    ///
    /// @param categoryRepository Storage for categories.
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /// Creates and persists a new category. Saving an existing ID overwrites the previous category.
    ///
    /// @param id          Unique category ID (e.g. `"SPORT"`).
    /// @param displayName Human-readable name.
    /// @param createdBy   ID of the user creating the category.
    /// @param attributes  Attribute definitions allowed on equipment in this category; may be null for none.
    /// @return The created category.
    /// @throws IllegalArgumentException if id or displayName is null or blank.
    /// @throws NullPointerException     if createdBy is null.
    public Category createCategory(String id, String displayName, UUID createdBy, List<AttributeDefinition> attributes) {
        Category category = new Category(id, displayName, createdBy, attributes);
        categoryRepository.saveCategory(category);
        return category;
    }

    /// Returns all categories.
    ///
    /// @return List of all categories.
    public List<Category> getAll() {
        return categoryRepository.getCategories();
    }

    /// Looks up a category by its ID.
    ///
    /// @param id Category ID.
    /// @return The matching category.
    /// @throws IllegalArgumentException if no category has the given ID.
    public Category getCategoryById(String id) {

        if (categoryRepository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Category not found");
        }

        return categoryRepository.findById(id).get();
    }

    /// Removes the category with the given ID. Does nothing if no such category exists.
    ///
    /// @param id Category ID.
    public void removeCategory(String id) {
        categoryRepository.removeCategory(id);
    }

    /// Finds categories whose display name exactly equals the given text (case-sensitive).
    ///
    /// @param displayName Display name to match.
    /// @return List of matching categories; empty if none match.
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
