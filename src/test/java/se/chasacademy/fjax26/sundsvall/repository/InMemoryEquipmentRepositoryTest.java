package se.chasacademy.fjax26.sundsvall.repository;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryEquipmentRepositoryTest {
    @Test
    void getAllShouldReturnAllSavedEquipment() {
        //Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        UUID footballId = repository.generateRandomId();
        UUID guitarId = repository.generateRandomId();

        Equipment football = new Equipment(footballId, "Fotboll", "En vanlig fotboll", "BALL", null, null, null);
        Equipment guitar = new Equipment(guitarId, "Gibson", "En sällsynt Gibson värd 1 miljon", "GUITAR", null, null, null);

        repository.saveEquipment(football);
        repository.saveEquipment(guitar);
        //Act
       List<Equipment> allEquipment = repository.getAll();
        //Assert
        assertEquals(2, allEquipment.size());
        assertTrue(allEquipment.contains(football));
        assertTrue(allEquipment.contains(guitar));
    }

    @Test
    void getAllShouldReturnEmptyListWhenNoEquipmentSaved() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        // Act
        List<Equipment> allEquipment = repository.getAll();
        // Assert
        assertTrue(allEquipment.isEmpty());
    }


    @Test
    void getAllShouldReturnEquipmentWithDifferentStatus() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository);
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);

        Equipment football = new Equipment(
                UUID.randomUUID(),
                "Football",
                "Just a regular football",
                "BALL",
                null,
                null,
                null
        );

        Equipment guitar = new Equipment(
                UUID.randomUUID(),
                "Gibson",
                "Rare Gibson guitar",
                "MUSIC_INSTRUMENTS",
                null,
                null,
                null
        );


        repository.saveEquipment(football);
        repository.saveEquipment(guitar);

        equipmentService.markAsBooked(guitar.getId());

        // Act
        List<Equipment> allEquipment = repository.getAll();

        // Assert
        assertEquals(2, allEquipment.size());
        assertTrue(allEquipment.contains(football));
        assertTrue(allEquipment.contains(guitar));

        assertTrue(football.toString().contains("Category: BALL"));
        assertTrue(guitar.toString().contains("Category: MUSIC_INSTRUMENTS"));

        assertTrue(football.toString().contains("Status: Available"));
        assertTrue(guitar.toString().contains("Status: Booked"));
    }

}
