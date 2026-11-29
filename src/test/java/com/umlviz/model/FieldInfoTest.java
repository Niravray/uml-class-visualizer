package com.umlviz.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FieldInfoTest {

    @Test
    void gettersReturnWhatWasStored() {
        FieldInfo field = new FieldInfo("name", "String", Visibility.PRIVATE, false, true);
        assertEquals("name", field.getName());
        assertEquals("String", field.getType());
        assertEquals(Visibility.PRIVATE, field.getVisibility());
        assertFalse(field.isStatic());
        assertTrue(field.isFinal());
    }

    @Test
    void toStringUsesUmlStyle() {
        FieldInfo field = new FieldInfo("name", "String", Visibility.PRIVATE, false, false);
        assertEquals("- name : String", field.toString());
    }

    @Test
    void nullNameIsRejected() {
        assertThrows(NullPointerException.class,
                () -> new FieldInfo(null, "String", Visibility.PUBLIC, false, false));
    }
}
