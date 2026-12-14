package com.nuclea.catalog.gateway.mongo;

import com.nuclea.catalog.model.component.ApplicationInfo;
import com.nuclea.catalog.model.component.ComponentInfo;
import com.nuclea.catalog.model.component.ComponentKind;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.component.ExternalInfo;
import com.nuclea.catalog.model.component.Language;
import com.nuclea.catalog.model.component.ResourceInfo;
import com.nuclea.catalog.model.component.StackItem;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

record ComponentInfoDocument(
        LanguageDocument language, List<StackItemDocument> stack, String technology, String kind, String version) {

    private static final Logger LOGGER = LoggerFactory.getLogger(ComponentInfoDocument.class);

    record LanguageDocument(String name, String version) {
    }

    static ComponentInfoDocument fromDomain(ComponentInfo info) {
        return switch (info) {
            case ApplicationInfo application -> new ComponentInfoDocument(
                new LanguageDocument(application.language().name(), application.language().version()),
                emptyToNull(application.stack().stream().map(StackItemDocument::fromDomain).toList()),
                null,
                null,
                null);
            case ResourceInfo resource -> new ComponentInfoDocument(
                null, null, resource.technology(), resource.kind().value(), resource.version());
            case ExternalInfo external -> new ComponentInfoDocument(null, null, null, external.kind().value(), null);
        };
    }

    ComponentInfo toDomain(ComponentType type, String component) {
        return switch (type) {
            case APPLICATION ->
                new ApplicationInfo(new Language(language.name(), language.version()), readableStack(component));
            case DATABASE, MESSAGING -> new ResourceInfo(technology, ComponentKind.fromValue(kind), version);
            case EXTERNAL -> new ExternalInfo(ComponentKind.fromValue(kind));
        };
    }

    DocumentChanges collectChanges(ComponentInfoDocument after, DocumentChanges changes) {
        return changes
            .diff("info.language.name", languageName(), after.languageName())
            .diff("info.language.version", languageVersion(), after.languageVersion())
            .diff("info.stack", stack, after.stack)
            .diff("info.technology", technology, after.technology)
            .diff("info.kind", kind, after.kind)
            .diff("info.version", version, after.version);
    }

    private List<StackItem> readableStack(String component) {
        return Optional.ofNullable(stack).orElse(List.of()).stream()
            .filter(item -> isReadable(item, component))
            .map(StackItemDocument::toDomain)
            .toList();
    }

    private static boolean isReadable(StackItemDocument item, String component) {
        if (!item.isWellFormed()) {
            LOGGER.warn(
                "evento=documento_inesperado recurso=components operacao=consultar componente={} campo=info.stack "
                    + "mensagem=\"item sem version nem available_versions\"",
                LogSanitizer.sanitize(component));
        }
        return item.isWellFormed();
    }

    private String languageName() {
        return language == null ? null : language.name();
    }

    private String languageVersion() {
        return language == null ? null : language.version();
    }

    private static List<StackItemDocument> emptyToNull(List<StackItemDocument> items) {
        return items.isEmpty() ? null : items;
    }
}
