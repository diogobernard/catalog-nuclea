package com.nuclea.catalog.gateway.mongo;

import com.nuclea.catalog.model.system.ProductSystem;
import java.util.List;
import java.util.Objects;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.query.Update;

@Document("systems")
record SystemDocument(@Id ObjectId id, String product, List<SystemItemDocument> components) {
    private static final String COMPONENTS_FIELD = "components";

    static SystemDocument fromDomain(ProductSystem system) {
        return new SystemDocument(new ObjectId(), system.product(), itemsOf(system));
    }

    ProductSystem toDomain() {
        List<SystemItemDocument> items = Objects.requireNonNullElse(components, List.of());
        return new ProductSystem(product, items.stream().map(SystemItemDocument::toDomain).toList());
    }

    static Update changes(ProductSystem previous, ProductSystem updated) {
        Update update = new Update();
        if (previous.components().equals(updated.components())) {
            return update;
        }
        List<SystemItemDocument> items = itemsOf(updated);
        return items == null ? update.unset(COMPONENTS_FIELD) : update.set(COMPONENTS_FIELD, items);
    }

    private static List<SystemItemDocument> itemsOf(ProductSystem system) {
        List<SystemItemDocument> items = system.components().stream().map(SystemItemDocument::fromDomain).toList();
        return items.isEmpty() ? null : items;
    }
}
