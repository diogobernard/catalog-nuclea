package com.nuclea.catalog.usecase.dictionary;

import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import java.util.Optional;

public interface FindTerm {
    Optional<DictionaryTerm> execute(String id);
}
