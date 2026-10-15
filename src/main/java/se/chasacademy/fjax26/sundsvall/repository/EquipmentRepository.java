package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.util.List;
import java.util.UUID;

public interface EquipmentRepository {

    default UUID generateRandomId() {
        return UUID.randomUUID();
    }

    void saveEquipment(Equipment equipment);

    Equipment getEquipmentById(UUID id);

    List<Equipment> getAll();

    void removeEquipment(UUID id);
}
