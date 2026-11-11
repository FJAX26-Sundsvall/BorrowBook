package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public class JsonEquipmentRepository extends AbstractJsonRepository<Equipment, UUID> implements EquipmentRepository {

    public JsonEquipmentRepository(Path path) {
        super(path, Equipment.class, Equipment::getId);
    }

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
