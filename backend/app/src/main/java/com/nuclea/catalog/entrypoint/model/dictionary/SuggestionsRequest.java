package com.nuclea.catalog.entrypoint.model.dictionary;

import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.usecase.dictionary.TermQuery;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public record SuggestionsRequest(List<String> category, String prefix, String limit) {
    private static final int DEFAULT_LIMIT = 10;
    private static final int MIN_LIMIT = 1;
    private static final int MAX_LIMIT = 50;
    private static final int MAX_PREFIX_LENGTH = 100;

    public TermQuery toDomain() {
        if (category == null || category.isEmpty()) {
            throw new IllegalArgumentException("Informe ao menos uma categoria (category) do dicionário");
        }
        if (prefix == null || prefix.isBlank() || prefix.length() > MAX_PREFIX_LENGTH) {
            throw new IllegalArgumentException("O prefixo (prefix) deve ter de 1 a " + MAX_PREFIX_LENGTH + " caracteres");
        }
        Set<DictionaryCategory> categories =
            category.stream().map(DictionaryCategory::fromValue).collect(Collectors.toSet());
        return new TermQuery(categories, prefix, parsedLimit());
    }

    private int parsedLimit() {
        if (limit == null) {
            return DEFAULT_LIMIT;
        }
        try {
            int parsed = Integer.parseInt(limit);
            if (parsed >= MIN_LIMIT && parsed <= MAX_LIMIT) {
                return parsed;
            }
        } catch (NumberFormatException _) {
            throw invalidLimit();
        }
        throw invalidLimit();
    }

    private static IllegalArgumentException invalidLimit() {
        return new IllegalArgumentException("O limite (limit) deve ser um número de " + MIN_LIMIT + " a " + MAX_LIMIT);
    }
}
