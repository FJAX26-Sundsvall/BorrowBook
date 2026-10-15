package se.chasacademy.fjax26.sundsvall.repository;

import java.util.Set;


public interface CategoryRepository {
    Set<String> getCategories();

    void addCategory(String name)
            throws
            IllegalArgumentException,
            UnsupportedOperationException,
            NullPointerException,
            ClassCastException ;

    void deleteCategory(String name)
            throws
            IllegalArgumentException,
            UnsupportedOperationException ;

    void removeCategory(String trummor);
}
