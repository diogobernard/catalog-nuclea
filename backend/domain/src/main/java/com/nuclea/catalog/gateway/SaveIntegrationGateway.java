package com.nuclea.catalog.gateway;

import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.integration.IntegrationKey;

public interface SaveIntegrationGateway {
    boolean exists(IntegrationKey key);

    Integration insert(Integration integration);

    void update(Integration previous, Integration updated);
}
