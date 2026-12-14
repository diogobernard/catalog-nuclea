package com.nuclea.catalog.model.graph;

import com.nuclea.catalog.model.product.Product;
import java.util.List;

public record ProductGraph(Product product, List<GraphNode> nodes, List<GraphEdge> edges) {
    public ProductGraph {
        nodes = List.copyOf(nodes);
        edges = List.copyOf(edges);
    }
}
