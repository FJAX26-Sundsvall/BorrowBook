package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserFavoritesTest {

    LocalDate defaultDate = LocalDate.of(1970, 1, 1);

    @Test
    public void shouldAddEquipmentToUserFavorites() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        UserService userService = new UserService(mock(UserRepository.class), equipmentService, mock(ActivityService.class));

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null, defaultDate, 12);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);
        when(equipmentService.getAll()).thenReturn(List.of(football));

        // Act
        userService.addEquipmentUUIDToFavorite(football.getId(), user);

        // Assert
        assertEquals(List.of(football), userService.getUserFavorites(user));
    }

    @Test
    public void shouldNotRegisterSameFavoriteMoreThanOnce() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        UserService userService = new UserService(mock(UserRepository.class), equipmentService, mock(ActivityService.class));

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null, defaultDate, 12);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);
        when(equipmentService.getAll()).thenReturn(List.of(football));

        // Act
        userService.addEquipmentUUIDToFavorite(football.getId(), user);
        userService.addEquipmentUUIDToFavorite(football.getId(), user);

        // Assert
        assertEquals(1, user.getEquipmentFavorites().size());
        assertEquals(List.of(football), userService.getUserFavorites(user));
    }

    @Test
    public void shouldReturnCorrectFavoriteListForEachUser() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        UserService userService = new UserService(mock(UserRepository.class), equipmentService, mock(ActivityService.class));

        User kalle = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        User karin = new User(UUID.randomUUID(), "fakeKarin", "karin@mail.com", UserRole.LEADER);
        User admin = new User(UUID.randomUUID(), "fakeAdmin", "admin@mail.com", UserRole.ADMIN);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null, defaultDate, 12);
        Equipment guitar = new Equipment(UUID.randomUUID(), "fakeGuitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null, defaultDate, 12);
        Equipment volvo = new Equipment(UUID.randomUUID(), "fakeVolvo", "Car", "VEHICLE_CAR", null, null, null, defaultDate, 12);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);
        when(equipmentService.getEquipmentById(guitar.getId())).thenReturn(guitar);
        when(equipmentService.getEquipmentById(volvo.getId())).thenReturn(volvo);
        when(equipmentService.getAll()).thenReturn(List.of(football, guitar, volvo));

        // Act
        userService.addEquipmentUUIDToFavorite(football.getId(), kalle);
        userService.addEquipmentUUIDToFavorite(guitar.getId(), kalle);
        userService.addEquipmentUUIDToFavorite(guitar.getId(), karin);
        userService.addEquipmentUUIDToFavorite(volvo.getId(), karin);

        // Assert
        assertEquals(List.of(football, guitar), userService.getUserFavorites(kalle));
        assertEquals(List.of(guitar, volvo), userService.getUserFavorites(karin));
        assertTrue(userService.getUserFavorites(admin).isEmpty());
    }

    @Test
    public void shouldRemoveEquipmentFromUserFavorites() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        UserService userService = new UserService(mock(UserRepository.class), equipmentService, mock(ActivityService.class));

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null, defaultDate, 12);
        Equipment guitar = new Equipment(UUID.randomUUID(), "fakeGuitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null, defaultDate, 12);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);
        when(equipmentService.getEquipmentById(guitar.getId())).thenReturn(guitar);
        when(equipmentService.getAll()).thenReturn(List.of(football, guitar));

        userService.addEquipmentUUIDToFavorite(football.getId(), user);
        userService.addEquipmentUUIDToFavorite(guitar.getId(), user);

        // Act
        userService.removeEquipmentFavorite(football.getId(), user);

        // Assert
        assertEquals(List.of(guitar), userService.getUserFavorites(user));
    }

    @Test
    public void shouldReturnEmptyListWhenUserHasNoFavorites() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        UserService userService = new UserService(mock(UserRepository.class), equipmentService, mock(ActivityService.class));

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null, defaultDate, 12);

        when(equipmentService.getAll()).thenReturn(List.of(football));

        // Act
        List<Equipment> favorites = userService.getUserFavorites(user);

        // Assert
        assertTrue(favorites.isEmpty());
    }

    @Test
    public void shouldReturnEmptyListWhenLastFavoriteIsRemoved() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        UserService userService = new UserService(mock(UserRepository.class), equipmentService, mock(ActivityService.class));

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null, defaultDate, 12);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);
        when(equipmentService.getAll()).thenReturn(List.of(football));

        userService.addEquipmentUUIDToFavorite(football.getId(), user);

        // Act
        userService.removeEquipmentFavorite(football.getId(), user);

        // Assert
        assertTrue(userService.getUserFavorites(user).isEmpty());
    }

    @Test
    public void shouldNotReturnFavoriteThatNoLongerExistsInEquipmentService() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        UserService userService = new UserService(mock(UserRepository.class), equipmentService, mock(ActivityService.class));

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null, defaultDate, 12);
        Equipment guitar = new Equipment(UUID.randomUUID(), "fakeGuitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null, defaultDate, 12);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);
        when(equipmentService.getEquipmentById(guitar.getId())).thenReturn(guitar);

        userService.addEquipmentUUIDToFavorite(football.getId(), user);
        userService.addEquipmentUUIDToFavorite(guitar.getId(), user);

        when(equipmentService.getAll()).thenReturn(List.of(guitar));

        // Act
        List<Equipment> favorites = userService.getUserFavorites(user);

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
        EquipmentService equipmentService = mock(EquipmentService.class);
        UserService userService = new UserService(mock(UserRepository.class), equipmentService, mock(ActivityService.class));

        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null, defaultDate, 12);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);

        // Act
        Executable throwAct = () -> userService.addEquipmentUUIDToFavorite(football.getId(), null);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenAddingFavoriteWithNullEquipmentService() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);

        UserService userService = new UserService(mock(UserRepository.class), equipmentService, mock(ActivityService.class));

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        UUID fakeEquipmentId = UUID.randomUUID();

        // Act
        Executable throwAct = () -> userService.addEquipmentUUIDToFavorite(fakeEquipmentId, user);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
        assertTrue(user.getEquipmentFavorites().isEmpty());
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenAddingFavoriteThatDoesNotExist() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        UserService userService = new UserService(mock(UserRepository.class), equipmentService, mock(ActivityService.class));

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        UUID fakeEquipmentId = UUID.randomUUID();

        when(equipmentService.getEquipmentById(fakeEquipmentId)).thenReturn(null);

        // Act
        Executable throwAct = () -> userService.addEquipmentUUIDToFavorite(fakeEquipmentId, user);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
        assertTrue(user.getEquipmentFavorites().isEmpty());
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenAddingFavoriteWithNullId() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        UserService userService = new UserService(mock(UserRepository.class), equipmentService, mock(ActivityService.class));

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);

        when(equipmentService.getEquipmentById(null)).thenReturn(null);

        // Act
        Executable throwAct = () -> userService.addEquipmentUUIDToFavorite(null, user);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
        assertTrue(user.getEquipmentFavorites().isEmpty());
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenRemovingFavoriteNotInList() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        UserService userService = new UserService(mock(UserRepository.class), equipmentService, mock(ActivityService.class));

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null, defaultDate, 12);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);

        // Act
        Executable throwAct = () -> userService.removeEquipmentFavorite(football.getId(), user);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenRemovingFavoriteWithNullUser() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        UserService userService = new UserService(mock(UserRepository.class), equipmentService, mock(ActivityService.class));

        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null, defaultDate, 12);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);

        // Act
        Executable throwAct = () -> userService.removeEquipmentFavorite(football.getId(), null);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
    }

    @Test
    public void shouldRemoveFavoriteOfEquipmentThatNoLongerExists() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        UserService userService = new UserService(mock(UserRepository.class), equipmentService, mock(ActivityService.class));

        User user = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null, defaultDate, 12);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(football);

        userService.addEquipmentUUIDToFavorite(football.getId(), user);

        when(equipmentService.getEquipmentById(football.getId())).thenReturn(null);

        // Act
        userService.removeEquipmentFavorite(football.getId(), user);

        // Assert
        assertTrue(user.getEquipmentFavorites().isEmpty());
    }

    @Test
    public void shouldThrowIllegalArgumentExceptionWhenGettingFavoritesWithNullUser() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        UserService userService = new UserService(mock(UserRepository.class), equipmentService, mock(ActivityService.class));

        // Act
        Executable throwAct = () -> userService.getUserFavorites(null);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
    }

    @Test
    public void shouldRemoveFavoriteFromAllUsersWhenAdmin() {
        // Arrange
        UserRepository userRepository = mock(UserRepository.class);
        EquipmentService equipmentService = mock(EquipmentService.class);

        UserService userService = new UserService(userRepository, equipmentService, mock(ActivityService.class));

        User admin = new User(UUID.randomUUID(), "fakeAdmin", "admin@mail.com", UserRole.ADMIN);
        User kalle = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        User karin = new User(UUID.randomUUID(), "fakeKarin", "karin@mail.com", UserRole.LEADER);
        UUID footballId = UUID.randomUUID();

        kalle.addEquipmentFavorite(footballId);
        karin.addEquipmentFavorite(footballId);

        when(userRepository.findAll()).thenReturn(List.of(admin, kalle, karin));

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
        EquipmentService equipmentService = mock(EquipmentService.class);
        UserService userService = new UserService(userRepository, equipmentService, mock(ActivityService.class));

        User admin = new User(UUID.randomUUID(), "fakeAdmin", "admin@mail.com", UserRole.ADMIN);
        User kalle = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        User karin = new User(UUID.randomUUID(), "fakeKarin", "karin@mail.com", UserRole.LEADER);
        UUID footballId = UUID.randomUUID();
        UUID guitarId = UUID.randomUUID();

        kalle.addEquipmentFavorite(footballId);
        kalle.addEquipmentFavorite(guitarId);
        karin.addEquipmentFavorite(guitarId);

        when(userRepository.findAll()).thenReturn(List.of(admin, kalle, karin));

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
        EquipmentService equipmentService = mock(EquipmentService.class);
        UserService userService = new UserService(userRepository, equipmentService, mock(ActivityService.class));

        User admin = new User(UUID.randomUUID(), "fakeAdmin", "admin@mail.com", UserRole.ADMIN);
        User kalle = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        UUID footballId = UUID.randomUUID();

        when(userRepository.findAll()).thenReturn(List.of(admin, kalle));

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
        EquipmentService equipmentService = mock(EquipmentService.class);
        UserService userService = new UserService(userRepository, equipmentService, mock(ActivityService.class));

        User leader = new User(UUID.randomUUID(), "fakeKarin", "karin@mail.com", UserRole.LEADER);
        User kalle = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        UUID footballId = UUID.randomUUID();

        kalle.addEquipmentFavorite(footballId);

        when(userRepository.findAll()).thenReturn(List.of(leader, kalle));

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
        EquipmentService equipmentService = mock(EquipmentService.class);
        ActivityService activityService = mock(ActivityService.class);
        UserService userService = new UserService(userRepository, equipmentService, activityService);

        User kalle = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        UUID footballId = UUID.randomUUID();

        kalle.addEquipmentFavorite(footballId);

        when(userRepository.findAll()).thenReturn(List.of(kalle));

        // Act
        Executable throwAct = () -> userService.removeFavoriteFromAllUsers(footballId, null);

        // Assert
        assertThrows(IllegalArgumentException.class, throwAct);
        assertEquals(Set.of(footballId), kalle.getEquipmentFavorites());
    }
}
