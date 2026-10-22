package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.AttributeDefinition;
import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.repository.EquipmentRepository;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class EquipmentService {

    private final EquipmentRepository repository;
    private final CategoryService categoryService;

    public EquipmentService(EquipmentRepository repository, CategoryService categoryService) {
        this.repository = repository;
        this.categoryService = categoryService;
    }

    public Equipment createEquipment(String name, String description, String categoryId, Map<String, AttributeDefinition> attributes) {
        Category category = categoryService.getCategoryById(categoryId);

        for (AttributeDefinition attr : category.allowedAttributes()) {
            if (attr.required() && !attributes.containsKey(attr.name())) {
                throw new IllegalArgumentException("Illegal attribute: " + attr.name() + " on Category: " + category.id());
            }
        }

        Equipment equipment = new Equipment(repository.generateRandomId(), name, description, categoryId, attributes);
        repository.saveEquipment(equipment);
        return equipment;
    }

    public List<Equipment> getAll() {
        return repository.getAll();
    }

    public List<Equipment> getEquipmentByName(String name) {
        List<Equipment> equipments = getAll();

        return equipments.stream()
                .filter(equipment -> equipment.getName().equals(name))
                .toList();
    }

    public List<Equipment> getEquipmentByCategory(String categoryId) {
        List<Equipment> equipments = getAll();

        return equipments.stream()
                .filter(equipment -> equipment.getCategoryId().equals(categoryId))
                .toList();
    }

    public Equipment getEquipmentById(UUID id) {
        return repository.getEquipmentById(id);
    }

    public void removeEquipment(UUID id) {
        repository.removeEquipment(id);
    }
}
