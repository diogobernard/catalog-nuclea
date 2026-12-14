package com.nuclea.catalog.model.dictionary;

import com.nuclea.catalog.model.Texts;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public record DictionaryTerm(
        DictionaryCategory category, String key, String label, List<String> synonyms, boolean active) {

    public DictionaryTerm {
        Objects.requireNonNull(category, "A categoria é obrigatória");
        DictionaryKey.requireValid(key);
        Texts.requireText(label, "O rótulo");
        synonyms = List.copyOf(Objects.requireNonNullElse(synonyms, List.of()));
    }

    public static DictionaryTerm newTerm(DictionaryCategory category, String key, String label) {
        return new DictionaryTerm(category, key, label, List.of(), true);
    }

    public String id() {
        return category.value() + ":" + key;
    }

    public Set<String> matchKeys() {
        return TermNormalizer.matchKeys(this);
    }

    public boolean knows(String typed) {
        return key.equals(typed) || label.equals(typed) || synonyms.contains(typed);
    }

    public DictionaryTerm withSynonym(String variation) {
        List<String> extended = new ArrayList<>(synonyms);
        extended.add(variation);
        return new DictionaryTerm(category, key, label, extended, active);
    }
}
