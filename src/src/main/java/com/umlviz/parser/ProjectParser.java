package com.umlviz.parser;

import com.umlviz.exception.UmlParseException;
import com.umlviz.model.ClassInfo;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Entry point for role 3: give it a folder, get back all filled ClassInfo boxes.
public class ProjectParser {

    private final FolderScanner scanner = new FolderScanner();
    private final JavaFileParser fileParser = new JavaFileParser();
    private final List<String> warnings = new ArrayList<>();

    public List<ClassInfo> parseProject(Path root) {
        warnings.clear();
        List<ClassInfo> all = new ArrayList<>();
        for (Path file : scanner.findJavaFiles(root)) {
            try {
                all.addAll(fileParser.parse(file));
            } catch (UmlParseException e) {
                warnings.add(e.getMessage());   // skip the broken file, keep going
            }
        }
        return all;
    }

    public List<String> getWarnings() {
        return warnings;
    }
}
