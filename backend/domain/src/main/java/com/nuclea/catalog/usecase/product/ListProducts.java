package com.nuclea.catalog.usecase.product;

import com.nuclea.catalog.model.product.Product;
import java.util.List;

public interface ListProducts {
    List<Product> execute(boolean includeInactive);
}
