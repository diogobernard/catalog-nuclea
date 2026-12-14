package com.nuclea.catalog.usecase.integration;

import com.nuclea.catalog.exception.IntegrationNotFoundException;
import com.nuclea.catalog.exception.ProductNotFoundException;
import com.nuclea.catalog.gateway.DeleteIntegrationGateway;
import com.nuclea.catalog.gateway.FindIntegrationsGateway;
import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.model.integration.Integration;

public final class DeleteIntegrationUseCase implements DeleteIntegration {
    private final FindIntegrationsGateway finder;
    private final FindProductGateway products;
    private final DeleteIntegrationGateway integrations;

    public DeleteIntegrationUseCase(
            FindIntegrationsGateway finder, FindProductGateway products, DeleteIntegrationGateway integrations) {
        this.finder = finder;
        this.products = products;
        this.integrations = integrations;
    }

    @Override
    public void execute(String id) {
        Integration integration = finder.findById(id).orElseThrow(() -> new IntegrationNotFoundException(id));
        products.findByName(integration.product())
            .orElseThrow(() -> new ProductNotFoundException(integration.product()))
            .requireActive();
        integrations.delete(id);
    }
}
