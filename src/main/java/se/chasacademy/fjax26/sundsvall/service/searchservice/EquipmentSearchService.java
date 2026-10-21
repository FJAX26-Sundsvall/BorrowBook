package se.chasacademy.fjax26.sundsvall.service.searchservice;

import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.SearchService;

import java.util.List;
import java.util.Locale;

public class EquipmentSearchService implements SearchService<Equipment> {
    private final EquipmentService equipmentService;

    public EquipmentSearchService(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @Override
    public List<Equipment> getByName(String name) {

        if (name == null || name.isBlank()) {
            return List.of();
        }

        List<Equipment> equipments = equipmentService.getAll();
        String nameLowerCase = name.toLowerCase(Locale.ROOT);

        return equipments.stream()
                .filter(equipment -> equipment.getName()
                        .toLowerCase(Locale.ROOT)
                        .contains(nameLowerCase))
                .toList();
    }

    @Override
    public List<Equipment> getByCategory(String categoryString) {

        if (categoryString == null || categoryString.isBlank()) {
            return List.of();
        }

        List<Equipment> equipments = equipmentService.getAll();

        String categoryLowerCase = categoryString.toLowerCase(Locale.ROOT);

        return equipments.stream()
                .filter(equipment -> equipment.getCategoryId()
                        .toLowerCase(Locale.ROOT)
                        .contains(categoryLowerCase))
                .toList();
    }

}
