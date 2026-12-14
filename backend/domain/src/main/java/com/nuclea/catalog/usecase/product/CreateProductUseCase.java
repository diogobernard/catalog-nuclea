package com.nuclea.catalog.usecase.product;

import com.nuclea.catalog.exception.ProductNameInUseException;
import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.gateway.SaveProductGateway;
import com.nuclea.catalog.model.dictionary.Resolution;
import com.nuclea.catalog.model.product.Product;
import com.nuclea.catalog.usecase.validations.ControlledValueResolver;
import com.nuclea.catalog.usecase.validations.SynonymRecorder;

public final class CreateProductUseCase implements CreateProduct {
    private final FindProductGateway finder;
    private final SaveProductGateway saver;
    private final ControlledValueResolver resolver;
    private final SynonymRecorder synonyms;

    public CreateProductUseCase(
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
    public Product execute(Product product) {
        if (finder.findByName(product.name()).isPresent()) {
            throw new ProductNameInUseException(product.name());
        }
        Resolution resolution = resolver.resolve(product.controlledValues());
        Product saved = saver.insert(product.withResolvedValues(resolution));
        synonyms.record(resolution.synonyms());
        return saved;
    }
}
