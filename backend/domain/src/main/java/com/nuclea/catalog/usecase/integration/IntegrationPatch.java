package com.nuclea.catalog.usecase.integration;

import com.nuclea.catalog.model.integration.Integration;

public interface IntegrationPatch {
    Integration applyTo(Integration current);
}
