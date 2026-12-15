package com.nuclea.catalog.usecase.integration;

import com.nuclea.catalog.exception.UnknownComponentsException;
import com.nuclea.catalog.exception.UnknownProductException;
import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.gateway.FindSystemGateway;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.system.ProductSystem;
import java.util.List;

public final class IntegrationRules {
    private final FindProductGateway products;
    private final FindSystemGateway systems;
    private final FindComponentsGateway components;

    public IntegrationRules(FindProductGateway products, FindSystemGateway systems, FindComponentsGateway components) {
        this.products = products;
        this.systems = systems;
        this.components = components;
    }

    void require(Integration integration) {
        products.findByName(integration.product())
            .orElseThrow(() -> new UnknownProductException(integration.product()))
            .requireActive();
        systems.findByProduct(integration.product())
            .orElse(new ProductSystem(integration.product(), List.of()))
            .requireContains(integration.originId(), integration.destinationId());
        List<CatalogComponent> found = components.findByNames(List.of(integration.originId(), integration.destinationId()));
        var origin = named(found, integration.originId());
        var destination = named(found, integration.destinationId());
        integration.requireProtocolFor(origin, destination);
        integration.requirePermissionFor(origin, destination);
    }

    private static CatalogComponent named(List<CatalogComponent> found, String name) {
        return found.stream()
            .filter(component -> component.name().equals(name))
            .findFirst()
            .orElseThrow(() -> new UnknownComponentsException(List.of(name)));
    }
}
