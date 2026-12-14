package com.nuclea.catalog.exception;

public class TermNotFoundException extends RuntimeException {
    public TermNotFoundException(String id) {
        super("O termo " + id + " não existe no dicionário. Confira o identificador ou crie o termo.");
    }
}
