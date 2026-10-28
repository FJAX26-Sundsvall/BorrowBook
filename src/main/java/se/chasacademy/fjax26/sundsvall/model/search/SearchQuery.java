package se.chasacademy.fjax26.sundsvall.model.search;

public record SearchQuery(SearchTypeTranslate type, String searchTerm, boolean include) {
}
