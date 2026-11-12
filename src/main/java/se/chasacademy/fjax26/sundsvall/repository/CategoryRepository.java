package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Category;

import java.util.List;
import java.util.Optional;

/// Storage contract for [Category] definitions, keyed by the category's string ID.
public interface CategoryRepository {

    /// Stores a category. Saving a category whose ID already exists replaces the previous version.
    ///
    /// @param category Category to store.
    void saveCategory(Category category);

    /// Looks up a category by ID.
    ///
    /// @param categoryId Category ID.
    /// @return The matching category, or empty if none exists.
    Optional<Category> findById(String categoryId);

    /// Returns all categories.
    ///
    /// @return All categories.
    List<Category> getCategories();

    /// Checks whether a category with the given ID exists.
    ///
    /// @param categoryId Category ID.
    /// @return `true` if a category exists.
    boolean existsById(String categoryId);

    /// Removes the category with the given ID.
    ///
    /// @param categoryId Category ID.
    /// @return `true` if a category was removed, `false` if none existed.
    boolean removeCategory(String categoryId);
}
