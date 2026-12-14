package com.nuclea.catalog.exception;

public class SystemAlreadyExistsException extends RuntimeException {
    public SystemAlreadyExistsException(String product) {
        this(product, null);
    }

    public SystemAlreadyExistsException(String product, Throwable cause) {
        super("O produto " + product + " já tem um sistema. Edite o sistema existente em vez de criar outro.", cause);
    }
}
