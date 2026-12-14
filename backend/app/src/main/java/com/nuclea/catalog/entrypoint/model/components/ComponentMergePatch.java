package com.nuclea.catalog.entrypoint.model.components;

import com.nuclea.catalog.entrypoint.model.patch.PatchContext;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.usecase.component.ComponentPatch;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;

public final class ComponentMergePatch implements ComponentPatch {
    private static final String NAME_FIELD = "name";
    private static final String TYPE_FIELD = "type";
    private static final String INVALID_TYPES =
        "O corpo da alteração tem valores com tipo incorreto. Corrija o corpo e envie novamente.";

    private final JsonNode body;
    private final PatchContext context;

    public ComponentMergePatch(JsonNode body, PatchContext context) {
        this.body = body;
        this.context = context;
    }

    @Override
    public CatalogComponent applyTo(CatalogComponent current) {
        JsonNode merged = context.merge(ComponentResponse.fromDomain(current), body);
        context.requireUnchanged(merged, NAME_FIELD, current.name());
        context.requireKept(merged, TYPE_FIELD);
        ComponentRequest request = read(merged);
        context.requireValid(request);
        return request.toDomain();
    }

    private ComponentRequest read(JsonNode merged) {
        try {
            return context.mapper().treeToValue(merged, ComponentRequest.class);
        } catch (JacksonException error) {
            throw new IllegalArgumentException(INVALID_TYPES, error);
        }
    }
}
