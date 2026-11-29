package com.umlviz.exception;

public class ParseFailureException extends UmlToolException {
    public ParseFailureException(String message, Throwable cause) {
        super(message, cause);
    }
}
