package com.umlviz.parser;

import com.umlviz.exception.UmlParseException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

// Walks through a project folder and finds every .java source file.
public class FolderScanner {

    public List<Path> findJavaFiles(Path root) {
        if (root == null || !Files.isDirectory(root)) {
            throw new UmlParseException("Not a folder: " + root);
        }
        try (Stream<Path> paths = Files.walk(root)) {
            return paths
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".java"))
                    .filter(p -> !isInIgnoredFolder(root, p))
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new UmlParseException("Could not scan folder " + root, e);
        }
    }

    private boolean isInIgnoredFolder(Path root, Path file) {
        for (Path part : root.relativize(file)) {
            String name = part.toString();
            if (name.equals("target") || name.equals(".git") || name.equals("out")) {
                return true;
            }
        }
        return false;
    }
}
