package com.nuclea.catalog.gateway;

import com.nuclea.catalog.model.product.Product;

public interface SaveProductGateway {
    Product insert(Product product);

    void update(Product previous, Product updated);
}
