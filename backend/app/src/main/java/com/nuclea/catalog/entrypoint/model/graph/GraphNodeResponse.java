package com.nuclea.catalog.entrypoint.model.graph;

import com.nuclea.catalog.entrypoint.model.TechnologyVersionResponse;
import com.nuclea.catalog.model.component.ComponentKind;
import com.nuclea.catalog.model.graph.GraphNode;
import java.util.List;

public record GraphNodeResponse(
        String name,
        String type,
        String kind,
        String description,
        String version,
        List<TechnologyVersionResponse> technologies) {

    public static GraphNodeResponse fromDomain(GraphNode node) {
        ComponentKind kind = node.kind();
        return new GraphNodeResponse(
            node.name(),
            node.type().value(),
            kind == null ? null : kind.value(),
            node.description(),
            node.version(),
            node.technologies().stream().map(TechnologyVersionResponse::fromDomain).toList());
    }
}
