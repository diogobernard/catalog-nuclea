package com.nuclea.catalog.support;

import com.nuclea.catalog.gateway.FindDictionaryTermGateway;
import com.nuclea.catalog.gateway.SaveDictionaryTermGateway;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.dictionary.MatchPrefix;
import com.nuclea.catalog.model.dictionary.Synonym;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class InMemoryDictionaryGateway implements FindDictionaryTermGateway, SaveDictionaryTermGateway {
    private final List<DictionaryTerm> terms;
    private final List<String> synonyms;

    InMemoryDictionaryGateway(List<DictionaryTerm> terms, List<String> synonyms) {
        this.terms = terms;
        this.synonyms = synonyms;
    }

    @Override
    public Optional<DictionaryTerm> findByMatchKey(Set<DictionaryCategory> categories, String matchKey) {
        return terms.stream()
            .filter(term -> categories.contains(term.category()) && term.matchKeys().contains(matchKey))
            .findFirst();
    }

    @Override
    public List<DictionaryTerm> suggest(Set<DictionaryCategory> categories, MatchPrefix prefix, int limit) {
        return List.of();
    }

    @Override
    public Optional<DictionaryTerm> findById(String id) {
        return terms.stream().filter(term -> term.id().equals(id)).findFirst();
    }

    @Override
    public List<DictionaryTerm> list(DictionaryCategory category) {
        return terms.stream()
            .filter(term -> term.category() == category)
            .sorted(Comparator.comparing(DictionaryTerm::key))
            .toList();
    }

    @Override
    public DictionaryTerm insert(DictionaryTerm term) {
        return term;
    }

    @Override
    public void addSynonym(String termId, Synonym synonym) {
        synonyms.add(termId + "=" + synonym.value());
    }
}
