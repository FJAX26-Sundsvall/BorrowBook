package se.chasacademy.fjax26.sundsvall.repository;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.service.ActivityService;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryEquipmentRepositoryTest {

    UUID defaultID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    User defaultUser = new User(defaultID, "DefaultUser", "DemoContact@demo.demo", UserRole.ADMIN);
    LocalDate defaultDate = LocalDate.of(1970, 1, 1);
    
    @Test
    void getAllShouldReturnAllSavedEquipment() {
        //Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        UUID footballId = repository.generateRandomId();
        UUID guitarId = repository.generateRandomId();

        Equipment football = new Equipment(footballId, "Fotboll", "En vanlig fotboll", "BALL", null, null, null, defaultDate, 12);
        Equipment guitar = new Equipment(guitarId, "Gibson", "En sällsynt Gibson värd 1 miljon", "GUITAR", null, null, null, defaultDate, 12);

        repository.save(football);
        repository.save(guitar);
        //Act
       List<Equipment> allEquipment = repository.findAll();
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
        List<Equipment> allEquipment = repository.findAll();
        // Assert
        assertTrue(allEquipment.isEmpty());
    }


    @Test
    void getAllShouldReturnEquipmentWithDifferentStatus() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository, new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(repository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        Equipment football = new Equipment(
                UUID.randomUUID(),
                "Football",
                "Just a regular football",
                "BALL",
                null,
                null,
                null,
                defaultDate,
                12
        );

        Equipment guitar = new Equipment(
                UUID.randomUUID(),
                "Gibson",
                "Rare Gibson guitar",
                "MUSIC_INSTRUMENTS",
                null,
                null,
                null,
                defaultDate,
                12
        );


        repository.save(football);
        repository.save(guitar);

        guitar = equipmentService.markUnderMaintenance(defaultUser, guitar.getId());

        // Act
        List<Equipment> allEquipment = repository.findAll();

        // Assert
        assertEquals(2, allEquipment.size());
        assertTrue(allEquipment.contains(football));
        assertTrue(allEquipment.contains(guitar));

        assertTrue(football.toString().contains("Category: BALL"));
        assertTrue(guitar.toString().contains("Category: MUSIC_INSTRUMENTS"));

        assertTrue(football.toString().contains("Status: Available"));
        assertTrue(guitar.toString().contains("Status: Maintenance"));
    }

}
