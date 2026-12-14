package com.nuclea.catalog.usecase.product;

import com.nuclea.catalog.model.product.Product;
import java.util.Optional;

public interface FindProduct {
    Optional<Product> execute(String name);
}
