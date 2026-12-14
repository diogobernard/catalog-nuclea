package com.nuclea.catalog.gateway.mongo;

import com.nuclea.catalog.model.component.ProductRef;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("products")
record ProductRefDocument(@Id String name, String label, boolean active) {
    ProductRef toDomain() {
        return new ProductRef(name, label, active);
    }
}
