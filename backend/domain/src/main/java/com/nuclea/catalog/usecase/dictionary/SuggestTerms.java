package com.nuclea.catalog.usecase.dictionary;

import java.util.List;

public interface SuggestTerms {
    List<TermSuggestion> execute(TermQuery query);
}
