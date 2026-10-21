package se.chasacademy.fjax26.sundsvall.service.searchservice;

import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.service.SearchService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.util.List;
import java.util.Locale;

public class UserSearchService implements SearchService<User> {

    private final UserService userService;

    public UserSearchService(UserService userService) {
        this.userService = userService;
    }

    @Override
    public List<User> getByName(String name) {

        if (name == null || name.isBlank()) {
            return List.of();
        }

        String nameLowerCase = name.toLowerCase(Locale.ROOT);

        return userService.getAll().stream()
                .filter(user -> user.getName()
                        .toLowerCase(Locale.ROOT)
                        .contains(nameLowerCase))
                .toList();
    }

    @Override
    public List<User> getByCategory(String categoryString) {

        if (categoryString == null || categoryString.isBlank()) {
            return List.of();
        }

        String categoryLowerCase = categoryString.toLowerCase(Locale.ROOT);

        return userService.getAll().stream()
                .filter(user -> user.getRole().name()
                        .toLowerCase(Locale.ROOT)
                        .contains(categoryLowerCase))
                .toList();
    }
}
