package com.nuclea.catalog.usecase.dictionary;

import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import java.util.Set;

public record TermQuery(Set<DictionaryCategory> categories, String prefix, int limit) {
    public TermQuery {
        categories = Set.copyOf(categories);
    }
}
