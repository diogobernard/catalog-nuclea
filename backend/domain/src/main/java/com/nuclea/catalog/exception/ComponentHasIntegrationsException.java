package com.nuclea.catalog.exception;

import com.nuclea.catalog.model.component.IntegrationRef;
import java.util.List;

public class ComponentHasIntegrationsException extends RuntimeException {
    private final transient List<IntegrationRef> integrations;

    public ComponentHasIntegrationsException(String product, String component, List<IntegrationRef> integrations) {
        super("O componente " + component + " participa de " + integrations.size() + " integração(ões) do produto "
            + product + ". Exclua essas integrações antes de retirá-lo do sistema.");
        this.integrations = List.copyOf(integrations);
    }

    public List<IntegrationRef> integrations() {
        return integrations;
    }
}
