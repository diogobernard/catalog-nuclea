package com.nuclea.catalog.usecase.dictionary;

import com.nuclea.catalog.model.dictionary.DictionaryTerm;

public record TermCreation(DictionaryTerm term, TermOutcome outcome) {
}
