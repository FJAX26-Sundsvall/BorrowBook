package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class InMemoryEquipmentRepository implements EquipmentRepository {
    private final Map<UUID, Equipment> equipment = new HashMap<>();

    public Equipment getEquipmentById(UUID id) {
        return equipment.get(id);
    }

    @Override
    public List<Equipment> getAll() {
        return List.copyOf(equipment.values());
    }

    @Override
    public void removeEquipment(UUID id) {
        equipment.remove(id);
    }

    public void saveEquipment(Equipment equipment) {
        this.equipment.put(equipment.getId(), equipment);
    }
}
