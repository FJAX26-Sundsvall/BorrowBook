package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * UserService.getUserById: the way from the customerId of a booking event
 * back to the user. The repository answers null for an id it does not know;
 * the service turns that into an exception that says which id it was, so the
 * caller never gets a null to trip on.
 */
class UserLookupTest {

    @Test
    void aKnownIdGivesTheUser() {
        // Arrange
        UUID id = UUID.randomUUID();
        User kalle = new User(id, "Kalle", "kalle@mail.com", UserRole.MEMBER);
        UserRepository repository = mock(UserRepository.class);
        when(repository.findById(id)).thenReturn(Optional.of(kalle));
        UserService userService = new UserService(repository, mock(EquipmentService.class), mock(ActivityService.class));

        // Act
        User found = userService.getUserById(id);

        // Assert
        assertSame(kalle, found);
    }

    @Test
    void theRepositoryIsAskedForExactlyThatId() {
        // Arrange
        UUID id = UUID.randomUUID();
        UUID otherId = UUID.randomUUID();
        UserRepository repository = mock(UserRepository.class);
        when(repository.findById(id)).thenReturn(Optional.of(new User(id, "Kalle", "kalle@mail.com", UserRole.MEMBER)));
        when(repository.findById(otherId)).thenReturn(Optional.of(new User(otherId, "Lisa", "lisa@mail.com", UserRole.LEADER)));
        UserService userService = new UserService(repository, mock(EquipmentService.class), mock(ActivityService.class));

        // Act
        User found = userService.getUserById(otherId);

        // Assert
        assertEquals("Lisa", found.getName());
        verify(repository).findById(otherId);
    }

    @Test
    void anUnknownIdIsRefused() {
        // Arrange
        UUID unknown = UUID.randomUUID();
        UserRepository repository = mock(UserRepository.class);
        when(repository.findById(unknown)).thenReturn(Optional.empty());
        UserService userService = new UserService(repository, mock(EquipmentService.class), mock(ActivityService.class));

        // Act
        Executable act = () -> userService.getUserById(unknown);

        // Assert
        assertThrows(IllegalArgumentException.class, act);
    }

    @Test
    void theRefusalNamesTheId() {
        // Arrange
        UUID unknown = UUID.fromString("00000000-0000-0000-0000-000000000042");
        UserRepository repository = mock(UserRepository.class);
        when(repository.findById(unknown)).thenReturn(Optional.empty());
        UserService userService = new UserService(repository, mock(EquipmentService.class), mock(ActivityService.class));
        Executable act = () -> userService.getUserById(unknown);

        // Act
        IllegalArgumentException refusal = assertThrows(IllegalArgumentException.class, act);

        // Assert
        assertEquals(
                "Could not find user with ID: 00000000-0000-0000-0000-000000000042",
                refusal.getMessage());
    }

    @Test
    void aNullIdIsRefusedTheSameWay() {
        // Arrange
        UserRepository repository = mock(UserRepository.class);
        when(repository.findById(null)).thenReturn(Optional.empty());
        UserService userService = new UserService(repository, mock(EquipmentService.class), mock(ActivityService.class));
        Executable act = () -> userService.getUserById(null);

        // Act
        IllegalArgumentException refusal = assertThrows(IllegalArgumentException.class, act);

        // Assert
        assertEquals("Could not find user with ID: null", refusal.getMessage());
    }
}
