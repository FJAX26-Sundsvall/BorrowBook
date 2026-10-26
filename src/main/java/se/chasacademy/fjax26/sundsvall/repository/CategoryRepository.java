package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    void saveCategory(Category category);
    Optional<Category> findById(String categoryId);
    List<Category> getCategories();
    boolean existsById(String categoryId);
    boolean removeCategory(String categoryId);
}
