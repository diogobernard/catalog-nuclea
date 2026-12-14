package com.nuclea.catalog.exception;

public class ProductInactiveException extends RuntimeException {
    public ProductInactiveException(String product) {
        super("O produto " + product + " está desativado. Reative-o antes de alterar o sistema ou as integrações.");
    }
}
