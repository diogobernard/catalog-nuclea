package com.nuclea.catalog.usecase.system;

import com.nuclea.catalog.exception.ProductNotFoundException;
import com.nuclea.catalog.exception.SystemNotFoundException;
import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.gateway.FindSystemGateway;
import com.nuclea.catalog.model.product.Product;
import com.nuclea.catalog.model.system.ProductSystem;

final class SystemLoader {
    private final FindProductGateway products;
    private final FindSystemGateway systems;

    SystemLoader(FindProductGateway products, FindSystemGateway systems) {
        this.products = products;
        this.systems = systems;
    }

    Product requireProduct(String name) {
        return products.findByName(name).orElseThrow(() -> new ProductNotFoundException(name));
    }

    ProductSystem requireSystem(String product) {
        return systems.findByProduct(product).orElseThrow(() -> new SystemNotFoundException(product));
    }
}
