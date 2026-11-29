package com.umlviz.exception;

public class UmlToolException extends Exception {
    public UmlToolException(String message) {
        super(message);
    }

    public UmlToolException(String message, Throwable cause) {
        super(message, cause);
    }
}
