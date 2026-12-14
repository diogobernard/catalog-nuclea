package com.nuclea.catalog.usecase.product;

import com.nuclea.catalog.exception.ProductNotFoundException;
import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.gateway.SaveProductGateway;
import com.nuclea.catalog.model.dictionary.Resolution;
import com.nuclea.catalog.model.product.Product;
import com.nuclea.catalog.usecase.validations.ControlledValueResolver;
import com.nuclea.catalog.usecase.validations.SynonymRecorder;

public final class UpdateProductUseCase implements UpdateProduct {
    private final FindProductGateway finder;
    private final SaveProductGateway saver;
    private final ControlledValueResolver resolver;
    private final SynonymRecorder synonyms;

    public UpdateProductUseCase(
            FindProductGateway finder,
            SaveProductGateway saver,
            ControlledValueResolver resolver,
            SynonymRecorder synonyms) {
        this.finder = finder;
        this.saver = saver;
        this.resolver = resolver;
        this.synonyms = synonyms;
    }

    @Override
    public Product execute(String name, ProductPatch patch) {
        Product current = finder.findByName(name).orElseThrow(() -> new ProductNotFoundException(name));
        Product patched = patch.applyTo(current);
        Resolution resolution = resolver.resolve(patched.controlledValues());
        Product updated = patched.withResolvedValues(resolution);
        if (updated.equals(current)) {
            return current;
        }
        saver.update(current, updated);
        synonyms.record(resolution.synonyms());
        return updated;
    }
}
