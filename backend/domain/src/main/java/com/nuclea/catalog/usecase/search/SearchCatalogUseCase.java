package com.nuclea.catalog.usecase.search;

import com.nuclea.catalog.gateway.FindDictionaryTermGateway;
import com.nuclea.catalog.gateway.SearchCatalogGateway;
import com.nuclea.catalog.model.dictionary.ComparisonForms;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.dictionary.TermNormalizer;
import com.nuclea.catalog.model.search.SearchFilters;
import com.nuclea.catalog.model.search.SearchResult;
import com.nuclea.catalog.model.search.SearchResultAssembler;
import java.util.Optional;
import java.util.Set;

public final class SearchCatalogUseCase implements SearchCatalog {
    private static final Set<DictionaryCategory> TECHNOLOGY_CATEGORIES =
        Set.of(DictionaryCategory.LANGUAGE, DictionaryCategory.FRAMEWORK, DictionaryCategory.TECHNOLOGY);

    private final FindDictionaryTermGateway terms;
    private final SearchCatalogGateway search;

    public SearchCatalogUseCase(FindDictionaryTermGateway terms, SearchCatalogGateway search) {
        this.terms = terms;
        this.search = search;
    }

    @Override
    public SearchResult execute(SearchFilters filters) {
        if (filters.hasVersion() && !filters.hasTechnology()) {
            throw new IllegalArgumentException("Informe a tecnologia (technology) para filtrar por versão");
        }
        if (!filters.hasTechnology()) {
            return SearchResultAssembler.assemble(filters, search.findCandidates(filters));
        }
        return resolve(filters.technology())
            .map(term -> filters.withTechnology(term.key()))
            .map(resolved -> SearchResultAssembler.assemble(resolved, search.findCandidates(resolved)))
            .orElseGet(SearchResult::empty);
    }

    private Optional<DictionaryTerm> resolve(String typed) {
        ComparisonForms forms = TermNormalizer.comparisonForms(typed);
        return terms.findByMatchKey(TECHNOLOGY_CATEGORIES, forms.compact())
            .or(() -> terms.findByMatchKey(TECHNOLOGY_CATEGORIES, forms.withoutSuffix()));
    }
}
