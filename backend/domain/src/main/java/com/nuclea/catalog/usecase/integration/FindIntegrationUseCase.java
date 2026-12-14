package com.nuclea.catalog.usecase.integration;

import com.nuclea.catalog.gateway.FindIntegrationsGateway;
import com.nuclea.catalog.model.integration.Integration;
import java.util.Optional;

public final class FindIntegrationUseCase implements FindIntegration {
    private final FindIntegrationsGateway integrations;

    public FindIntegrationUseCase(FindIntegrationsGateway integrations) {
        this.integrations = integrations;
    }

    @Override
    public Optional<Integration> execute(String id) {
        return integrations.findById(id);
    }
}
