package com.nuclea.catalog.usecase.system;

import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.gateway.FindIntegrationsGateway;
import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.gateway.FindSystemGateway;
import com.nuclea.catalog.gateway.SaveSystemGateway;
import com.nuclea.catalog.model.system.ProductSystem;
import java.util.List;

public final class UpdateSystemUseCase implements UpdateSystem {
    private final SystemLoader loader;
    private final SystemChanges changes;
    private final SaveSystemGateway systems;

    public UpdateSystemUseCase(
            FindProductGateway products,
            FindSystemGateway current,
            FindComponentsGateway components,
            FindIntegrationsGateway integrations,
            SaveSystemGateway systems) {
        this.loader = new SystemLoader(products, current);
        this.changes = new SystemChanges(components, integrations);
        this.systems = systems;
    }

    @Override
    public SystemView execute(String product, SystemPatch patch) {
        loader.requireProduct(product).requireActive();
        ProductSystem current = loader.requireSystem(product);
        ProductSystem updated = changes.validate(current, patch.applyTo(current));
        if (!updated.equals(current)) {
            systems.update(current, updated);
        }
        return new SystemView(updated, List.of());
    }
}
