package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.SearchableByCategory;
import se.chasacademy.fjax26.sundsvall.model.SearchableByName;
import se.chasacademy.fjax26.sundsvall.model.SearchableByRole;
import se.chasacademy.fjax26.sundsvall.model.search.SearchableByCategory;
import se.chasacademy.fjax26.sundsvall.model.search.SearchableByName;
import se.chasacademy.fjax26.sundsvall.model.search.SearchableByRole;

import java.util.List;
import java.util.Locale;

public class SearchService {

    private SearchService() {}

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

    public static <T extends SearchableByRole> List<T> getByRole(Service<T> service, String roleString) {

        if (roleString == null || roleString.isBlank()) {
            return List.of();
        }

        String roleStringLowerCase = roleString.toLowerCase(Locale.ROOT);
        return service.getAll()
                .stream()
                .filter(t -> t.getRole()
                        .toString()
                        .toLowerCase(Locale.ROOT)
                        .contains(roleStringLowerCase))
                .toList();
    }
}
