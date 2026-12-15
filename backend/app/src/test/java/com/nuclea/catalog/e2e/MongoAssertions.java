package com.nuclea.catalog.e2e;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;
import java.util.Map;
import java.util.regex.Pattern;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

public final class MongoAssertions {
    private static final Pattern SNAKE_CASE = Pattern.compile("^_?[a-z0-9]+(_[a-z0-9]+)*$");

    private final MongoOperations mongo;

    public MongoAssertions(MongoOperations mongo) {
        this.mongo = mongo;
    }

    public Document stored(String collection, Object id) {
        Document document = mongo.findById(id, Document.class, collection);
        assertNotNull(document, "Documento " + id + " ausente em " + collection);
        return document;
    }

    public Document storedWellFormed(String collection, Object id) {
        Document document = stored(collection, id);
        assertWellFormed(document);
        return document;
    }

    public Document storedWellFormedWhere(String collection, String field, String value) {
        Document document = mongo.findOne(new Query(Criteria.where(field).is(value)), Document.class, collection);
        assertNotNull(document, "Documento com " + field + "=" + value + " ausente em " + collection);
        assertWellFormed(document);
        return document;
    }

    public void assertWellFormed(Map<?, ?> document) {
        document.forEach((key, value) -> {
            assertTrue(SNAKE_CASE.matcher(key.toString()).matches(), "Campo fora de snake_case: " + key);
            assertPresent(key.toString(), value);
        });
    }

    private void assertPresent(String key, Object value) {
        assertNotNull(value, "Campo nulo gravado: " + key);
        assertFalse(value instanceof CharSequence text && text.isEmpty(), "Texto vazio gravado: " + key);
        assertFalse(value instanceof Collection<?> list && list.isEmpty(), "Lista vazia gravada: " + key);
        if (value instanceof Map<?, ?> nested) {
            assertFalse(nested.isEmpty(), "Objeto vazio gravado: " + key);
            assertWellFormed(nested);
        }
        if (value instanceof Collection<?> list) {
            list.stream().filter(Map.class::isInstance).forEach(item -> assertWellFormed((Map<?, ?>) item));
        }
    }
}
