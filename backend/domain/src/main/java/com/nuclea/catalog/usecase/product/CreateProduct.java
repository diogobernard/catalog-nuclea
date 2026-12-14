package com.nuclea.catalog.usecase.product;

import com.nuclea.catalog.model.product.Product;

public interface CreateProduct {
    Product execute(Product product);
}
