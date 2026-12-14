package com.nuclea.catalog.usecase.integration;

import com.nuclea.catalog.model.integration.Integration;

public interface UpdateIntegration {
    Integration execute(String id, IntegrationPatch patch);
}
