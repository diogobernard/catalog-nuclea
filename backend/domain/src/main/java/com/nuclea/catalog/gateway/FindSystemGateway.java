package com.nuclea.catalog.gateway;

import com.nuclea.catalog.model.system.ProductSystem;
import java.util.List;
import java.util.Optional;

public interface FindSystemGateway {
    Optional<ProductSystem> findByProduct(String product);

    List<ProductSystem> findByComponent(String component);
}
