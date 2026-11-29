package com.umlviz.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DiagramData {

    private final List<ClassInfo> classes;
    private final List<Relationship> relationships;

    public DiagramData(List<ClassInfo> classes, List<Relationship> relationships) {
        this.classes = new ArrayList<>(classes);
        this.relationships = new ArrayList<>(relationships);
    }

    public List<ClassInfo> getClasses() {
        return Collections.unmodifiableList(classes);
    }

    public List<Relationship> getRelationships() {
        return Collections.unmodifiableList(relationships);
    }
}
