package com.pragma.mensajeria.model.exception;

public class SmsNotSentException extends RuntimeException {
    public SmsNotSentException(String message, Throwable cause) {
        super(message, cause
        );
    }
}
