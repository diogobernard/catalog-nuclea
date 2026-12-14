package com.nuclea.catalog.exception;

public class UnknownProductException extends RuntimeException {
    public UnknownProductException(String product) {
        super("O produto " + product + " não existe. Cadastre o produto antes de criar o sistema ou a integração.");
    }
}
