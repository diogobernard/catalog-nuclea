package com.nuclea.catalog.support;

import com.nuclea.catalog.exception.TermKeyInUseException;
import com.nuclea.catalog.gateway.FindDictionaryTermGateway;
import com.nuclea.catalog.gateway.SaveDictionaryTermGateway;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.dictionary.MatchPrefix;
import com.nuclea.catalog.model.dictionary.Synonym;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class FakeDictionary implements FindDictionaryTermGateway, SaveDictionaryTermGateway {
    private final List<DictionaryTerm> terms = new ArrayList<>();
    private final List<String> events;
    private DictionaryTerm concurrentWinner;

    public FakeDictionary(List<String> events, DictionaryTerm... initial) {
        this.events = events;
        terms.addAll(List.of(initial));
    }

    public static FakeDictionary of(DictionaryTerm... initial) {
        return new FakeDictionary(new ArrayList<>(), initial);
    }

    public static FakeDictionary withCatalogTerms(List<String> events) {
        return new FakeDictionary(
            events,
            DictionaryTerm.newTerm(DictionaryCategory.LANGUAGE, "java", "Java"),
            DictionaryTerm.newTerm(DictionaryCategory.TECHNOLOGY, "jboss", "JBoss"),
            DictionaryTerm.newTerm(DictionaryCategory.TECHNOLOGY, "atlante", "Atlante"),
            DictionaryTerm.newTerm(DictionaryCategory.TECHNOLOGY, "postgres", "PostgreSQL"),
            DictionaryTerm.newTerm(DictionaryCategory.FRAMEWORK, "spring-boot", "Spring Boot"));
    }

    public void simulateConcurrentWinner(DictionaryTerm winner) {
        this.concurrentWinner = winner;
    }

    public List<DictionaryTerm> terms() {
        return List.copyOf(terms);
    }

    @Override
    public Optional<DictionaryTerm> findByMatchKey(Set<DictionaryCategory> categories, String matchKey) {
        return terms.stream()
            .filter(term -> categories.contains(term.category()))
            .filter(term -> term.matchKeys().contains(matchKey))
            .findFirst();
    }

    @Override
    public List<DictionaryTerm> suggest(Set<DictionaryCategory> categories, MatchPrefix prefix, int limit) {
        return terms.stream()
            .filter(term -> categories.contains(term.category()))
            .filter(term -> term.matchKeys().stream().anyMatch(key -> key.startsWith(prefix.value())))
            .sorted(Comparator.comparing(DictionaryTerm::key))
            .limit(limit)
            .toList();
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
        if (concurrentWinner != null) {
            terms.add(concurrentWinner);
            throw new TermKeyInUseException(term.key(), concurrentWinner.id());
        }
        events.add("termo:" + term.id());
        terms.add(term);
        return term;
    }

    @Override
    public void addSynonym(String termId, Synonym synonym) {
        events.add("sinonimo:" + termId + ":" + synonym.value());
        DictionaryTerm current = findById(termId).orElseThrow();
        terms.set(terms.indexOf(current), current.withSynonym(synonym.value()));
    }
}
