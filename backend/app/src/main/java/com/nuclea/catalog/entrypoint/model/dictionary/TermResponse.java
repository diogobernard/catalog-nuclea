package com.nuclea.catalog.entrypoint.model.dictionary;

import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import java.util.List;

public record TermResponse(
        String id, String category, String key, String label, List<String> synonyms, boolean active) {

    public static TermResponse fromDomain(DictionaryTerm term) {
        return new TermResponse(
            term.id(),
            term.category().value(),
            term.key(),
            term.label(),
            term.synonyms(),
            term.active());
    }
}
