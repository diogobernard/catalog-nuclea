package com.nuclea.catalog.usecase.system;

import com.nuclea.catalog.exception.ProductNotFoundException;
import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.gateway.FindSystemGateway;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.system.ProductSystem;
import java.util.List;
import java.util.Optional;

public final class FindSystemUseCase implements FindSystem {
    private final FindProductGateway products;
    private final FindSystemGateway systems;
    private final FindComponentsGateway components;

    public FindSystemUseCase(
            FindProductGateway products, FindSystemGateway systems, FindComponentsGateway components) {
        this.products = products;
        this.systems = systems;
        this.components = components;
    }

    @Override
    public Optional<SystemView> execute(String product) {
        if (products.findByName(product).isEmpty()) {
            throw new ProductNotFoundException(product);
        }
        return systems.findByProduct(product).map(this::toView);
    }

    private SystemView toView(ProductSystem system) {
        List<CatalogComponent> found = components.findByNames(system.componentNames());
        ProductSystem current = system.withoutObsoleteChoices(found);
        return new SystemView(current, current.pendingChoices(found));
    }
}
