package com.nuclea.catalog.exception;

import com.nuclea.catalog.model.dictionary.ControlledValue;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class UnknownDictionaryTermException extends RuntimeException {
    private final String field;
    private final transient List<DictionaryCategory> categories;
    private final String value;

    public UnknownDictionaryTermException(ControlledValue controlled) {
        super(message(controlled));
        this.field = controlled.field();
        this.categories = sorted(controlled);
        this.value = controlled.value();
    }

    public String field() {
        return field;
    }

    public List<DictionaryCategory> categories() {
        return categories;
    }

    public String value() {
        return value;
    }

    private static String message(ControlledValue controlled) {
        String names = sorted(controlled).stream().map(DictionaryCategory::value).collect(Collectors.joining(", "));
        return "O valor \"" + controlled.value() + "\" não existe no dicionário (categorias: " + names
            + "). Escolha uma sugestão ou salve-o como termo novo.";
    }

    private static List<DictionaryCategory> sorted(ControlledValue controlled) {
        return controlled.categories().stream().sorted(Comparator.comparing(DictionaryCategory::value)).toList();
    }
}
