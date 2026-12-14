package com.nuclea.catalog.gateway;

import com.nuclea.catalog.model.product.Product;
import java.util.List;
import java.util.Optional;

public interface FindProductGateway {
    Optional<Product> findByName(String name);

    List<Product> list(boolean includeInactive);
}
