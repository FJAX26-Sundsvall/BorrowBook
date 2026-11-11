package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryUserRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

public class UserServiceTest {

    @Test
    void shouldGetUsersByName() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository(), mock(EquipmentService.class));
        userService.createUser("Kalle", "kalle@mail.com", UserRole.MEMBER);
        userService.createUser("Mr Admin", "admin@mail.com", UserRole.ADMIN);

        // Act
        List<User> actual = userService.getUsersByName("Kalle");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Kalle", actual.getFirst().getName());
    }

    @Test
    void getUsersByNameShouldMatchPartOfNameIgnoringCase() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository(), mock(EquipmentService.class));
        userService.createUser("Kalle", "kalle@mail.com", UserRole.MEMBER);
        userService.createUser("Mr Admin", "admin@mail.com", UserRole.ADMIN);

        // Act
        List<User> actual = userService.getUsersByName("KAL");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Kalle", actual.getFirst().getName());
    }

    @Test
    void getUsersByNameShouldReturnEmptyListWhenNoMatch() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository(), mock(EquipmentService.class));
        userService.createUser("Kalle", "kalle@mail.com", UserRole.MEMBER);

        // Act
        List<User> actual = userService.getUsersByName("xyz");

        // Assert
        assertTrue(actual.isEmpty());
    }

    @Test
    void getUsersByNameShouldThrowWhenNameIsNullOrBlank() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository(), mock(EquipmentService.class));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.getUsersByName(null));
        assertThrows(IllegalArgumentException.class, () -> userService.getUsersByName(""));
        assertThrows(IllegalArgumentException.class, () -> userService.getUsersByName("   "));
    }

    @Test
    void shouldReturnUserWhenEmailExists() {
        // Arrange

        // Act

        // Assert
    }

    @Test
    void shouldReturnUserWhenContactInfoContainsEmailAndPhone() {
        // Arrange

        // Act

        // Assert
    }

    @Test
    void shouldReturnEmptyOptionalWhenEmailDoesNotExist() {
        // Arrange

        // Act

        // Assert
    }

    @Test
    void shouldFindEmailIgnoringCaseAndWhitespace() {
        // Arrange

        // Act

        // Assert
    }

    @Test
    void shouldThrowExceptionWhenEmailIsInvalid() {
        // Arrange

        // Act

        // Assert
    }
}
