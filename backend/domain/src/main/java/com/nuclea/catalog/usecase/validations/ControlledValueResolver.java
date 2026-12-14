package com.nuclea.catalog.usecase.validations;

import com.nuclea.catalog.exception.UnknownDictionaryTermException;
import com.nuclea.catalog.gateway.FindDictionaryTermGateway;
import com.nuclea.catalog.model.dictionary.ComparisonForms;
import com.nuclea.catalog.model.dictionary.ControlledValue;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.dictionary.NewSynonym;
import com.nuclea.catalog.model.dictionary.Resolution;
import com.nuclea.catalog.model.dictionary.Synonym;
import com.nuclea.catalog.model.dictionary.TermNormalizer;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ControlledValueResolver {
    private final FindDictionaryTermGateway terms;

    public ControlledValueResolver(FindDictionaryTermGateway terms) {
        this.terms = terms;
    }

    public Resolution resolve(List<ControlledValue> values) {
        Map<ControlledValue, DictionaryTerm> resolved = new LinkedHashMap<>();
        Set<NewSynonym> synonyms = new LinkedHashSet<>();
        for (ControlledValue value : values) {
            DictionaryTerm term = find(value);
            resolved.put(value, term);
            if (!term.knows(value.value().strip())) {
                synonyms.add(new NewSynonym(term.id(), new Synonym(value.value().strip())));
            }
        }
        return new Resolution(resolved, List.copyOf(synonyms));
    }

    private DictionaryTerm find(ControlledValue value) {
        ComparisonForms forms = TermNormalizer.comparisonForms(value.value());
        return terms.findByMatchKey(value.categories(), forms.compact())
            .or(() -> terms.findByMatchKey(value.categories(), forms.withoutSuffix()))
            .orElseThrow(() -> new UnknownDictionaryTermException(value));
    }
}
