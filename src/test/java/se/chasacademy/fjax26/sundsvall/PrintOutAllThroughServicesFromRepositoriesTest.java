package se.chasacademy.fjax26.sundsvall;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.EquipmentStatus;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryActivityRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryCategoryRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryEquipmentRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryUserRepository;
import se.chasacademy.fjax26.sundsvall.service.ActivityService;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class PrintOutAllThroughServicesFromRepositoriesTest {

    UUID defaultID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    User defaultUser = new User(defaultID, "DefaultUser", "DemoContact@demo.demo", UserRole.ADMIN);

    @Test
    void shouldDisplayExtendedEquipmentInformation() {
        // Arrange
        CategoryService categoryService = new CategoryService(
                new InMemoryCategoryRepository(),
                new ActivityService(new InMemoryActivityRepository())
        );

        EquipmentService equipmentService = new EquipmentService(
                new InMemoryEquipmentRepository(),
                categoryService,
                new ActivityService(new InMemoryActivityRepository())
        );

        Equipment equipment = equipmentService.createEquipment(
                defaultUser,
                "Football",
                "Round ball",
                "SPORT",
                "Adidas",
                "Unisport",
                Map.of("size", "M"),
                LocalDate.of(1970, 1, 1), 12);

        // Act
        String result =
                PrintOutAllThroughServicesFromRepositories.formatEquipment(
                        equipmentService
                );

        // Assert
        assertTrue(result.contains("Football"));
        assertTrue(result.contains("SPORT"));
        assertTrue(result.contains("Adidas"));
        assertTrue(result.contains("Unisport"));
        assertTrue(result.contains(equipment.getStatus().toString()));
        assertTrue(result.contains("size=M"));
        assertTrue(result.contains(equipment.getId().toString()));

    }

    @Test
    void shouldDisplayUpdatedEquipmentStatus() {
        // Arrange
        CategoryService categoryService = new CategoryService(
                new InMemoryCategoryRepository(),
                new ActivityService(new InMemoryActivityRepository())
        );

        EquipmentService equipmentService = new EquipmentService(
                new InMemoryEquipmentRepository(),
                categoryService,
                new ActivityService(new InMemoryActivityRepository())
        );

        equipmentService.createEquipment(
                defaultUser,
                "Mazda",
                "Reliable car",
                "VEHICLE_CAR",
                "Mazda",
                "Auto Center",
                Map.of("color", "Red"),
                LocalDate.of(1970, 1, 1), 12);

        Equipment equipment = equipmentService.getEquipmentByName("Mazda").getFirst();

        // Act
        equipmentService.markUnderMaintenance(defaultUser, equipment.getId());

        String result =
                PrintOutAllThroughServicesFromRepositories.formatEquipment(
                        equipmentService
                );

        // Assert
        assertTrue(result.contains("Mazda"));
        assertTrue(result.contains(EquipmentStatus.MAINTENANCE.toString()));
    }

    @Test
    void shouldDisplayFavoritesForEachUser() {
        // Arrange
        CategoryService categoryService = new CategoryService(
                new InMemoryCategoryRepository(),
                new ActivityService(new InMemoryActivityRepository())
        );

        EquipmentService equipmentService = new EquipmentService(
                new InMemoryEquipmentRepository(),
                categoryService,
                new ActivityService(new InMemoryActivityRepository())
        );

        UserService userService = new UserService(new InMemoryUserRepository(), equipmentService, mock(ActivityService.class));

        Equipment football = equipmentService.createEquipment(
                defaultUser, "Football", "Round ball", "SPORT", null, null, null, LocalDate.of(1970, 1, 1), 12);
        Equipment volvo = equipmentService.createEquipment(
                defaultUser, "Volvo", "Comfortable car", "VEHICLE_CAR", null, null, null, LocalDate.of(1970, 1, 1), 12);

        userService.createUser(defaultUser, "Kalle", "kalle@mail.com", UserRole.MEMBER);
        userService.createUser(defaultUser, "Karin", "karin@mail.com", UserRole.LEADER);

        User kalle = userService.getUsersByName("Kalle").getFirst();

        userService.addEquipmentUUIDToFavorite(football.getId(), kalle);
        userService.addEquipmentUUIDToFavorite(volvo.getId(), kalle);

        // Act
        String result =
                PrintOutAllThroughServicesFromRepositories.formatFavorites(
                        userService
                );

        // Assert
        assertTrue(result.contains("Kalle (2)"));
        assertTrue(result.contains("Football [SPORT]"));
        assertTrue(result.contains("Volvo [VEHICLE_CAR]"));
        assertTrue(result.contains("Karin (0)"));
        assertTrue(result.contains("No favorites"));
    }
}