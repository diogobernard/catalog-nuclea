package com.nuclea.catalog.entrypoint.products;

import com.nuclea.catalog.entrypoint.model.products.ProductResponse;
import com.nuclea.catalog.exception.ProductNotFoundException;
import com.nuclea.catalog.usecase.product.FindProduct;
import com.nuclea.catalog.usecase.product.ListProducts;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ListProducts listProducts;
    private final FindProduct findProduct;

    public ProductController(ListProducts listProducts, FindProduct findProduct) {
        this.listProducts = listProducts;
        this.findProduct = findProduct;
    }

    @GetMapping
    public List<ProductResponse> list(
            @RequestParam(name = "include_inactive", defaultValue = "false") boolean includeInactive) {
        return listProducts.execute(includeInactive).stream().map(ProductResponse::fromDomain).toList();
    }

    @GetMapping("/{name}")
    public ProductResponse find(@PathVariable String name) {
        return findProduct.execute(name)
            .map(ProductResponse::fromDomain)
            .orElseThrow(() -> new ProductNotFoundException(name));
    }

}
