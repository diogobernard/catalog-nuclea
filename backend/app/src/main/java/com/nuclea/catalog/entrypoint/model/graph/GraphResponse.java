package com.nuclea.catalog.entrypoint.model.graph;

import com.nuclea.catalog.model.graph.ProductGraph;
import java.util.List;

public record GraphResponse(GraphProductResponse product, List<GraphNodeResponse> nodes, List<GraphEdgeResponse> edges) {
    public static GraphResponse fromDomain(ProductGraph graph) {
        return new GraphResponse(
            GraphProductResponse.fromDomain(graph.product()),
            graph.nodes().stream().map(GraphNodeResponse::fromDomain).toList(),
            graph.edges().stream().map(GraphEdgeResponse::fromDomain).toList());
    }
}
