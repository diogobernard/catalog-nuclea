package com.nuclea.catalog.exception;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(String name) {
        super("O produto " + name + " não existe. Cadastre-o ou confira a sigla informada.");
    }
}
