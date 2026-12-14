package com.nuclea.catalog.entrypoint.model.patch;

import com.nuclea.catalog.entrypoint.model.systems.SystemRequest;
import com.nuclea.catalog.entrypoint.model.systems.SystemResponse;
import com.nuclea.catalog.model.system.ProductSystem;
import com.nuclea.catalog.usecase.system.SystemPatch;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

public final class SystemMergePatch implements SystemPatch {
    private static final String PRODUCT_FIELD = "product";

    private final JsonMapper mapper;
    private final JsonNode body;

    public SystemMergePatch(JsonMapper mapper, JsonNode body) {
        this.mapper = mapper;
        this.body = body;
    }

    @Override
    public ProductSystem applyTo(ProductSystem current) {
        ObjectNode merged = MergePatchSupport.merge(mapper, SystemResponse.fromDomain(current), body);
        MergePatchSupport.requireUnchanged(merged, PRODUCT_FIELD, current.product());
        try {
            return mapper.treeToValue(merged, SystemRequest.class).toDomain();
        } catch (JacksonException error) {
            throw new IllegalArgumentException(MergePatchSupport.MALFORMED_PATCH, error);
        }
    }
}
