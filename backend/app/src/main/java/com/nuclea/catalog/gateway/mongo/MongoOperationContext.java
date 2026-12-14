package com.nuclea.catalog.gateway.mongo;

public record MongoOperationContext(String resource, String operation, String identifiers, long startedAtNanos) {
    public static MongoOperationContext begin(String resource, String operation, String identifiers) {
        return new MongoOperationContext(resource, operation, identifiers, System.nanoTime());
    }
}
