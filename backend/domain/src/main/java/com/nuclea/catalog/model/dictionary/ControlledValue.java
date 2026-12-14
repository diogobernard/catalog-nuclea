package com.nuclea.catalog.model.dictionary;

import java.util.Set;

public record ControlledValue(String field, Set<DictionaryCategory> categories, String value) {
    public ControlledValue {
        categories = Set.copyOf(categories);
    }
}
