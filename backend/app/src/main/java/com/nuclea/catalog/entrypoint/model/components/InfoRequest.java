package com.nuclea.catalog.entrypoint.model.components;

import com.nuclea.catalog.model.component.ApplicationInfo;
import com.nuclea.catalog.model.component.ComponentInfo;
import com.nuclea.catalog.model.component.ComponentKind;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.component.ExternalInfo;
import com.nuclea.catalog.model.component.ResourceInfo;
import com.nuclea.catalog.model.component.StackItem;
import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.List;

public record InfoRequest(
        @Valid LanguageRequest language,
        List<@Valid StackItemRequest> stack,
        String technology,
        String kind,
        String version) {

    public ComponentInfo toDomain(ComponentType type) {
        return switch (type) {
            case APPLICATION -> application();
            case DATABASE, MESSAGING -> resource(type);
            case EXTERNAL -> external();
        };
    }

    private ApplicationInfo application() {
        rejectMixed(ComponentType.APPLICATION, technology, kind, version);
        if (language == null) {
            throw new IllegalArgumentException("A linguagem (info.language) é obrigatória para aplicações");
        }
        List<StackItem> items = stack == null ? List.of() : stack.stream().map(StackItemRequest::toDomain).toList();
        return new ApplicationInfo(language.toDomain(), items);
    }

    private ResourceInfo resource(ComponentType type) {
        rejectMixed(type, language, stack);
        return new ResourceInfo(technology, ComponentKind.fromValue(kind), version);
    }

    private ExternalInfo external() {
        rejectMixed(ComponentType.EXTERNAL, language, stack, technology, version);
        return new ExternalInfo(ComponentKind.fromValue(kind));
    }

    private static void rejectMixed(ComponentType type, Object... foreignFields) {
        if (Arrays.stream(foreignFields).anyMatch(InfoRequest::isPresent)) {
            throw new IllegalArgumentException(
                "As informações (info) misturam campos de outro tipo; o tipo " + type.value()
                    + " não aceita esses campos. Remova-os com null ao trocar o tipo");
        }
    }

    private static boolean isPresent(Object field) {
        if (field instanceof String text) {
            return !text.isBlank();
        }
        if (field instanceof List<?> list) {
            return !list.isEmpty();
        }
        return field != null;
    }
}
