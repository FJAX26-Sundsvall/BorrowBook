package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryUserRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

public class UserServiceTest {

    UUID defaultID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    User defaultUser = new User(defaultID, "DefaultUser", "DemoContact@demo.demo", UserRole.ADMIN);

    @Test
    void shouldGetUsersByName() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository(), mock(EquipmentService.class), mock(ActivityService.class));
        userService.createUser(defaultUser, "Kalle", "kalle@mail.com", UserRole.MEMBER);
        userService.createUser(defaultUser, "Mr Admin", "admin@mail.com", UserRole.ADMIN);

        // Act
        List<User> actual = userService.getUsersByName("Kalle");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Kalle", actual.getFirst().getName());
    }

    @Test
    void getUsersByNameShouldMatchPartOfNameIgnoringCase() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository(), mock(EquipmentService.class), mock(ActivityService.class));
        userService.createUser(defaultUser, "Kalle", "kalle@mail.com", UserRole.MEMBER);
        userService.createUser(defaultUser, "Mr Admin", "admin@mail.com", UserRole.ADMIN);

        // Act
        List<User> actual = userService.getUsersByName("KAL");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Kalle", actual.getFirst().getName());
    }

    @Test
    void getUsersByNameShouldReturnEmptyListWhenNoMatch() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository(), mock(EquipmentService.class), mock(ActivityService.class));
        userService.createUser(defaultUser, "Kalle", "kalle@mail.com", UserRole.MEMBER);

        // Act
        List<User> actual = userService.getUsersByName("xyz");

        // Assert
        assertTrue(actual.isEmpty());
    }

    @Test
    void getUsersByNameShouldThrowWhenNameIsNullOrBlank() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository(), mock(EquipmentService.class), mock(ActivityService.class));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.getUsersByName(null));
        assertThrows(IllegalArgumentException.class, () -> userService.getUsersByName(""));
        assertThrows(IllegalArgumentException.class, () -> userService.getUsersByName("   "));
    }

    @Test
    void shouldReturnUserWhenEmailExists() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository(), mock(EquipmentService.class), mock(ActivityService.class));
        userService.createUser(defaultUser, "Kalle", "kalle@mail.com", UserRole.MEMBER);
        // Act
        Optional<User> result = userService.findUserByEmail("kalle@mail.com");
        // Assert
        assertTrue(result.isPresent());
        assertEquals("kalle@mail.com", result.get().getContactInfo());
    }

    @Test
    void shouldReturnUserWhenContactInfoContainsEmailAndPhone() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository(), mock(EquipmentService.class), mock(ActivityService.class));
        userService.createUser(defaultUser, "Kalle", "kalle@mail.com, 0701234567", UserRole.MEMBER);
        // Act
        Optional<User> result = userService.findUserByEmail("kalle@mail.com");
        // Assert
        assertTrue(result.isPresent());
        assertEquals("kalle@mail.com, 0701234567", result.get().getContactInfo());
    }

    @Test
    void shouldReturnEmptyOptionalWhenEmailDoesNotExist() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository(), mock(EquipmentService.class), mock(ActivityService.class));
        userService.createUser(defaultUser, "Kalle", "kalle@mail.com, 0701234567", UserRole.MEMBER);
        // Act
        Optional<User> result = userService.findUserByEmail("anna@mail.com");
        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindEmailIgnoringCaseAndWhitespace() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository(), mock(EquipmentService.class), mock(ActivityService.class));
        userService.createUser(defaultUser, "Kalle", "Kalle@Mail.com, 0701234567", UserRole.MEMBER);
        // Act
        Optional<User> result = userService.findUserByEmail("   kalle@mail.com   ");
        // Assert
        assertTrue(result.isPresent());
        assertEquals("Kalle@Mail.com, 0701234567", result.get().getContactInfo());
    }

    @Test
    void shouldThrowExceptionWhenEmailIsInvalid() {
        // Arrange
        UserService userService = new UserService(new InMemoryUserRepository(), mock(EquipmentService.class), mock(ActivityService.class));
        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> userService.findUserByEmail(null));

        assertThrows(IllegalArgumentException.class,
                () -> userService.findUserByEmail(""));

        assertThrows(IllegalArgumentException.class,
                () -> userService.findUserByEmail("   "));

        assertThrows(IllegalArgumentException.class,
                () -> userService.findUserByEmail("0701234567"));
    }
}
