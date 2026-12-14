package com.nuclea.catalog.usecase.graph;

import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.gateway.FindIntegrationsGateway;
import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.gateway.FindSystemGateway;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.graph.ProductGraph;
import com.nuclea.catalog.model.graph.ProductGraphAssembler;
import com.nuclea.catalog.model.product.Product;
import com.nuclea.catalog.model.system.ProductSystem;
import java.util.List;
import java.util.Optional;

public final class FindProductGraphUseCase implements FindProductGraph {
    private final FindProductGateway products;
    private final FindSystemGateway systems;
    private final FindComponentsGateway components;
    private final FindIntegrationsGateway integrations;

    public FindProductGraphUseCase(
            FindProductGateway products,
            FindSystemGateway systems,
            FindComponentsGateway components,
            FindIntegrationsGateway integrations) {
        this.products = products;
        this.systems = systems;
        this.components = components;
        this.integrations = integrations;
    }

    @Override
    public Optional<ProductGraph> execute(String name) {
        return products.findByName(name).map(this::graphOf);
    }

    private ProductGraph graphOf(Product product) {
        ProductSystem system = systems.findByProduct(product.name()).orElse(new ProductSystem(product.name(), List.of()));
        List<CatalogComponent> found = components.findByNames(system.componentNames());
        return ProductGraphAssembler.assemble(product, system, found, integrations.findByProduct(product.name()));
    }
}
