package com.nuclea.catalog.gateway.mongo;

import java.util.Arrays;
import java.util.List;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.MongoOperations;

final class CatalogDocuments {
    private CatalogDocuments() {
    }

    static Document fixed(String name, String version) {
        return new Document("name", name).append("version", version);
    }

    static Document variable(String name, String... versions) {
        return new Document("name", name).append("available_versions", Arrays.asList(versions));
    }

    static void application(MongoOperations mongo, String name, Document... stack) {
        Document info = new Document("language", new Document("name", "java").append("version", "8"))
            .append("stack", List.of(stack));
        mongo.insert(new Document("_id", name).append("type", "application").append("info", info), "components");
    }

    static void database(MongoOperations mongo, String name, String technology, String version) {
        Document info = new Document("technology", technology).append("kind", "relational").append("version", version);
        mongo.insert(new Document("_id", name).append("type", "database").append("info", info), "components");
    }

    static void product(MongoOperations mongo, String name, boolean active) {
        mongo.insert(new Document("_id", name).append("label", "Produto " + name).append("active", active), "products");
    }

    static Document choice(String name, String version) {
        return new Document("name", name).append("version", version);
    }

    static Document item(String component, String version, Document... choices) {
        Document item = new Document("component", component);
        if (version != null) {
            item.append("version", version);
        }
        if (choices.length > 0) {
            item.append("stack", List.of(choices));
        }
        return item;
    }

    static void system(MongoOperations mongo, String product, Document... items) {
        mongo.insert(new Document("product", product).append("components", List.of(items)), "systems");
    }

    static String integration(MongoOperations mongo, String product, String origin, String destination) {
        Document document = new Document("_id", new ObjectId())
            .append("product", product)
            .append("origin_id", origin)
            .append("destination_id", destination)
            .append("mode", "sync")
            .append("protocol", "jdbc");
        mongo.insert(document, "integrations");
        return document.getObjectId("_id").toHexString();
    }
}
