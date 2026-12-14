package com.nuclea.catalog.gateway.mongo;

import com.nuclea.catalog.model.product.Product;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.query.Update;

@Document("products")
record ProductDocument(
        @Id String name,
        String label,
        String segmentation,
        @Field("sub_segmentation") String subSegmentation,
        Boolean active) {

    static ProductDocument fromDomain(Product product) {
        return new ProductDocument(
            product.name(), product.label(), product.segmentation(), product.subSegmentation(), product.active());
    }

    Product toDomain() {
        return new Product(name, label, segmentation, subSegmentation, active == null || active);
    }

    static Update changes(Product previous, Product updated) {
        ProductDocument before = fromDomain(previous);
        ProductDocument after = fromDomain(updated);
        return new DocumentChanges()
            .diff("label", before.label, after.label)
            .diff("segmentation", before.segmentation, after.segmentation)
            .diff("sub_segmentation", before.subSegmentation, after.subSegmentation)
            .diff("active", before.active, after.active)
            .update();
    }
}
