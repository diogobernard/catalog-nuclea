package com.nuclea.catalog.usecase.product;

import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.model.product.Product;
import java.util.List;

public final class ListProductsUseCase implements ListProducts {
    private final FindProductGateway products;

    public ListProductsUseCase(FindProductGateway products) {
        this.products = products;
    }

    @Override
    public List<Product> execute(boolean includeInactive) {
        return products.list(includeInactive);
    }
}
