package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.util.*;

public class InMemoryEquipmentRepository implements EquipmentRepository {
    private final Map<UUID, Equipment> equipment = new HashMap<>();

    @Override
    public Optional<Equipment> findById(UUID id) {
        return Optional.ofNullable(equipment.get(id));
    }

    @Override
    public List<Equipment> findAll() {
        return List.copyOf(equipment.values());
    }

    @Override
    public boolean deleteById(UUID id) {
        return equipment.remove(id) != null;
    }

    @Override
    public Equipment save(Equipment equipment) {
        this.equipment.put(equipment.getId(), equipment);
        return equipment;
    }
}
