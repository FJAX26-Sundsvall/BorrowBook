package se.chasacademy.fjax26.sundsvall.repository.json;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.EquipmentStatus;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JsonEquipmentRepositoryTest {

    LocalDate defaultDate = LocalDate.of(1970, 1, 1);

    @TempDir
    Path tempDir;

    @Test
    void savedEquipmentShouldReloadUnchangedInNewRepositoryInstance() {
        // Arrange
        Path jsonFile = tempDir.resolve("equipment-test.json");
        JsonEquipmentRepository repository = new JsonEquipmentRepository(jsonFile);
        Equipment equipment = new Equipment(
                UUID.randomUUID(),
                "Yamaha Pacifica",
                "Electric guitar",
                "MUSIC_INSTRUMENTS",
                "Yamaha",
                "Music Store",
                Map.of("strings", 6, "color", "black"),
                EquipmentStatus.MAINTENANCE,
                defaultDate,
                12
        );
        repository.save(equipment);

        // Act
        JsonEquipmentRepository reloadedRepository = new JsonEquipmentRepository(jsonFile);
        Equipment reloaded = reloadedRepository.findById(equipment.getId()).orElseThrow();

        // Assert
        assertEquals(equipment, reloaded);
        assertEquals(EquipmentStatus.MAINTENANCE, reloaded.getStatus());
        assertFalse(reloaded.isAvailable());
    }

    @Test
    void writtenJsonShouldNotContainDerivedProperties() throws IOException {
        // Arrange
        Path jsonFile = tempDir.resolve("equipment-test.json");
        JsonEquipmentRepository repository = new JsonEquipmentRepository(jsonFile);
        Equipment equipment = new Equipment(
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

        // Act
        repository.save(equipment);
        String json = Files.readString(jsonFile, StandardCharsets.UTF_8);

        // Assert
        assertTrue(json.contains("\"categoryId\""));
        assertFalse(json.contains("\"category\""), "getCategory() must not be serialized");
        assertFalse(json.contains("\"available\""), "isAvailable() must not be serialized");
    }

    @Test
    void equipmentWithoutStatusInJsonShouldLoadAsAvailable() throws IOException {
        // Arrange
        Path jsonFile = tempDir.resolve("equipment-test.json");
        UUID id = UUID.randomUUID();
        String json = """
                [
                  {
                    "id": "%s",
                    "name": "Football",
                    "description": "Just a regular football",
                    "categoryId": "BALL",
                    "manufacturer": "Unknown",
                    "supplier": "Unknown",
                    "attributes": {}
                  }
                ]
                """.formatted(id);
        Files.writeString(jsonFile, json, StandardCharsets.UTF_8);

        // Act
        JsonEquipmentRepository repository = new JsonEquipmentRepository(jsonFile);

        // Assert
        Equipment loaded = repository.findById(id).orElseThrow();
        assertEquals(EquipmentStatus.AVAILABLE, loaded.getStatus());
        assertTrue(loaded.isAvailable());
    }
}