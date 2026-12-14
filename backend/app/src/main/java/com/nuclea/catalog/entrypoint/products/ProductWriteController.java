package com.nuclea.catalog.entrypoint.products;

import com.nuclea.catalog.entrypoint.model.patch.JsonMergePatch;
import com.nuclea.catalog.entrypoint.model.patch.PatchContext;
import com.nuclea.catalog.entrypoint.model.products.ProductMergePatch;
import com.nuclea.catalog.entrypoint.model.products.ProductRequest;
import com.nuclea.catalog.entrypoint.model.products.ProductResponse;
import com.nuclea.catalog.usecase.product.CreateProduct;
import com.nuclea.catalog.usecase.product.UpdateProduct;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/products")
public class ProductWriteController {
    private static final String PRODUCTS_PATH = "/products/";

    private final CreateProduct createProduct;
    private final UpdateProduct updateProduct;
    private final PatchContext patchContext;

    public ProductWriteController(CreateProduct createProduct, UpdateProduct updateProduct, PatchContext patchContext) {
        this.createProduct = createProduct;
        this.updateProduct = updateProduct;
        this.patchContext = patchContext;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        ProductResponse body = ProductResponse.fromDomain(createProduct.execute(request.toDomain()));
        return ResponseEntity.created(URI.create(PRODUCTS_PATH + body.name())).body(body);
    }

    @PatchMapping(path = "/{name}", consumes = {JsonMergePatch.MEDIA_TYPE, MediaType.APPLICATION_JSON_VALUE})
    public ProductResponse update(@PathVariable String name, @RequestBody JsonNode body) {
        var patch = new ProductMergePatch(body, patchContext);
        return ProductResponse.fromDomain(updateProduct.execute(name, patch));
    }
}
