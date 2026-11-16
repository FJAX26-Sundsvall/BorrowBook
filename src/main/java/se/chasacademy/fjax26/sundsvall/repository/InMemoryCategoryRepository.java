package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.AttributeDefinition;
import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.util.CategorySeeder;

import java.util.*;

public class InMemoryCategoryRepository implements CategoryRepository {
    private final Map<String, Category> categories;

    public InMemoryCategoryRepository() {
        this.categories = new HashMap<>();

        CategorySeeder.seedInitialCategories().forEach(this::save);
    }

    @Override
    public Category save(Category category) {
        categories.put(category.id(), category);
        return category;
    }

    @Override
    public Optional<Category> findById(String id) {
        return Optional.ofNullable(categories.get(id));
    }

    @Override
    public List<Category> findAll(){
        return List.copyOf(categories.values());
    }

    @Override
    public boolean existsById(String id) {
        return categories.containsKey(id);
    }

    @Override
    public boolean deleteById(String id) {
        return (categories.remove(id) != null);
    }

}
