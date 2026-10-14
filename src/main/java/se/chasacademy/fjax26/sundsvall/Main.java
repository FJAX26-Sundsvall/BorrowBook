package se.chasacademy.fjax26.sundsvall;


import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.repository.EquipmentRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryEquipmentRepository;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;

import java.util.UUID;

public class Main {

    static void main() {
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        EquipmentService equipmentService = new EquipmentService(equipmentRepository);
        Category category = new Category();

        category.addCategory("BALL", "Boll");
        category.addCategory("CAR", "Bil");
        category.addCategory("DRUMS", "Trummor");
        equipmentService.createEquipment("Fotboll", "rund", "BALL");
        equipmentService.createEquipment("Mazda", "Zoomzoom", "CAR");
        equipmentService.createEquipment("Yamaha trummor", "Bangbang", "DRUMS");


    }

}
