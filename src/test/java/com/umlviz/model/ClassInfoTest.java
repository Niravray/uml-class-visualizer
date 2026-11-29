package com.umlviz.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class ClassInfoTest {

    private ClassInfo dog() {
        return new ClassInfo("Dog", "zoo", ClassKind.CLASS, "Animal", List.of("Pet"));
    }

    @Test
    void fullNameIncludesThePackage() {
        assertEquals("zoo.Dog", dog().getFullName());
    }

    @Test
    void fullNameIsJustTheNameWithoutAPackage() {
        ClassInfo noPackage = new ClassInfo("Dog", null, ClassKind.CLASS, null, List.of());
        assertEquals("Dog", noPackage.getFullName());
    }

    @Test
    void parentCanBeAbsent() {
        ClassInfo animal = new ClassInfo("Animal", "zoo", ClassKind.ABSTRACT_CLASS, null, List.of());
        assertNull(animal.getParentName());
    }

    @Test
    void addedFieldsAndMethodsAreStoredInOrder() {
        ClassInfo dog = dog();
        dog.addField(new FieldInfo("name", "String", Visibility.PRIVATE, false, false));
        dog.addField(new FieldInfo("age", "int", Visibility.PRIVATE, false, false));
        dog.addMethod(new MethodInfo("bark", "void", List.of(), Visibility.PUBLIC, false, false, false));
        assertEquals(2, dog.getFields().size());
        assertEquals("name", dog.getFields().get(0).getName());
        assertEquals(1, dog.getMethods().size());
    }

    @Test
    void fieldListCannotBeChangedFromOutside() {
        assertThrows(UnsupportedOperationException.class, () -> dog().getFields().clear());
    }

    @Test
    void twoClassesWithTheSameFullNameAreEqual() {
        ClassInfo other = new ClassInfo("Dog", "zoo", ClassKind.CLASS, null, List.of());
        assertEquals(dog(), other);
        assertEquals(dog().hashCode(), other.hashCode());
    }

    @Test
    void sameNameInDifferentPackagesIsNotEqual() {
        ClassInfo other = new ClassInfo("Dog", "farm", ClassKind.CLASS, null, List.of());
        assertNotEquals(dog(), other);
    }
}
