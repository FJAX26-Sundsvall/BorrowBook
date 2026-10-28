package se.chasacademy.fjax26.sundsvall.model.search;

import se.chasacademy.fjax26.sundsvall.model.UserRole;

public interface SearchableByRole extends Searchable {
    UserRole getRole();
}
