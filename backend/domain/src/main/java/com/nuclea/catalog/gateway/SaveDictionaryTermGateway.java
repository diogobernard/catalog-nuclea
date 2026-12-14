package com.nuclea.catalog.gateway;

import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.dictionary.Synonym;

public interface SaveDictionaryTermGateway {
    DictionaryTerm insert(DictionaryTerm term);

    void addSynonym(String termId, Synonym synonym);
}
