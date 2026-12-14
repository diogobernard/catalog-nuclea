package com.nuclea.catalog.model.dictionary;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class TermNormalizer {
    private static final Pattern IGNORED_CHARACTERS = Pattern.compile("[\\s.-]+");
    // Sufixos comuns que não distinguem o termo (postgresDB e postgres); lista inicial, mais longos primeiro.
    private static final List<String> IGNORED_SUFFIXES = List.of("database", "db");

    private TermNormalizer() {
    }

    public static ComparisonForms comparisonForms(String typed) {
        String compact = IGNORED_CHARACTERS.matcher(typed.toLowerCase(Locale.ROOT)).replaceAll("");
        return new ComparisonForms(compact, withoutSuffix(compact));
    }

    public static Set<String> matchKeys(DictionaryTerm term) {
        Set<String> keys = new LinkedHashSet<>();
        Stream.concat(Stream.of(term.key(), term.label()), term.synonyms().stream())
            .map(TermNormalizer::comparisonForms)
            .forEach(forms -> {
                keys.add(forms.compact());
                keys.add(forms.withoutSuffix());
            });
        return Set.copyOf(keys);
    }

    private static String withoutSuffix(String compact) {
        return IGNORED_SUFFIXES.stream()
            .filter(suffix -> compact.length() > suffix.length() && compact.endsWith(suffix))
            .findFirst()
            .map(suffix -> compact.substring(0, compact.length() - suffix.length()))
            .orElse(compact);
    }
}
