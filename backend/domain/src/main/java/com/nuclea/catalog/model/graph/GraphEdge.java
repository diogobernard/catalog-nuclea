package com.nuclea.catalog.model.graph;

import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.integration.IntegrationMode;
import com.nuclea.catalog.model.integration.Permission;

public record GraphEdge(
        String id,
        String originId,
        String destinationId,
        IntegrationMode mode,
        String protocol,
        Permission permission,
        String description) {

    public static GraphEdge of(Integration integration) {
        return new GraphEdge(
            integration.id(),
            integration.originId(),
            integration.destinationId(),
            integration.mode(),
            integration.protocol(),
            integration.permission(),
            integration.description());
    }
}
