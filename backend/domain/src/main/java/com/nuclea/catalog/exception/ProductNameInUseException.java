package com.nuclea.catalog.exception;

public class ProductNameInUseException extends RuntimeException {
    public ProductNameInUseException(String name) {
        this(name, null);
    }

    public ProductNameInUseException(String name, Throwable cause) {
        super("A sigla " + name + " já está cadastrada. Escolha outra sigla ou edite o produto existente.", cause);
    }
}
