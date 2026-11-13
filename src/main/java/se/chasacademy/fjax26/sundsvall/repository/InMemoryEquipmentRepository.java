package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.util.*;

/// [EquipmentRepository] backed by an in-memory `HashMap` keyed by equipment ID. Not thread-safe; data is lost when the JVM exits.
public class InMemoryEquipmentRepository implements EquipmentRepository {
    private final Map<UUID, Equipment> equipment = new HashMap<>();

    /// Returns the equipment with the given ID, or `null` if the map has no such key.
    ///
    /// @param id Equipment ID.
    /// @return The matching equipment, or `null`.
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

    /// Inserts or replaces the equipment under its own ID (upsert).
    ///
    /// @param equipment Equipment to store.
    public void saveEquipment(Equipment equipment) {
        this.equipment.put(equipment.getId(), equipment);
    }
}
