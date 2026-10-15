package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {
    void saveCategory(Category category);
    Optional<Category> findById(String id);
    public List<Category> getCategories();
    boolean existsById(String id);
    boolean removeCategory(String id);
}
