package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.util.List;
import java.util.UUID;

public class JsonEquipmentRepository extends AbstractJsonRepository<Equipment, UUID> implements EquipmentRepository {

    @Override
    public void saveEquipment(Equipment equipment) {

    }

    @Override
    public Equipment getEquipmentById(UUID id) {
        return null;
    }

    @Override
    public List<Equipment> getAll() {
        return List.of();
    }

    @Override
    public void removeEquipment(UUID id) {

    }
}
