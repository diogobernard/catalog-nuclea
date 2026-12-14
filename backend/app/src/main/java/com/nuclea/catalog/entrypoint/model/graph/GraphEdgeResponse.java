package com.nuclea.catalog.entrypoint.model.graph;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nuclea.catalog.model.graph.GraphEdge;
import com.nuclea.catalog.model.integration.Permission;

public record GraphEdgeResponse(
        String id,
        @JsonProperty("origin_id") String originId,
        @JsonProperty("destination_id") String destinationId,
        String mode,
        String protocol,
        String permission,
        String description) {

    public static GraphEdgeResponse fromDomain(GraphEdge edge) {
        Permission permission = edge.permission();
        return new GraphEdgeResponse(
            edge.id(),
            edge.originId(),
            edge.destinationId(),
            edge.mode().value(),
            edge.protocol(),
            permission == null ? null : permission.value(),
            edge.description());
    }
}
