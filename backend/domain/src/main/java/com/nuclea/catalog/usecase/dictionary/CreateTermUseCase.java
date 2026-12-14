package com.nuclea.catalog.usecase.dictionary;

import com.nuclea.catalog.exception.TermKeyInUseException;
import com.nuclea.catalog.gateway.FindDictionaryTermGateway;
import com.nuclea.catalog.gateway.SaveDictionaryTermGateway;
import com.nuclea.catalog.model.dictionary.ComparisonForms;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.dictionary.Synonym;
import com.nuclea.catalog.model.dictionary.TermNormalizer;
import java.util.Optional;

public final class CreateTermUseCase implements CreateTerm {
    private final FindDictionaryTermGateway finder;
    private final SaveDictionaryTermGateway saver;

    public CreateTermUseCase(FindDictionaryTermGateway finder, SaveDictionaryTermGateway saver) {
        this.finder = finder;
        this.saver = saver;
    }

    @Override
    public TermCreation execute(NewTerm newTerm) {
        Optional<DictionaryTerm> matched = findVariationOf(newTerm);
        if (matched.isPresent()) {
            return matched(matched.get(), newTerm);
        }
        requireKeyFree(newTerm);
        return insert(newTerm);
    }

    private TermCreation insert(NewTerm newTerm) {
        DictionaryTerm term = DictionaryTerm.newTerm(newTerm.category(), newTerm.key(), newTerm.label().strip());
        try {
            return new TermCreation(saver.insert(term), TermOutcome.CREATED);
        } catch (TermKeyInUseException concurrent) {
            return findVariationOf(newTerm)
                .map(existing -> matched(existing, newTerm))
                .orElseThrow(() -> concurrent);
        }
    }

    private TermCreation matched(DictionaryTerm existing, NewTerm newTerm) {
        String variation = newTerm.label().strip();
        if (existing.knows(variation)) {
            return new TermCreation(existing, TermOutcome.MATCHED);
        }
        saver.addSynonym(existing.id(), new Synonym(variation));
        return new TermCreation(existing.withSynonym(variation), TermOutcome.MATCHED);
    }

    private Optional<DictionaryTerm> findVariationOf(NewTerm newTerm) {
        ComparisonForms forms = TermNormalizer.comparisonForms(newTerm.label());
        return finder.findByMatchKey(newTerm.category().keySpace(), forms.compact())
            .or(() -> finder.findByMatchKey(newTerm.category().keySpace(), forms.withoutSuffix()));
    }

    private void requireKeyFree(NewTerm newTerm) {
        String compactKey = TermNormalizer.comparisonForms(newTerm.key()).compact();
        finder.findByMatchKey(newTerm.category().keySpace(), compactKey).ifPresent(existing -> {
            throw new TermKeyInUseException(newTerm.key(), existing.id());
        });
    }
}
