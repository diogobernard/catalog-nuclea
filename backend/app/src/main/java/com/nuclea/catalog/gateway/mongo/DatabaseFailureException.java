package com.nuclea.catalog.gateway.mongo;

public class DatabaseFailureException extends RuntimeException {
    public DatabaseFailureException(String message, Throwable cause) {
        super(message, cause);
    }
}
