package se.chasacademy.fjax26.sundsvall.service.searchservice;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryUserRepository;
import se.chasacademy.fjax26.sundsvall.service.SearchService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UserSearchServiceTest {

    @Test
    void shouldGetUserByName() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository());
        SearchService<User> searchService = new UserSearchService(userService);
        userService.createUser("Kalle", "kalle@mail.com", UserRole.MEMBER);
        userService.createUser("Mr Admin", "admin@mail.com", UserRole.ADMIN);

        // Act
        List<User> actual = searchService.getByName("Kalle");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Kalle", actual.getFirst().getName());
    }

    @Test
    void getByNameShouldMatchPartOfNameAndIgnoreCase() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository());
        SearchService<User> searchService = new UserSearchService(userService);
        userService.createUser("Kalle", "kalle@mail.com", UserRole.MEMBER);
        userService.createUser("Mr Admin", "admin@mail.com", UserRole.ADMIN);

        // Act
        List<User> actual = searchService.getByName("KAL");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Kalle", actual.getFirst().getName());
    }

    @Test
    void getByNameShouldReturnEmptyListWhenNoMatch() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository());
        SearchService<User> searchService = new UserSearchService(userService);
        userService.createUser("Kalle", "kalle@mail.com", UserRole.MEMBER);

        // Act
        List<User> actual = searchService.getByName("xyz");

        // Assert
        assertTrue(actual.isEmpty());
    }

    @Test
    void getByNameShouldReturnEmptyListWhenNameIsNullOrBlank() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository());
        SearchService<User> searchService = new UserSearchService(userService);
        userService.createUser("Mr Admin", "admin@mail.com", UserRole.ADMIN);

        // Act & Assert
        assertTrue(searchService.getByName(null).isEmpty());
        assertTrue(searchService.getByName("").isEmpty());
        assertTrue(searchService.getByName(" ").isEmpty());
    }

    @Test
    void shouldGetUsersByRole() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository());
        SearchService<User> searchService = new UserSearchService(userService);
        userService.createUser("Kalle", "kalle@mail.com", UserRole.MEMBER);
        userService.createUser("Mr Admin", "admin@mail.com", UserRole.ADMIN);
        userService.createUser("Mr Leader", "leader@mail.com", UserRole.LEADER);

        // Act
        List<User> actual = searchService.getByCategory("ADMIN");

        // Assert
        assertEquals(1, actual.size());
        assertEquals(UserRole.ADMIN, actual.getFirst().getRole());
    }

    @Test
    void getByCategoryShouldMatchPartOfRoleAndIgnoreCase() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository());
        SearchService<User> searchService = new UserSearchService(userService);
        userService.createUser("Kalle", "kalle@mail.com", UserRole.MEMBER);
        userService.createUser("Mr Leader", "leader@mail.com", UserRole.LEADER);

        // Act
        List<User> actual = searchService.getByCategory("lead");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Mr Leader", actual.getFirst().getName());
    }

    @Test
    void getByCategoryShouldReturnEmptyListWhenRoleIsNullOrBlank() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository());
        SearchService<User> searchService = new UserSearchService(userService);
        userService.createUser("Kalle", "kalle@mail.com", UserRole.MEMBER);

        // Act & Assert
        assertTrue(searchService.getByCategory(null).isEmpty());
        assertTrue(searchService.getByCategory("").isEmpty());
        assertTrue(searchService.getByCategory(" ").isEmpty());
    }
}
