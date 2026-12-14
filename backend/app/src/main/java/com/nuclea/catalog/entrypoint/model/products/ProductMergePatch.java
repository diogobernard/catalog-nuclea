package com.nuclea.catalog.entrypoint.model.products;

import com.nuclea.catalog.entrypoint.model.patch.PatchContext;
import com.nuclea.catalog.model.product.Product;
import com.nuclea.catalog.usecase.product.ProductPatch;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;

public final class ProductMergePatch implements ProductPatch {
    private static final String NAME_FIELD = "name";
    private static final String ACTIVE_FIELD = "active";
    private static final String INVALID_TYPES =
        "O corpo da alteração tem valores com tipo incorreto. Corrija o corpo e envie novamente.";

    private final JsonNode body;
    private final PatchContext context;

    public ProductMergePatch(JsonNode body, PatchContext context) {
        this.body = body;
        this.context = context;
    }

    @Override
    public Product applyTo(Product current) {
        JsonNode merged = context.merge(ProductResponse.fromDomain(current), body);
        context.requireUnchanged(merged, NAME_FIELD, current.name());
        context.requireKept(merged, ACTIVE_FIELD);
        ProductRequest request = read(merged);
        context.requireValid(request);
        return request.toDomain();
    }

    private ProductRequest read(JsonNode merged) {
        try {
            return context.mapper().treeToValue(merged, ProductRequest.class);
        } catch (JacksonException error) {
            throw new IllegalArgumentException(INVALID_TYPES, error);
        }
    }
}
