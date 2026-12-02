package com.umlviz.parser;

import com.umlviz.model.ClassInfo;
import com.umlviz.model.ClassKind;
import com.umlviz.model.FieldInfo;
import com.umlviz.model.MethodInfo;
import com.umlviz.model.Visibility;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProjectParserTest {

    @TempDir
    Path dir;

    private ClassInfo find(List<ClassInfo> list, String name) {
        return list.stream().filter(c -> c.getName().equals(name)).findFirst().orElseThrow();
    }

    @Test
    void parsesClassWithParentInterfaceFieldAndMethods() throws IOException {
        Files.writeString(dir.resolve("Dog.java"), """
                package zoo;
                public class Dog extends Animal implements Pet {
                    private static final int LEGS = 4;
                    private String name;
                    public Dog(String name) { this.name = name; }
                    public String getName() { return name; }
                    public void rename(String newName, int times) { }
                }
                """);

        List<ClassInfo> result = new ProjectParser().parseProject(dir);

        assertEquals(1, result.size());
        ClassInfo dog = result.get(0);
        assertEquals("Dog", dog.getName());
        assertEquals("zoo", dog.getPackageName());
        assertEquals(ClassKind.CLASS, dog.getKind());
        assertEquals("Animal", dog.getParentName());
        assertEquals(List.of("Pet"), dog.getInterfaceNames());

        FieldInfo legs = dog.getFields().get(0);
        assertTrue(legs.isStatic());
        assertTrue(legs.isFinal());
        assertEquals(Visibility.PRIVATE, dog.getFields().get(1).getVisibility());

        assertEquals(3, dog.getMethods().size());
        assertTrue(dog.getMethods().get(0).isConstructor());
        MethodInfo rename = dog.getMethods().get(2);
        assertEquals(2, rename.getParameters().size());
        assertEquals("void", rename.getReturnType());
    }

    @Test
    void recognisesAbstractClass() throws IOException {
        Files.writeString(dir.resolve("Shape.java"),
                "abstract class Shape { abstract double area(); }");

        ClassInfo shape = new ProjectParser().parseProject(dir).get(0);

        assertEquals(ClassKind.ABSTRACT_CLASS, shape.getKind());
        assertTrue(shape.getMethods().get(0).isAbstract());
        assertEquals(Visibility.PACKAGE, shape.getMethods().get(0).getVisibility());
    }

    @Test
    void recognisesInterfaceEnumAndRecord() throws IOException {
        Files.writeString(dir.resolve("Pet.java"), "interface Pet extends Named { void play(); }");
        Files.writeString(dir.resolve("Color.java"), "enum Color { RED, GREEN }");
        Files.writeString(dir.resolve("Point.java"), "record Point(int x, int y) { }");

        List<ClassInfo> result = new ProjectParser().parseProject(dir);

        assertEquals(3, result.size());
        ClassInfo pet = find(result, "Pet");
        assertEquals(ClassKind.INTERFACE, pet.getKind());
        assertEquals(List.of("Named"), pet.getInterfaceNames());
        assertNull(pet.getParentName());
        assertEquals(Visibility.PUBLIC, pet.getMethods().get(0).getVisibility());
        assertTrue(pet.getMethods().get(0).isAbstract());

        assertEquals(ClassKind.ENUM, find(result, "Color").getKind());

        ClassInfo point = find(result, "Point");
        assertEquals(ClassKind.RECORD, point.getKind());
        assertEquals(2, point.getFields().size());
    }

    @Test
    void brokenFileIsSkippedWithWarning() throws IOException {
        Files.writeString(dir.resolve("Bad.java"), "public class Bad {");
        Files.writeString(dir.resolve("Good.java"), "class Good { }");

        ProjectParser parser = new ProjectParser();
        List<ClassInfo> result = parser.parseProject(dir);

        assertEquals(1, result.size());
        assertEquals(1, parser.getWarnings().size());
    }
}
