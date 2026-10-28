package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserFavoritesTest {

    @Test
    public void shouldAddEquipmentToUserFavorites() {
        // Arrange
        UserService userService = new UserService(mock(UserRepository.class));
        EquipmentService equipmentService = mock(EquipmentService.class);

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);
        when(equipmentService.getAll()).thenReturn(List.of(football));

        // Act
        userService.addEquipmentUUIDToFavorite(equipmentService, football.getId(), user);

        // Assert
        assertEquals(List.of(football), userService.getUserFavorites(equipmentService, user));
    }

    @Test
    public void shouldNotRegisterSameFavoriteMoreThanOnce() {
        // Arrange
        UserService userService = new UserService(mock(UserRepository.class));
        EquipmentService equipmentService = mock(EquipmentService.class);

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);
        when(equipmentService.getAll()).thenReturn(List.of(football));

        // Act
        userService.addEquipmentUUIDToFavorite(equipmentService, football.getId(), user);
        userService.addEquipmentUUIDToFavorite(equipmentService, football.getId(), user);

        // Assert
        assertEquals(1, user.getEquipmentFavorites().size());
        assertEquals(List.of(football), userService.getUserFavorites(equipmentService, user));
    }

    @Test
    public void shouldReturnCorrectFavoriteListForEachUser() {
        // Arrange
        UserService userService = new UserService(mock(UserRepository.class));
        EquipmentService equipmentService = mock(EquipmentService.class);

        User kalle = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        User karin = new User(UUID.randomUUID(), "fakeKarin", "karin@mail.com", UserRole.LEADER);
        User admin = new User(UUID.randomUUID(), "fakeAdmin", "admin@mail.com", UserRole.ADMIN);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "fakeGuitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);
        Equipment volvo = new Equipment(UUID.randomUUID(), "fakeVolvo", "Car", "VEHICLE_CAR", null, null, null);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);
        when(equipmentService.getEquipmentById(guitar.getId())).thenReturn(guitar);
        when(equipmentService.getEquipmentById(volvo.getId())).thenReturn(volvo);
        when(equipmentService.getAll()).thenReturn(List.of(football, guitar, volvo));

        // Act
        userService.addEquipmentUUIDToFavorite(equipmentService, football.getId(), kalle);
        userService.addEquipmentUUIDToFavorite(equipmentService, guitar.getId(), kalle);
        userService.addEquipmentUUIDToFavorite(equipmentService, guitar.getId(), karin);
        userService.addEquipmentUUIDToFavorite(equipmentService, volvo.getId(), karin);

        // Assert
        assertEquals(List.of(football, guitar), userService.getUserFavorites(equipmentService, kalle));
        assertEquals(List.of(guitar, volvo), userService.getUserFavorites(equipmentService, karin));
        assertTrue(userService.getUserFavorites(equipmentService, admin).isEmpty());
    }

    @Test
    public void shouldRemoveEquipmentFromUserFavorites() {
        // Arrange
        UserService userService = new UserService(mock(UserRepository.class));
        EquipmentService equipmentService = mock(EquipmentService.class);

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "fakeGuitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);
        when(equipmentService.getEquipmentById(guitar.getId())).thenReturn(guitar);
        when(equipmentService.getAll()).thenReturn(List.of(football, guitar));

        userService.addEquipmentUUIDToFavorite(equipmentService, football.getId(), user);
        userService.addEquipmentUUIDToFavorite(equipmentService, guitar.getId(), user);

        // Act
        userService.removeEquipmentFavorite(football.getId(), user);

        // Assert
        assertEquals(List.of(guitar), userService.getUserFavorites(equipmentService, user));
    }

    @Test
    public void shouldReturnEmptyListWhenUserHasNoFavorites() {
        // Arrange
        UserService userService = new UserService(mock(UserRepository.class));
        EquipmentService equipmentService = mock(EquipmentService.class);

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);

        when(equipmentService.getAll()).thenReturn(List.of(football));

        // Act
        List<Equipment> favorites = userService.getUserFavorites(equipmentService, user);

        // Assert
        assertTrue(favorites.isEmpty());
    }

    @Test
    public void shouldReturnEmptyListWhenLastFavoriteIsRemoved() {
        // Arrange
        UserService userService = new UserService(mock(UserRepository.class));
        EquipmentService equipmentService = mock(EquipmentService.class);

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);
        when(equipmentService.getAll()).thenReturn(List.of(football));

        userService.addEquipmentUUIDToFavorite(equipmentService, football.getId(), user);

        // Act
        userService.removeEquipmentFavorite(football.getId(), user);

        // Assert
        assertTrue(userService.getUserFavorites(equipmentService, user).isEmpty());
    }

    @Test
    public void shouldNotReturnFavoriteThatNoLongerExistsInEquipmentService() {
        // Arrange
        UserService userService = new UserService(mock(UserRepository.class));
        EquipmentService equipmentService = mock(EquipmentService.class);

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "fakeGuitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);
        when(equipmentService.getEquipmentById(guitar.getId())).thenReturn(guitar);

        userService.addEquipmentUUIDToFavorite(equipmentService, football.getId(), user);
        userService.addEquipmentUUIDToFavorite(equipmentService, guitar.getId(), user);

        when(equipmentService.getAll()).thenReturn(List.of(guitar));

        // Act
        List<Equipment> favorites = userService.getUserFavorites(equipmentService, user);

        // Assert
        assertEquals(List.of(guitar), favorites);
    }

    @Test
    public void shouldNotAllowFavoritesToBeChangedFromOutsideUser() {
        // Arrange
        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        UUID fakeEquipmentId = UUID.randomUUID();

        // Act
        Executable throwAct = () -> user.getEquipmentFavorites().add(fakeEquipmentId);

        // Assert
        assertThrows(UnsupportedOperationException.class, throwAct);
        assertTrue(user.getEquipmentFavorites().isEmpty());
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenAddingFavoriteWithNullUser() {
        // Arrange
        UserService userService = new UserService(mock(UserRepository.class));
        EquipmentService equipmentService = mock(EquipmentService.class);

        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);

        // Act
        Executable throwAct = () -> userService.addEquipmentUUIDToFavorite(equipmentService, football.getId(), null);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenAddingFavoriteWithNullEquipmentService() {
        // Arrange
        UserService userService = new UserService(mock(UserRepository.class));

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        UUID fakeEquipmentId = UUID.randomUUID();

        // Act
        Executable throwAct = () -> userService.addEquipmentUUIDToFavorite(null, fakeEquipmentId, user);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
        assertTrue(user.getEquipmentFavorites().isEmpty());
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenAddingFavoriteThatDoesNotExist() {
        // Arrange
        UserService userService = new UserService(mock(UserRepository.class));
        EquipmentService equipmentService = mock(EquipmentService.class);

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        UUID fakeEquipmentId = UUID.randomUUID();

        when(equipmentService.getEquipmentById(fakeEquipmentId)).thenReturn(null);

        // Act
        Executable throwAct = () -> userService.addEquipmentUUIDToFavorite(equipmentService, fakeEquipmentId, user);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
        assertTrue(user.getEquipmentFavorites().isEmpty());
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenAddingFavoriteWithNullId() {
        // Arrange
        UserService userService = new UserService(mock(UserRepository.class));
        EquipmentService equipmentService = mock(EquipmentService.class);

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);

        when(equipmentService.getEquipmentById(null)).thenReturn(null);

        // Act
        Executable throwAct = () -> userService.addEquipmentUUIDToFavorite(equipmentService, null, user);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
        assertTrue(user.getEquipmentFavorites().isEmpty());
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenRemovingFavoriteNotInList() {
        // Arrange
        UserService userService = new UserService(mock(UserRepository.class));
        EquipmentService equipmentService = mock(EquipmentService.class);

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);

        // Act
        Executable throwAct = () -> userService.removeEquipmentFavorite(football.getId(), user);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenRemovingFavoriteWithNullUser() {
        // Arrange
        UserService userService = new UserService(mock(UserRepository.class));
        EquipmentService equipmentService = mock(EquipmentService.class);

        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);

        // Act
        Executable throwAct = () -> userService.removeEquipmentFavorite(football.getId(), null);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
    }

    @Test
    public void shouldRemoveFavoriteOfEquipmentThatNoLongerExists() {
        // Arrange
        UserService userService = new UserService(mock(UserRepository.class));
        EquipmentService equipmentService = mock(EquipmentService.class);

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);

        userService.addEquipmentUUIDToFavorite(equipmentService, football.getId(), user);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(null);

        // Act
        userService.removeEquipmentFavorite(football.getId(), user);

        // Assert
        assertTrue(user.getEquipmentFavorites().isEmpty());
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenGettingFavoritesWithNullUser() {
        // Arrange
        UserService userService = new UserService(mock(UserRepository.class));
        EquipmentService equipmentService = mock(EquipmentService.class);

        // Act
        Executable throwAct = () -> userService.getUserFavorites(equipmentService, null);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenGettingFavoritesWithNullEquipmentService() {
        // Arrange
        UserService userService = new UserService(mock(UserRepository.class));

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);

        // Act
        Executable throwAct = () -> userService.getUserFavorites(null, user);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
    }

    @Test
    public void shouldRemoveFavoriteFromAllUsersWhenAdmin() {
        // Arrange
        UserRepository userRepository = mock(UserRepository.class);
        UserService userService = new UserService(userRepository);

        User admin = new User(UUID.randomUUID(), "fakeAdmin", "admin@mail.com", UserRole.ADMIN);
        User kalle = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        User karin = new User(UUID.randomUUID(), "fakeKarin", "karin@mail.com", UserRole.LEADER);
        UUID footballId = UUID.randomUUID();

        kalle.addEquipmentFavorite(footballId);
        karin.addEquipmentFavorite(footballId);

        when(userRepository.getAll()).thenReturn(List.of(admin, kalle, karin));

        // Act
        userService.removeFavoriteFromAllUsers(footballId, admin);

        // Assert
        assertTrue(kalle.getEquipmentFavorites().isEmpty());
        assertTrue(karin.getEquipmentFavorites().isEmpty());
    }

    @Test
    public void shouldKeepOtherFavoritesWhenRemovingFavoriteFromAllUsers() {
        // Arrange
        UserRepository userRepository = mock(UserRepository.class);
        UserService userService = new UserService(userRepository);

        User admin = new User(UUID.randomUUID(), "fakeAdmin", "admin@mail.com", UserRole.ADMIN);
        User kalle = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        User karin = new User(UUID.randomUUID(), "fakeKarin", "karin@mail.com", UserRole.LEADER);
        UUID footballId = UUID.randomUUID();
        UUID guitarId = UUID.randomUUID();

        kalle.addEquipmentFavorite(footballId);
        kalle.addEquipmentFavorite(guitarId);
        karin.addEquipmentFavorite(guitarId);

        when(userRepository.getAll()).thenReturn(List.of(admin, kalle, karin));

        // Act
        userService.removeFavoriteFromAllUsers(footballId, admin);

        // Assert
        assertEquals(Set.of(guitarId), kalle.getEquipmentFavorites());
        assertEquals(Set.of(guitarId), karin.getEquipmentFavorites());
    }

    @Test
    public void shouldNotThrowWhenNoUserHasFavoriteThatIsRemovedFromAllUsers() {
        // Arrange
        UserRepository userRepository = mock(UserRepository.class);
        UserService userService = new UserService(userRepository);

        User admin = new User(UUID.randomUUID(), "fakeAdmin", "admin@mail.com", UserRole.ADMIN);
        User kalle = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        UUID footballId = UUID.randomUUID();

        when(userRepository.getAll()).thenReturn(List.of(admin, kalle));

        // Act
        Executable act = () -> userService.removeFavoriteFromAllUsers(footballId, admin);

        // Assert
        assertDoesNotThrow(act);
        assertTrue(kalle.getEquipmentFavorites().isEmpty());
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenNonAdminRemovesFavoriteFromAllUsers() {
        // Arrange
        UserRepository userRepository = mock(UserRepository.class);
        UserService userService = new UserService(userRepository);

        User leader = new User(UUID.randomUUID(), "fakeKarin", "karin@mail.com", UserRole.LEADER);
        User kalle = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        UUID footballId = UUID.randomUUID();

        kalle.addEquipmentFavorite(footballId);

        when(userRepository.getAll()).thenReturn(List.of(leader, kalle));

        // Act
        Executable throwAct = () -> userService.removeFavoriteFromAllUsers(footballId, leader);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
        assertEquals(Set.of(footballId), kalle.getEquipmentFavorites());
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenRemovingFavoriteFromAllUsersWithNullUser() {
        // Arrange
        UserRepository userRepository = mock(UserRepository.class);
        UserService userService = new UserService(userRepository);

        User kalle = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        UUID footballId = UUID.randomUUID();

        kalle.addEquipmentFavorite(footballId);

        when(userRepository.getAll()).thenReturn(List.of(kalle));

        // Act
        Executable throwAct = () -> userService.removeFavoriteFromAllUsers(footballId, null);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
        assertEquals(Set.of(footballId), kalle.getEquipmentFavorites());
    }
}
