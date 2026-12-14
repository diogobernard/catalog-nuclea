package com.nuclea.catalog.entrypoint.model.integrations;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.integration.Permission;

public record IntegrationResponse(
        String id,
        String product,
        @JsonProperty("origin_id") String originId,
        @JsonProperty("destination_id") String destinationId,
        String mode,
        String protocol,
        String permission,
        String description) {

    public static IntegrationResponse fromDomain(Integration integration) {
        Permission permission = integration.permission();
        return new IntegrationResponse(
            integration.id(),
            integration.product(),
            integration.originId(),
            integration.destinationId(),
            integration.mode().value(),
            integration.protocol(),
            permission == null ? null : permission.value(),
            integration.description());
    }
}
