package se.chasacademy.fjax26.sundsvall.service.searchservice;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryUserRepository;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.SearchService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

public class UserSearchServiceTest {

    @Test
    void shouldGetUserByName() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);

        UserService userService = new UserService(new InMemoryUserRepository(), equipmentService);
        userService.createUser("Kalle", "kalle@mail.com", UserRole.MEMBER);
        userService.createUser("Mr Admin", "admin@mail.com", UserRole.ADMIN);

        // Act
        List<User> actual = SearchService.getByName(userService, "Kalle");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Kalle", actual.getFirst().getName());
    }

    @Test
    void getByNameShouldMatchPartOfNameAndIgnoreCase() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);

        UserService userService = new UserService(new InMemoryUserRepository(), equipmentService);
        
        userService.createUser("Kalle", "kalle@mail.com", UserRole.MEMBER);
        userService.createUser("Mr Admin", "admin@mail.com", UserRole.ADMIN);

        // Act
        List<User> actual = SearchService.getByName(userService, "KAL");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Kalle", actual.getFirst().getName());
    }

    @Test
    void getByNameShouldReturnEmptyListWhenNoMatch() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);

        UserService userService = new UserService(new InMemoryUserRepository(), equipmentService);
        
        userService.createUser("Kalle", "kalle@mail.com", UserRole.MEMBER);

        // Act
        List<User> actual = SearchService.getByName(userService, "xyz");

        // Assert
        assertTrue(actual.isEmpty());
    }

    @Test
    void getByNameShouldReturnEmptyListWhenNameIsNullOrBlank() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);

        UserService userService = new UserService(new InMemoryUserRepository(), equipmentService);
        
        userService.createUser("Mr Admin", "admin@mail.com", UserRole.ADMIN);

        // Act & Assert
        assertTrue(SearchService.getByName(userService, null).isEmpty());
        assertTrue(SearchService.getByName(userService, "").isEmpty());
        assertTrue(SearchService.getByName(userService, " ").isEmpty());
    }

    @Test
    void shouldGetUsersByRole() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);

        UserService userService = new UserService(new InMemoryUserRepository(), equipmentService);
        
        userService.createUser("Kalle", "kalle@mail.com", UserRole.MEMBER);
        userService.createUser("Mr Admin", "admin@mail.com", UserRole.ADMIN);
        userService.createUser("Mr Leader", "leader@mail.com", UserRole.LEADER);

        // Act
        List<User> actual = SearchService.getByRole(userService, "ADMIN");

        // Assert
        assertEquals(1, actual.size());
        assertEquals(UserRole.ADMIN, actual.getFirst().getRole());
    }

    @Test
    void getByCategoryShouldMatchPartOfRoleAndIgnoreCase() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);

        UserService userService = new UserService(new InMemoryUserRepository(), equipmentService);
        
        userService.createUser("Kalle", "kalle@mail.com", UserRole.MEMBER);
        userService.createUser("Mr Leader", "leader@mail.com", UserRole.LEADER);

        // Act
        List<User> actual = SearchService.getByRole(userService, "lead");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Mr Leader", actual.getFirst().getName());
    }

    @Test
    void getByCategoryShouldReturnEmptyListWhenRoleIsNullOrBlank() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);

        UserService userService = new UserService(new InMemoryUserRepository(), equipmentService);
        
        userService.createUser("Kalle", "kalle@mail.com", UserRole.MEMBER);

        // Act & Assert
        assertTrue(SearchService.getByRole(userService, null).isEmpty());
        assertTrue(SearchService.getByRole(userService, "").isEmpty());
        assertTrue(SearchService.getByRole(userService, " ").isEmpty());
    }
}
