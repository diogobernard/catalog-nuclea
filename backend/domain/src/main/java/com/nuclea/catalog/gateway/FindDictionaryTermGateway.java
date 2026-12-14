package com.nuclea.catalog.gateway;

import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.dictionary.MatchPrefix;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface FindDictionaryTermGateway {
    Optional<DictionaryTerm> findByMatchKey(Set<DictionaryCategory> categories, String matchKey);

    List<DictionaryTerm> suggest(Set<DictionaryCategory> categories, MatchPrefix prefix, int limit);

    Optional<DictionaryTerm> findById(String id);

    List<DictionaryTerm> list(DictionaryCategory category);
}
