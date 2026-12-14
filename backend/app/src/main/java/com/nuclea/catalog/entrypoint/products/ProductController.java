package com.nuclea.catalog.entrypoint.products;

import com.nuclea.catalog.entrypoint.model.patch.JsonMergePatch;
import com.nuclea.catalog.entrypoint.model.patch.PatchContext;
import com.nuclea.catalog.entrypoint.model.products.ProductMergePatch;
import com.nuclea.catalog.entrypoint.model.products.ProductRequest;
import com.nuclea.catalog.entrypoint.model.products.ProductResponse;
import com.nuclea.catalog.exception.ProductNotFoundException;
import com.nuclea.catalog.usecase.product.CreateProduct;
import com.nuclea.catalog.usecase.product.FindProduct;
import com.nuclea.catalog.usecase.product.ListProducts;
import com.nuclea.catalog.usecase.product.UpdateProduct;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/products")
public class ProductController {
    private static final String PRODUCTS_PATH = "/products/";

    private final CreateProduct createProduct;
    private final ListProducts listProducts;
    private final FindProduct findProduct;
    private final UpdateProduct updateProduct;
    private final PatchContext patchContext;

    public ProductController(
            CreateProduct createProduct,
            ListProducts listProducts,
            FindProduct findProduct,
            UpdateProduct updateProduct,
            PatchContext patchContext) {
        this.createProduct = createProduct;
        this.listProducts = listProducts;
        this.findProduct = findProduct;
        this.updateProduct = updateProduct;
        this.patchContext = patchContext;
    }

    @GetMapping
    public List<ProductResponse> list(
            @RequestParam(name = "include_inactive", defaultValue = "false") boolean includeInactive) {
        return listProducts.execute(includeInactive).stream().map(ProductResponse::fromDomain).toList();
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        ProductResponse body = ProductResponse.fromDomain(createProduct.execute(request.toDomain()));
        return ResponseEntity.created(URI.create(PRODUCTS_PATH + body.name())).body(body);
    }

    @GetMapping("/{name}")
    public ProductResponse find(@PathVariable String name) {
        return findProduct.execute(name)
            .map(ProductResponse::fromDomain)
            .orElseThrow(() -> new ProductNotFoundException(name));
    }

    @PatchMapping(path = "/{name}", consumes = {JsonMergePatch.MEDIA_TYPE, MediaType.APPLICATION_JSON_VALUE})
    public ProductResponse update(@PathVariable String name, @RequestBody JsonNode body) {
        var patch = new ProductMergePatch(body, patchContext);
        return ProductResponse.fromDomain(updateProduct.execute(name, patch));
    }
}
