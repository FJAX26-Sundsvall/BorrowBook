package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.SearchableByCategory;
import se.chasacademy.fjax26.sundsvall.model.SearchableByName;

import java.util.List;
import java.util.Locale;

public class SearchService {

    public static <T extends SearchableByName> List<T> getByName(Service<T> service, String name) {
        if (name == null || name.isBlank()) {
            return List.of();
        }

        String nameLowerCase = name.toLowerCase(Locale.ROOT);
        return service.getAll()
                .stream()
                .filter(t -> t.getName()
                        .toLowerCase(Locale.ROOT)
                        .contains(nameLowerCase))
                .toList();
    }

    public static <T extends SearchableByCategory> List<T> getByCategory(Service<T> service, String categoryString) {

        if (categoryString == null || categoryString.isBlank()) {
            return List.of();
        }

        String categoryLowerCase = categoryString.toLowerCase(Locale.ROOT);
        return service.getAll()
                .stream()
                .filter(t -> t.getCategory()
                        .toLowerCase(Locale.ROOT)
                        .contains(categoryLowerCase))
                .toList();
    }
}
