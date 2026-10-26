package se.chasacademy.fjax26.sundsvall;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.EquipmentStatus;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryCategoryRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryEquipmentRepository;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.SearchService;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PrintOutAllThroughServicesFromRepositoriesTest {

    @Test
    void shouldDisplayExtendedEquipmentInformation() {
        // Arrange
        CategoryService categoryService = new CategoryService(
                new InMemoryCategoryRepository()
        );

        EquipmentService equipmentService = new EquipmentService(
                new InMemoryEquipmentRepository(),
                categoryService
        );

        Equipment equipment = equipmentService.createEquipment(
                "Football",
                "Round ball",
                "SPORT",
                "Adidas",
                "Unisport",
                Map.of("size", "M")
        );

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
                new InMemoryCategoryRepository()
        );

        EquipmentService equipmentService = new EquipmentService(
                new InMemoryEquipmentRepository(),
                categoryService
        );

        equipmentService.createEquipment(
                "Mazda",
                "Reliable car",
                "VEHICLE_CAR",
                "Mazda",
                "Auto Center",
                Map.of("color", "Red")
        );

        Equipment equipment = SearchService.getByName(
                equipmentService
                , "Mazda")
                .getFirst();

        // Act
        equipmentService.markUnderMaintenance(equipment.getId());

        String result =
                PrintOutAllThroughServicesFromRepositories.formatEquipment(
                        equipmentService
                );

        // Assert
        assertTrue(result.contains("Mazda"));
        assertTrue(result.contains(EquipmentStatus.MAINTENANCE.toString()));
    }
}