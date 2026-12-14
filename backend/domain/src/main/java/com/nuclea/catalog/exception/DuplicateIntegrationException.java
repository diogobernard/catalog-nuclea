package com.nuclea.catalog.exception;

import com.nuclea.catalog.model.integration.IntegrationKey;

public class DuplicateIntegrationException extends RuntimeException {
    public DuplicateIntegrationException(IntegrationKey key) {
        this(key, null);
    }

    public DuplicateIntegrationException(IntegrationKey key, Throwable cause) {
        super("Já existe uma integração de " + key.originId() + " para " + key.destinationId() + " no produto "
            + key.product() + ". Edite a integração existente em vez de criar outra.", cause);
    }
}
