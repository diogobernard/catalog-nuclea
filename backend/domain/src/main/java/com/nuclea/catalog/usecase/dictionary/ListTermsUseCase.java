package com.nuclea.catalog.usecase.dictionary;

import com.nuclea.catalog.gateway.FindDictionaryTermGateway;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import java.util.List;

public final class ListTermsUseCase implements ListTerms {
    private final FindDictionaryTermGateway terms;

    public ListTermsUseCase(FindDictionaryTermGateway terms) {
        this.terms = terms;
    }

    @Override
    public List<DictionaryTerm> execute(DictionaryCategory category) {
        return terms.list(category);
    }
}
