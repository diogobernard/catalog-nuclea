package com.nuclea.catalog.usecase.dictionary;

import com.nuclea.catalog.model.dictionary.DictionaryTerm;

public record TermSuggestion(DictionaryTerm term, boolean exact) {
}
