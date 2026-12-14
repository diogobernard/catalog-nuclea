package com.nuclea.catalog.usecase.dictionary;

import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import java.util.List;

public interface ListTerms {
    List<DictionaryTerm> execute(DictionaryCategory category);
}
