package com.nuclea.catalog.model.dictionary;

public record MatchPrefix(String value) {
    public static MatchPrefix of(String typed) {
        return new MatchPrefix(TermNormalizer.comparisonForms(typed).compact());
    }
}
