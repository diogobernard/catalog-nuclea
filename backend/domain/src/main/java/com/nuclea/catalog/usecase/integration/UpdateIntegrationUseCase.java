package com.nuclea.catalog.usecase.integration;

import com.nuclea.catalog.exception.DuplicateIntegrationException;
import com.nuclea.catalog.exception.IntegrationNotFoundException;
import com.nuclea.catalog.gateway.FindIntegrationsGateway;
import com.nuclea.catalog.gateway.SaveIntegrationGateway;
import com.nuclea.catalog.model.integration.Integration;

public final class UpdateIntegrationUseCase implements UpdateIntegration {
    private final FindIntegrationsGateway finder;
    private final IntegrationChecks checks;
    private final SaveIntegrationGateway integrations;

    public UpdateIntegrationUseCase(
            FindIntegrationsGateway finder, IntegrationChecks checks, SaveIntegrationGateway integrations) {
        this.finder = finder;
        this.checks = checks;
        this.integrations = integrations;
    }

    @Override
    public Integration execute(String id, IntegrationPatch patch) {
        Integration current = finder.findById(id).orElseThrow(() -> new IntegrationNotFoundException(id));
        Integration requested = patch.applyTo(current);
        if (requested.equals(current)) {
            return current;
        }
        PreparedIntegration prepared = checks.prepare(requested);
        Integration updated = prepared.integration().withId(id);
        if (updated.equals(current)) {
            return current;
        }
        requireNotRepeated(current, updated);
        integrations.update(current, updated);
        checks.registerSynonyms(prepared.resolution());
        return updated;
    }

    private void requireNotRepeated(Integration current, Integration updated) {
        if (!updated.key().equals(current.key()) && integrations.exists(updated.key())) {
            throw new DuplicateIntegrationException(updated.key());
        }
    }
}
