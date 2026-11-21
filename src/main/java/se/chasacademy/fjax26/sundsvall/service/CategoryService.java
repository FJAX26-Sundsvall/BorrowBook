package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.CategoryRepository;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ActivityService activityService;

    public CategoryService(CategoryRepository categoryRepository, ActivityService activityService) {
        this.categoryRepository = categoryRepository;
        this.activityService = activityService;
    }

    public Category createCategory(User performedBy, String id, String displayName, UUID createdBy, List<AttributeDefinition> attributes) {
        Objects.requireNonNull(performedBy, "Performed by cannot be null");

        if (performedBy.getRole() != UserRole.LEADER && performedBy.getRole() != UserRole.ADMIN) {
            activityService.logActivity(performedBy.getId(), ActivityType.UNAUTHORIZED_ACCESS, "Attempt at creating category");
            throw new SecurityException("Unauthorized attempt at creating category");
        }

        Category category = new Category(id, displayName, createdBy, attributes);
        categoryRepository.save(category);
        activityService.logActivity(performedBy.getId(),ActivityType.CATEGORY_CREATED, "Category successfully created");
        return category;
    }

    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    public Category getCategoryById(String id) {

        if (categoryRepository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Category not found");
        }

        return categoryRepository.findById(id).get();
    }

    public void removeCategory(User performedBy, String id) {
        Objects.requireNonNull(performedBy, "Performed by cannot be null");

        if (performedBy.getRole() != UserRole.LEADER && performedBy.getRole() != UserRole.ADMIN) {
            activityService.logActivity(performedBy.getId(), ActivityType.UNAUTHORIZED_ACCESS, "Attempt at removing category");
            throw new SecurityException("Unauthorized attempt at removing category");
        }


        categoryRepository.deleteById(id);
        activityService.logActivity(performedBy.getId(), ActivityType.CATEGORY_REMOVED, "Category successfully removed");
    }

    public List<Category> getCategoryByDisplayName(String displayName) {
        return categoryRepository.findAll()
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
        return categoryRepository.findAll().stream()
                .flatMap(category -> category.allowedAttributes().stream())
                .distinct()
                .toList();
    }
}
