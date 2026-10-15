package se.chasacademy.fjax26.sundsvall.repository;

import java.util.Set;


public interface CategoryRepository {
    Set<String> getCategories();

    void saveCategory(String name);

    void removeCategory(String name);
}
