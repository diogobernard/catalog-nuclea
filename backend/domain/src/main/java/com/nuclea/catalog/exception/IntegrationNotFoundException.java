package com.nuclea.catalog.exception;

public class IntegrationNotFoundException extends RuntimeException {
    public IntegrationNotFoundException(String id) {
        super("A integração " + id + " não existe. Confira o identificador informado.");
    }
}
