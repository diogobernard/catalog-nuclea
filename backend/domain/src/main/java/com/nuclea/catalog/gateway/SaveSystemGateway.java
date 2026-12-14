package com.nuclea.catalog.gateway;

import com.nuclea.catalog.model.system.ProductSystem;

public interface SaveSystemGateway {
    ProductSystem insert(ProductSystem system);

    void update(ProductSystem previous, ProductSystem updated);
}
