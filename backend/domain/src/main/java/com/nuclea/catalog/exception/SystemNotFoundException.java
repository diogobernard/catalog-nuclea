package com.nuclea.catalog.exception;

public class SystemNotFoundException extends RuntimeException {
    public SystemNotFoundException(String product) {
        super("O produto " + product + " ainda não tem sistema. Crie o sistema do produto antes de consultá-lo ou alterá-lo.");
    }
}
