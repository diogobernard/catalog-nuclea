package com.nuclea.catalog.usecase.validations;

import com.nuclea.catalog.gateway.SaveDictionaryTermGateway;
import com.nuclea.catalog.model.dictionary.NewSynonym;
import java.util.List;

public final class SynonymRecorder {
    private final SaveDictionaryTermGateway terms;

    public SynonymRecorder(SaveDictionaryTermGateway terms) {
        this.terms = terms;
    }

    public void record(List<NewSynonym> synonyms) {
        synonyms.forEach(newSynonym -> terms.addSynonym(newSynonym.termId(), newSynonym.synonym()));
    }
}
