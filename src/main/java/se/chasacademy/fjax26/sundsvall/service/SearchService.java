package se.chasacademy.fjax26.sundsvall.service;

import java.util.List;

public interface SearchService<T> {

    List<T> getByName(String name);

    List<T> getByCategory(String categoryString);

}
