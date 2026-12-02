package com.umlviz.exception;

// Base class for every error our tool throws on purpose.
public class UmlToolException extends RuntimeException {

    public UmlToolException(String message) {
        super(message);
    }

    public UmlToolException(String message, Throwable cause) {
        super(message, cause);
    }
}
