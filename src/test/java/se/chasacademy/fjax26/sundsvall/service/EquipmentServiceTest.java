package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryCategoryRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryEquipmentRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EquipmentServiceTest {

    @Test
    void shouldCreateEquipment() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);

        // Act
        Equipment actual = equipmentService.createEquipment("Fotboll", "Round", "BALL");

        // Assert
        assertNotNull(actual.getId());
        assertEquals("Fotboll", actual.getName());
        assertEquals("BALL", actual.getCategoryId());
        assertEquals(actual, repository.getEquipmentById(actual.getId()));
    }

    @Test
    void createEquipmentShouldThrowExceptionWhenCategoryIsNull() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);

        // Act & Assert
        assertThrows(NullPointerException.class, () -> equipmentService.createEquipment("Fotboll", "Round", null));
    }

    @Test
    void createdEquipemntShouldHavediffrentIds() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);

        // Act
        Equipment equipment1 = equipmentService.createEquipment("Fotboll", "Round", "BALL");
        Equipment equipment2 = equipmentService.createEquipment("Basketball", "Round", "BALL");

        // Assert
        assertNotEquals(equipment1.getId(), equipment2.getId());
    }

    @Test
    void shouldGetEquipmentById() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        Equipment expected = equipmentService.createEquipment("Fotboll", "Round", "BALL");

        // Act
        Equipment actual = equipmentService.getEquipmentById(expected.getId());

        // Assert
        assertEquals(expected, actual);
    }

    @Test
    void shouldRemoveEquipment() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        Equipment expectedRemoved = equipmentService.createEquipment("Fotball", "Round", "BALL");
        Equipment expectedRemaining = equipmentService.createEquipment("Volvo", "Bil", "VEHICLE");

        // Act
        equipmentService.removeEquipment(expectedRemoved.getId());

        // Assert
        assertNull(equipmentService.getEquipmentById(expectedRemoved.getId()));
        assertNotNull(equipmentService.getEquipmentById(expectedRemaining.getId()));
    }

    @Test
    void shouldGetAllEquipment() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        equipmentService.createEquipment("Fotball", "Round", "BALL");
        equipmentService.createEquipment("Basketball", "Round", "BALL");

        // Act
        List<Equipment> actual = equipmentService.getAll();

        // Assert
        assertEquals(2, actual.size());
    }

    @Test
    void getAllShouldReturnEmptyListWhenNoEquipment() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);

        // Act
        List<Equipment> actual = equipmentService.getAll();

        // Assert
        assertTrue(actual.isEmpty());
    }
}
