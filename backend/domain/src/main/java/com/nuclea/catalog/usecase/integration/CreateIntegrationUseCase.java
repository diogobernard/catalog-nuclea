package com.nuclea.catalog.usecase.integration;

import com.nuclea.catalog.exception.DuplicateIntegrationException;
import com.nuclea.catalog.gateway.SaveIntegrationGateway;
import com.nuclea.catalog.model.integration.Integration;

public final class CreateIntegrationUseCase implements CreateIntegration {
    private final IntegrationChecks checks;
    private final SaveIntegrationGateway integrations;

    public CreateIntegrationUseCase(IntegrationChecks checks, SaveIntegrationGateway integrations) {
        this.checks = checks;
        this.integrations = integrations;
    }

    @Override
    public Integration execute(Integration integration) {
        PreparedIntegration prepared = checks.prepare(integration);
        if (integrations.exists(prepared.integration().key())) {
            throw new DuplicateIntegrationException(prepared.integration().key());
        }
        Integration saved = integrations.insert(prepared.integration());
        checks.registerSynonyms(prepared.resolution());
        return saved;
    }
}
