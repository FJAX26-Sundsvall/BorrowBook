package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EquipmentRepository {

    default UUID generateRandomId() {
        return UUID.randomUUID();
    }

    void saveEquipment(Equipment equipment);

    Optional<Equipment> getEquipmentById(UUID id);

    List<Equipment> getAll();

    void removeEquipment(UUID id);
}
