package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.EquipmentRepository;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;

public class EquipmentService {

    EquipmentRepository repository;
    public EquipmentService(EquipmentRepository repository) {
        this.repository = repository;
    }

    public void createEquipment(String name, String description, String category) {
        repository.saveEquipment(new Equipment(repository.generateRandomId(), name, description, category));
    }
}
