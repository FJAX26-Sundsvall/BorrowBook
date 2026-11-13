package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.util.*;

public class InMemoryEquipmentRepository implements EquipmentRepository {
    private final Map<UUID, Equipment> equipment = new HashMap<>();

    @Override
    public Optional<Equipment> getEquipmentById(UUID id) {
        return Optional.ofNullable(equipment.get(id));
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
