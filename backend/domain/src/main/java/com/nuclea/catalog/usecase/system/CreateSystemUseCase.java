package com.nuclea.catalog.usecase.system;

import com.nuclea.catalog.exception.UnknownProductException;
import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.gateway.SaveSystemGateway;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.system.ProductSystem;
import java.util.List;

public final class CreateSystemUseCase implements CreateSystem {
    private final FindProductGateway products;
    private final FindComponentsGateway components;
    private final SaveSystemGateway systems;

    public CreateSystemUseCase(
            FindProductGateway products, FindComponentsGateway components, SaveSystemGateway systems) {
        this.products = products;
        this.components = components;
        this.systems = systems;
    }

    @Override
    public ProductSystem execute(ProductSystem system) {
        products.findByName(system.product())
            .orElseThrow(() -> new UnknownProductException(system.product()))
            .requireActive();
        List<CatalogComponent> found = components.findByNames(system.componentNames());
        system.requireConsistentWith(found);
        return systems.insert(system.withoutObsoleteChoices(found));
    }
}
