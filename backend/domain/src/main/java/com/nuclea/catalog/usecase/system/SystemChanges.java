package com.nuclea.catalog.usecase.system;

import com.nuclea.catalog.exception.ComponentHasIntegrationsException;
import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.gateway.FindIntegrationsGateway;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.IntegrationRef;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.system.ProductSystem;
import java.util.List;

final class SystemChanges {
    private final FindComponentsGateway components;
    private final FindIntegrationsGateway integrations;

    SystemChanges(FindComponentsGateway components, FindIntegrationsGateway integrations) {
        this.components = components;
        this.integrations = integrations;
    }

    ProductSystem validate(ProductSystem current, ProductSystem requested) {
        List<CatalogComponent> found = components.findByNames(requested.componentNames());
        requested.requireStructureWith(found);
        requireRemovalsAllowed(current, requested);
        requested.requireChoicesWith(found);
        return requested.withoutObsoleteChoices(found);
    }

    private void requireRemovalsAllowed(ProductSystem current, ProductSystem requested) {
        for (String removed : requested.removedComponents(current)) {
            List<IntegrationRef> refs = integrations.findByProductAndComponent(current.product(), removed).stream()
                .map(SystemChanges::toRef)
                .toList();
            if (!refs.isEmpty()) {
                throw new ComponentHasIntegrationsException(current.product(), removed, refs);
            }
        }
    }

    private static IntegrationRef toRef(Integration integration) {
        return new IntegrationRef(
            integration.id(), integration.product(), integration.originId(), integration.destinationId());
    }
}
