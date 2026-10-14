package se.chasacademy.fjax26.sundsvall.model;

import se.chasacademy.fjax26.sundsvall.service.CategoryService;

import java.util.UUID;

public class Equipment {
    private final UUID id;
    private String name;
    private String description;
    private boolean available;
    private CategoryService categoryService;

    public Equipment(String name, String description, CategoryService categoryService) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.description = description;
        this.available = true;
        this.categoryService = categoryService;
    }

    public UUID getId(){
        return id;
    }

}
