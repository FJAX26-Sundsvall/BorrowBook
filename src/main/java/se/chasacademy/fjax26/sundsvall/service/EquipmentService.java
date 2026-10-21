package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.repository.EquipmentRepository;

import java.util.List;
import java.util.UUID;

public class EquipmentService {

    private final EquipmentRepository repository;
    private final CategoryService categoryService;

    public EquipmentService(EquipmentRepository repository, CategoryService categoryService) {
        this.repository = repository;
        this.categoryService = categoryService;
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
