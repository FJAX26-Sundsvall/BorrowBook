package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EquipmentRepository {

    default UUID generateRandomId() {
        return UUID.randomUUID();
    }

    Equipment save(Equipment equipment);

    Optional<Equipment> findById(UUID id);

    List<Equipment> findAll();

    boolean deleteById(UUID id);
}
