package com.nuclea.catalog.model.graph;

import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.product.Product;
import com.nuclea.catalog.model.system.ProductSystem;
import java.util.Comparator;
import java.util.List;

public final class ProductGraphAssembler {
    private ProductGraphAssembler() {
    }

    public static ProductGraph assemble(
            Product product, ProductSystem system, List<CatalogComponent> components, List<Integration> integrations) {
        return new ProductGraph(product, nodes(system, components), edges(integrations));
    }

    private static List<GraphNode> nodes(ProductSystem system, List<CatalogComponent> components) {
        return components.stream()
            .flatMap(component -> system.find(component.name()).map(item -> GraphNode.of(component, item)).stream())
            .sorted(Comparator.comparing(GraphNode::name))
            .toList();
    }

    private static List<GraphEdge> edges(List<Integration> integrations) {
        return integrations.stream()
            .map(GraphEdge::of)
            .sorted(Comparator.comparing(GraphEdge::originId).thenComparing(GraphEdge::destinationId))
            .toList();
    }
}
