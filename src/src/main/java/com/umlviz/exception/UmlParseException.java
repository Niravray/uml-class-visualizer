package com.umlviz.exception;

// Thrown when a folder cannot be scanned or a Java file cannot be parsed.
public class UmlParseException extends UmlToolException {

    public UmlParseException(String message) {
        super(message);
    }

    public UmlParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
