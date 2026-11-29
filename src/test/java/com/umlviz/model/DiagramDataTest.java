package com.umlviz.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class DiagramDataTest {

    @Test
    void holdsClassesAndRelationships() {
        ClassInfo dog = new ClassInfo("Dog", "zoo", ClassKind.CLASS, "Animal", List.of());
        Relationship r = new Relationship("zoo.Dog", "zoo.Animal", RelationType.INHERITANCE);
        DiagramData data = new DiagramData(List.of(dog), List.of(r));
        assertEquals(1, data.getClasses().size());
        assertEquals(r, data.getRelationships().get(0));
    }

    @Test
    void listsCannotBeChangedFromOutside() {
        DiagramData data = new DiagramData(List.of(), List.of());
        assertThrows(UnsupportedOperationException.class, () -> data.getClasses().add(null));
    }

    @Test
    void changingTheOriginalListDoesNotAffectTheDiagram() {
        List<Relationship> original = new ArrayList<>();
        DiagramData data = new DiagramData(List.of(), original);
        original.add(new Relationship("A", "B", RelationType.DEPENDENCY));
        assertEquals(0, data.getRelationships().size());
    }
}
