package com.nuclea.catalog.usecase.dictionary;

import com.nuclea.catalog.gateway.FindDictionaryTermGateway;
import com.nuclea.catalog.model.dictionary.ComparisonForms;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.dictionary.MatchPrefix;
import com.nuclea.catalog.model.dictionary.TermNormalizer;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class SuggestTermsUseCase implements SuggestTerms {
    private final FindDictionaryTermGateway terms;

    public SuggestTermsUseCase(FindDictionaryTermGateway terms) {
        this.terms = terms;
    }

    @Override
    public List<TermSuggestion> execute(TermQuery query) {
        Optional<DictionaryTerm> exact = findExact(query);
        MatchPrefix prefix = MatchPrefix.of(query.prefix());
        List<DictionaryTerm> byPrefix = terms.suggest(query.categories(), prefix, query.limit());
        Stream<TermSuggestion> others = byPrefix.stream()
            .filter(term -> exact.isEmpty() || !exact.get().id().equals(term.id()))
            .map(term -> new TermSuggestion(term, false));
        return Stream.concat(exact.stream().map(term -> new TermSuggestion(term, true)), others)
            .limit(query.limit())
            .toList();
    }

    private Optional<DictionaryTerm> findExact(TermQuery query) {
        ComparisonForms forms = TermNormalizer.comparisonForms(query.prefix());
        return terms.findByMatchKey(query.categories(), forms.compact())
            .or(() -> terms.findByMatchKey(query.categories(), forms.withoutSuffix()));
    }
}
