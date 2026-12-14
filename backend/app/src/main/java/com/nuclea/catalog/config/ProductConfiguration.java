package com.nuclea.catalog.config;

import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.gateway.SaveProductGateway;
import com.nuclea.catalog.usecase.product.CreateProduct;
import com.nuclea.catalog.usecase.product.CreateProductUseCase;
import com.nuclea.catalog.usecase.product.FindProduct;
import com.nuclea.catalog.usecase.product.FindProductUseCase;
import com.nuclea.catalog.usecase.product.ListProducts;
import com.nuclea.catalog.usecase.product.ListProductsUseCase;
import com.nuclea.catalog.usecase.product.UpdateProduct;
import com.nuclea.catalog.usecase.product.UpdateProductUseCase;
import com.nuclea.catalog.usecase.validations.ControlledValueResolver;
import com.nuclea.catalog.usecase.validations.SynonymRecorder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class ProductConfiguration {
    @Bean
    CreateProduct createProduct(
            FindProductGateway finder,
            SaveProductGateway saver,
            ControlledValueResolver resolver,
            SynonymRecorder synonyms) {
        return new CreateProductUseCase(finder, saver, resolver, synonyms);
    }

    @Bean
    UpdateProduct updateProduct(
            FindProductGateway finder,
            SaveProductGateway saver,
            ControlledValueResolver resolver,
            SynonymRecorder synonyms) {
        return new UpdateProductUseCase(finder, saver, resolver, synonyms);
    }

    @Bean
    FindProduct findProduct(FindProductGateway products) {
        return new FindProductUseCase(products);
    }

    @Bean
    ListProducts listProducts(FindProductGateway products) {
        return new ListProductsUseCase(products);
    }
}
