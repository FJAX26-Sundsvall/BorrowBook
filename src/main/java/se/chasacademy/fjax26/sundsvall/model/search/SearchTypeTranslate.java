package se.chasacademy.fjax26.sundsvall.model.search;

import java.util.Locale;
import java.util.function.BiPredicate;

public enum SearchTypeTranslate {
    SEARCHABLEBYCATEGORY((s, term) -> s instanceof SearchableByCategory c
            && c.getCategory().toLowerCase(Locale.ROOT).contains(term)),
    SEARCHABLEBYROLE((s, term) -> s instanceof SearchableByRole r
            && r.getRole().toString().toLowerCase(Locale.ROOT).contains(term)),
    SEARCHABLEBYNAME((s, term) -> s instanceof SearchableByName n
            && n.getName().toLowerCase(Locale.ROOT).contains(term));

    private final BiPredicate<Searchable, String> matcher;

    SearchTypeTranslate(BiPredicate<Searchable, String> matcher) {
        this.matcher = matcher;
    }

    public boolean matches(Searchable s, String term) {
        return matcher.test(s, term.toLowerCase(Locale.ROOT));
    }
}
