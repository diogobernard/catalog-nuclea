package com.nuclea.catalog.entrypoint.model.dictionary;

import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.usecase.dictionary.TermSuggestion;

public record SuggestionResponse(String id, String category, String key, String label, boolean exact) {
    public static SuggestionResponse fromDomain(TermSuggestion suggestion) {
        DictionaryTerm term = suggestion.term();
        return new SuggestionResponse(
            term.id(),
            term.category().value(),
            term.key(),
            term.label(),
            suggestion.exact());
    }
}
