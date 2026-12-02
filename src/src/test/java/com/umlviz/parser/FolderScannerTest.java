package com.umlviz.parser;

import com.umlviz.exception.UmlParseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FolderScannerTest {

    @TempDir
    Path dir;

    @Test
    void findsJavaFilesInSubfoldersOnly() throws IOException {
        Files.createDirectories(dir.resolve("sub"));
        Files.writeString(dir.resolve("A.java"), "class A { }");
        Files.writeString(dir.resolve("sub/B.java"), "class B { }");
        Files.writeString(dir.resolve("notes.txt"), "hello");

        List<Path> files = new FolderScanner().findJavaFiles(dir);

        assertEquals(2, files.size());
    }

    @Test
    void skipsTargetFolder() throws IOException {
        Files.createDirectories(dir.resolve("target"));
        Files.writeString(dir.resolve("target/Generated.java"), "class Generated { }");
        Files.writeString(dir.resolve("A.java"), "class A { }");

        List<Path> files = new FolderScanner().findJavaFiles(dir);

        assertEquals(1, files.size());
    }

    @Test
    void throwsWhenPathIsNotAFolder() {
        assertThrows(UmlParseException.class,
                () -> new FolderScanner().findJavaFiles(dir.resolve("missing")));
    }
}
