package com.umlviz.model;

public enum Visibility {
    PUBLIC('+'),
    PRIVATE('-'),
    PROTECTED('#'),
    PACKAGE('~');

    private final char symbol;

    Visibility(char symbol) {
        this.symbol = symbol;
    }

    public char symbol() {
        return symbol;
    }
}
