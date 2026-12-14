package com.nuclea.catalog.usecase.product;

import com.nuclea.catalog.model.product.Product;

public interface UpdateProduct {
    Product execute(String name, ProductPatch patch);
}
