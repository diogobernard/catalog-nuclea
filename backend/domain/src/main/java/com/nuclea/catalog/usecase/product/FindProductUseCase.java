package com.nuclea.catalog.usecase.product;

import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.model.product.Product;
import java.util.Optional;

public final class FindProductUseCase implements FindProduct {
    private final FindProductGateway products;

    public FindProductUseCase(FindProductGateway products) {
        this.products = products;
    }

    @Override
    public Optional<Product> execute(String name) {
        return products.findByName(name);
    }
}
