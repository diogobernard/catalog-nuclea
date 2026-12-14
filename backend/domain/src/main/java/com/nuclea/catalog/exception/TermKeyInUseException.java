package com.nuclea.catalog.exception;

public class TermKeyInUseException extends RuntimeException {
    private final String existingId;

    public TermKeyInUseException(String key, String existingId) {
        super("A chave " + key + " já é usada pelo termo " + existingId + ". Use o termo existente ou informe outra chave.");
        this.existingId = existingId;
    }

    public String existingId() {
        return existingId;
    }
}
