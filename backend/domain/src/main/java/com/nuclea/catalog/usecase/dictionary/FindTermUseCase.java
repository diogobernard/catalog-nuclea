package com.nuclea.catalog.usecase.dictionary;

import com.nuclea.catalog.gateway.FindDictionaryTermGateway;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import java.util.Optional;

public final class FindTermUseCase implements FindTerm {
    private final FindDictionaryTermGateway terms;

    public FindTermUseCase(FindDictionaryTermGateway terms) {
        this.terms = terms;
    }

    @Override
    public Optional<DictionaryTerm> execute(String id) {
        return terms.findById(id);
    }
}
