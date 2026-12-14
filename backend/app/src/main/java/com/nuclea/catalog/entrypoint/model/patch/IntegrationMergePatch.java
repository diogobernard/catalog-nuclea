package com.nuclea.catalog.entrypoint.model.patch;

import com.nuclea.catalog.entrypoint.model.integrations.IntegrationRequest;
import com.nuclea.catalog.entrypoint.model.integrations.IntegrationResponse;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.usecase.integration.IntegrationPatch;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

public final class IntegrationMergePatch implements IntegrationPatch {
    private static final String ID_FIELD = "id";
    private static final String PRODUCT_FIELD = "product";

    private final JsonMapper mapper;
    private final JsonNode body;

    public IntegrationMergePatch(JsonMapper mapper, JsonNode body) {
        this.mapper = mapper;
        this.body = body;
    }

    @Override
    public Integration applyTo(Integration current) {
        ObjectNode merged = MergePatchSupport.merge(mapper, IntegrationResponse.fromDomain(current), body);
        MergePatchSupport.requireUnchanged(merged, ID_FIELD, current.id());
        MergePatchSupport.requireUnchanged(merged, PRODUCT_FIELD, current.product());
        try {
            return mapper.treeToValue(merged, IntegrationRequest.class).toDomain().withId(current.id());
        } catch (JacksonException error) {
            throw new IllegalArgumentException(MergePatchSupport.MALFORMED_PATCH, error);
        }
    }
}
