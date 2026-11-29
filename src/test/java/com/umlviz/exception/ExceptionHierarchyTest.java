package com.umlviz.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ExceptionHierarchyTest {

    @Test
    void everyAppExceptionIsAUmlToolException() {
        assertTrue(new NoSourceFilesException("x") instanceof UmlToolException);
        assertTrue(new ParseFailureException("x", null) instanceof UmlToolException);
        assertTrue(new ExportException("x", null) instanceof UmlToolException);
        assertTrue(new ProjectFileException("x", null) instanceof UmlToolException);
    }

    @Test
    void messageIsKept() {
        assertEquals("no files", new NoSourceFilesException("no files").getMessage());
    }

    @Test
    void causeIsKept() {
        Exception cause = new RuntimeException("disk full");
        assertSame(cause, new ExportException("could not export", cause).getCause());
    }

    @Test
    void oneCatchBlockCanHandleAllOfThem() {
        UmlToolException thrown = assertThrows(UmlToolException.class, () -> {
            throw new ParseFailureException("bad syntax", null);
        });
        assertEquals("bad syntax", thrown.getMessage());
    }
}
