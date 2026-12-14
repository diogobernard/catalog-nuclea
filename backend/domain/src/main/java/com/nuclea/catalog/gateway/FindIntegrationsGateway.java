package com.nuclea.catalog.gateway;

import com.nuclea.catalog.model.integration.Integration;
import java.util.List;
import java.util.Optional;

public interface FindIntegrationsGateway {
    Optional<Integration> findById(String id);

    List<Integration> findByProduct(String product);

    List<Integration> findByProductAndComponent(String product, String component);
}
