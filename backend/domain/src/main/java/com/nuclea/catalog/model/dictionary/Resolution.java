package com.nuclea.catalog.model.dictionary;

import java.util.List;
import java.util.Map;

public record Resolution(Map<ControlledValue, DictionaryTerm> terms, List<NewSynonym> synonyms) {
    public Resolution {
        terms = Map.copyOf(terms);
        synonyms = List.copyOf(synonyms);
    }

    public String keyOf(ControlledValue value) {
        return terms.get(value).key();
    }
}
