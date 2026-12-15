package com.nuclea.catalog.model.integration;

import com.nuclea.catalog.exception.InvalidPermissionException;
import com.nuclea.catalog.exception.MissingProtocolException;
import com.nuclea.catalog.model.Texts;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.dictionary.ControlledValue;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.Resolution;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public record Integration(
        String id,
        String product,
        String originId,
        String destinationId,
        IntegrationMode mode,
        String protocol,
        Permission permission,
        String description) {

    private static final String PROTOCOL_FIELD = "protocol";

    public Integration {
        Texts.requireText(product, "O produto");
        Texts.requireText(originId, "A origem (origin_id)");
        Texts.requireText(destinationId, "O destino (destination_id)");
        Objects.requireNonNull(mode, "O modo da integração é obrigatório");
        protocol = Texts.blankToNull(protocol);
        if (originId.equals(destinationId)) {
            throw new IllegalArgumentException("A origem e o destino da integração devem ser componentes diferentes");
        }
        description = Texts.blankToNull(description);
    }

    public IntegrationKey key() {
        return new IntegrationKey(product, originId, destinationId);
    }

    public Integration withId(String newId) {
        return new Integration(newId, product, originId, destinationId, mode, protocol, permission, description);
    }

    public void requireProtocolFor(CatalogComponent origin, CatalogComponent destination) {
        var required = Set.of(ComponentType.APPLICATION, ComponentType.EXTERNAL);
        if (protocol == null && required.contains(origin.type()) && required.contains(destination.type())) {
            throw new MissingProtocolException();
        }
    }

    public void requirePermissionFor(CatalogComponent origin, CatalogComponent destination) {
        boolean involvesDatabase = origin.type() == ComponentType.DATABASE || destination.type() == ComponentType.DATABASE;
        if (involvesDatabase && permission == null) {
            throw InvalidPermissionException.required();
        }
        if (!involvesDatabase && permission != null) {
            throw InvalidPermissionException.notApplicable();
        }
    }

    public List<ControlledValue> controlledValues() {
        return protocol == null ? List.of() : List.of(protocolValue());
    }

    public Integration withResolvedValues(Resolution resolution) {
        if (protocol == null) {
            return this;
        }
        String resolved = resolution.keyOf(protocolValue());
        return new Integration(id, product, originId, destinationId, mode, resolved, permission, description);
    }

    private ControlledValue protocolValue() {
        return new ControlledValue(PROTOCOL_FIELD, Set.of(DictionaryCategory.PROTOCOL), protocol);
    }
}
