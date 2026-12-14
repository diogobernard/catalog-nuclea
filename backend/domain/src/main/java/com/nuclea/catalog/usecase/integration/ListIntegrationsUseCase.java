package com.nuclea.catalog.usecase.integration;

import com.nuclea.catalog.exception.ProductNotFoundException;
import com.nuclea.catalog.gateway.FindIntegrationsGateway;
import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.model.integration.Integration;
import java.util.List;

public final class ListIntegrationsUseCase implements ListIntegrations {
    private final FindProductGateway products;
    private final FindIntegrationsGateway integrations;

    public ListIntegrationsUseCase(FindProductGateway products, FindIntegrationsGateway integrations) {
        this.products = products;
        this.integrations = integrations;
    }

    @Override
    public List<Integration> execute(String product) {
        if (products.findByName(product).isEmpty()) {
            throw new ProductNotFoundException(product);
        }
        return integrations.findByProduct(product);
    }
}
