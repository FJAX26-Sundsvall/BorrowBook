package se.chasacademy.fjax26.sundsvall.service.searchservice;

import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.SearchService;

import java.util.List;
import java.util.Locale;

public class CategorySearchService implements SearchService<Category> {

    private final CategoryService categoryService;

    public CategorySearchService(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Override
    public List<Category> getByName(String name) {

        if (name == null || name.isBlank()) {
            return List.of();
        }

        String nameLowerCase = name.toLowerCase(Locale.ROOT);
        return categoryService.getCategories()
                .stream()
                .filter(category -> category.displayName()
                        .toLowerCase(Locale.ROOT)
                        .contains(nameLowerCase))
                .toList();
    }

    @Override
    public List<Category> getByCategory(String categoryString) {

        if (categoryString == null || categoryString.isBlank()) {
            return List.of();
        }

        String categoryLowerCase = categoryString.toLowerCase(Locale.ROOT);
        return categoryService.getCategories()
                .stream()
                .filter(category -> category.idName()
                        .toLowerCase(Locale.ROOT)
                        .contains(categoryLowerCase))
                .toList();
    }
}
