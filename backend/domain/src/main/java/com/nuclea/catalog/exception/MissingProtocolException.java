package com.nuclea.catalog.exception;

public class MissingProtocolException extends RuntimeException {
    public MissingProtocolException() {
        super("Informe o protocolo da integração entre aplicações ou elementos externos.");
    }
}
