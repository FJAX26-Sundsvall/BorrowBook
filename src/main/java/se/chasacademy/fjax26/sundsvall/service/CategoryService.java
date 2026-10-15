package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.repository.CategoryRepository;

import java.util.Set;

public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public void createCategory(String name) {
        categoryRepository.saveCategory(name);
    }

    public Set<String> getCategories() {
        return categoryRepository.getCategories();
    }

    public String getCategory(String name) {
        Set<String> categories = categoryRepository.getCategories();
        return categories.stream()
                .filter(value -> value.equals(name))
                .findFirst()
                .orElse(null);
    }

    public Set<String> getAll() {
        return Set.copyOf(categoryRepository.getCategories());
    }

    public void removeCategory(String trummor) {
        categoryRepository.removeCategory(trummor);
    }
}
