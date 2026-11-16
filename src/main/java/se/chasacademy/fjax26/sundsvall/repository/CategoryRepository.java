package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    Category save(Category category);
    Optional<Category> findById(String categoryId);
    List<Category> findAll();
    boolean existsById(String categoryId);
    boolean deleteById(String categoryId);
}
