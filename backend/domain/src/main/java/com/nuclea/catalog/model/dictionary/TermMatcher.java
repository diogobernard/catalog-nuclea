package com.nuclea.catalog.model.dictionary;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class TermMatcher {
    private final List<DictionaryTerm> terms;

    public TermMatcher(List<DictionaryTerm> terms) {
        this.terms = List.copyOf(terms);
    }

    public Optional<DictionaryTerm> match(String typed) {
        ComparisonForms forms = TermNormalizer.comparisonForms(typed);
        return terms.stream().filter(term -> matches(term.matchKeys(), forms)).findFirst();
    }

    private static boolean matches(Set<String> matchKeys, ComparisonForms forms) {
        return matchKeys.contains(forms.compact()) || matchKeys.contains(forms.withoutSuffix());
    }
}
