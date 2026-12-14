package com.nuclea.catalog.entrypoint.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nuclea.catalog.model.component.IntegrationRef;

public record IntegrationRefResponse(
        String id,
        String product,
        @JsonProperty("origin_id") String originId,
        @JsonProperty("destination_id") String destinationId) {

    public static IntegrationRefResponse fromDomain(IntegrationRef integration) {
        return new IntegrationRefResponse(
            integration.id(),
            integration.product(),
            integration.originId(),
            integration.destinationId());
    }
}
