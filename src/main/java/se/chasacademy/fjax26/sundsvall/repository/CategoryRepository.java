package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Category;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository {

    default UUID generateRandomId() {
        return UUID.randomUUID();
    }

    void saveCategory(Category category);
    Optional<Category> findById(UUID id);
    List<Category> getCategories();
    boolean existsById(UUID id);
    boolean removeCategory(UUID id);
}
