package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/// Storage contract for [Equipment], keyed by the equipment's UUID.
public interface EquipmentRepository {

    /// Generates a new random ID for a piece of equipment.
    ///
    /// @return A fresh random UUID.
    default UUID generateRandomId() {
        return UUID.randomUUID();
    }

    /// Stores equipment. Saving equipment whose ID already exists replaces the previous version.
    ///
    /// @param equipment Equipment to store.
    void saveEquipment(Equipment equipment);

    /// Looks up equipment by ID.
    ///
    /// @param id Equipment ID.
    /// @return The matching equipment, or `null` if none exists.
    Optional<Equipment> getEquipmentById(UUID id);

    /// Returns all stored equipment.
    ///
    /// @return All equipment.
    List<Equipment> getAll();

    /// Removes the equipment with the given ID. Does nothing if none exists.
    ///
    /// @param id Equipment ID.
    void removeEquipment(UUID id);
}
