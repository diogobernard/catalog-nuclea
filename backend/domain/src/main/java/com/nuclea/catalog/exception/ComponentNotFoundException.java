package com.nuclea.catalog.exception;

public class ComponentNotFoundException extends RuntimeException {
    public ComponentNotFoundException(String name) {
        super("O componente " + name + " não existe. Cadastre-o ou confira o nome informado.");
    }
}
