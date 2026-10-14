package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.util.UUID;

public interface EquipmentRepository {
    void saveEquipment(Equipment equipment);
    Equipment getEquipmentById(UUID id);

    default UUID generateRandomId() {
        return UUID.randomUUID();
    }
}
