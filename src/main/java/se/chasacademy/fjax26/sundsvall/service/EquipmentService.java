package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.repository.EquipmentRepository;

import java.util.List;
import java.util.UUID;

public class EquipmentService {

    private final EquipmentRepository repository;

    public EquipmentService(EquipmentRepository repository) {
        this.repository = repository;
    }

    public Equipment createEquipment(String name, String description, String categoryId) {
        Equipment equipment = new Equipment(repository.generateRandomId(), name, description, categoryId);
        repository.saveEquipment(equipment);
        return equipment;
    }

    public List<Equipment> getAll() {
        return repository.getAll();
    }

    public Equipment getEquipmentById(UUID id) {
        return repository.getEquipmentById(id);
    }

    public void removeEquipment(UUID id) {
        repository.removeEquipment(id);
    }
}
