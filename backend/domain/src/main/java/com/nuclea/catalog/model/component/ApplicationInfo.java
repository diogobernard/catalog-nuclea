package com.nuclea.catalog.model.component;

import com.nuclea.catalog.model.dictionary.ControlledValue;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.Resolution;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public record ApplicationInfo(Language language, List<StackItem> stack) implements ComponentInfo {
    private static final String LANGUAGE_FIELD = "info.language.name";
    private static final String STACK_FIELD = "info.stack[].name";
    private static final Set<DictionaryCategory> STACK_CATEGORIES =
        Set.of(DictionaryCategory.FRAMEWORK, DictionaryCategory.TECHNOLOGY);

    public ApplicationInfo {
        Objects.requireNonNull(language, "A linguagem da aplicação é obrigatória");
        stack = List.copyOf(Objects.requireNonNullElse(stack, List.of()));
        if (stack.stream().map(StackItem::name).distinct().count() != stack.size()) {
            throw new IllegalArgumentException("A stack não pode repetir a mesma tecnologia");
        }
    }

    @Override
    public ComponentType type() {
        return ComponentType.APPLICATION;
    }

    @Override
    public List<ControlledValue> controlledValues() {
        List<ControlledValue> values = new ArrayList<>();
        values.add(languageValue());
        stack.forEach(item -> values.add(stackValue(item)));
        return List.copyOf(values);
    }

    @Override
    public ApplicationInfo withResolvedValues(Resolution resolution) {
        Language resolvedLanguage = new Language(resolution.keyOf(languageValue()), language.version());
        List<StackItem> resolvedStack = stack.stream()
            .map(item -> item.withName(resolution.keyOf(stackValue(item))))
            .toList();
        return new ApplicationInfo(resolvedLanguage, resolvedStack);
    }

    private ControlledValue languageValue() {
        return new ControlledValue(LANGUAGE_FIELD, Set.of(DictionaryCategory.LANGUAGE), language.name());
    }

    private static ControlledValue stackValue(StackItem item) {
        return new ControlledValue(STACK_FIELD, STACK_CATEGORIES, item.name());
    }
}
