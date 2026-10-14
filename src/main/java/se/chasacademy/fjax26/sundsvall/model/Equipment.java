package se.chasacademy.fjax26.sundsvall.model;

import java.util.UUID;

public class Equipment {
    private String name;
    private String description;
    private boolean available;
    private final UUID id;
    private EquipmentType equipmentType;

    public Equipment(String name, String description, EquipmentType equipmentType) {
        this.name = name;
        this.description = description;
        this.available = true;
        this.id = UUID.randomUUID();
    }


}
