package com.nuclea.catalog.exception;

public class ComponentNameInUseException extends RuntimeException {
    public ComponentNameInUseException(String name) {
        this(name, null);
    }

    public ComponentNameInUseException(String name, Throwable cause) {
        super(
            "O nome " + name + " já está em uso por outro componente. Escolha outro nome ou edite o componente existente.",
            cause);
    }
}
