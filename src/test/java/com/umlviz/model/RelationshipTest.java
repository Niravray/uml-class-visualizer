package com.umlviz.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

class RelationshipTest {

    @Test
    void shortConstructorLeavesLabelAndMultiplicityEmpty() {
        Relationship r = new Relationship("zoo.Dog", "zoo.Animal", RelationType.INHERITANCE);
        assertEquals("", r.getLabel());
        assertEquals("", r.getMultiplicity());
    }

    @Test
    void nullLabelBecomesEmpty() {
        Relationship r = new Relationship("A", "B", RelationType.ASSOCIATION, null, null);
        assertEquals("", r.getLabel());
        assertEquals("", r.getMultiplicity());
    }

    @Test
    void equalityIgnoresLabelButNotType() {
        Relationship a = new Relationship("A", "B", RelationType.ASSOCIATION, "x", "*");
        Relationship b = new Relationship("A", "B", RelationType.ASSOCIATION, "y", "1");
        Relationship c = new Relationship("A", "B", RelationType.DEPENDENCY);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }

    @Test
    void directionMatters() {
        assertNotEquals(new Relationship("A", "B", RelationType.INHERITANCE),
                new Relationship("B", "A", RelationType.INHERITANCE));
    }
}
