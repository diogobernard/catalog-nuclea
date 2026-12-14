package com.nuclea.catalog.exception;

public class InvalidPermissionException extends RuntimeException {
    private InvalidPermissionException(String message) {
        super(message);
    }

    public static InvalidPermissionException required() {
        return new InvalidPermissionException(
            "Informe a permissão (read ou write) da integração com banco de dados.");
    }

    public static InvalidPermissionException notApplicable() {
        return new InvalidPermissionException(
            "A permissão só se aplica a integrações com banco de dados. Remova o campo permission.");
    }
}
