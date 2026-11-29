package com.umlviz.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class VisibilityTest {

    @Test
    void eachVisibilityHasItsUmlSymbol() {
        assertEquals('+', Visibility.PUBLIC.symbol());
        assertEquals('-', Visibility.PRIVATE.symbol());
        assertEquals('#', Visibility.PROTECTED.symbol());
        assertEquals('~', Visibility.PACKAGE.symbol());
    }

    @Test
    void thereAreExactlyFourVisibilities() {
        assertEquals(4, Visibility.values().length);
    }
}
