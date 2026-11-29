package com.umlviz.model;

import java.util.Objects;

public class FieldInfo {

    private final String name;
    private final String type;
    private final Visibility visibility;
    private final boolean isStatic;
    private final boolean isFinal;

    public FieldInfo(String name, String type, Visibility visibility,
                     boolean isStatic, boolean isFinal) {
        this.name = Objects.requireNonNull(name);
        this.type = Objects.requireNonNull(type);
        this.visibility = Objects.requireNonNull(visibility);
        this.isStatic = isStatic;
        this.isFinal = isFinal;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public Visibility getVisibility() {
        return visibility;
    }

    public boolean isStatic() {
        return isStatic;
    }

    public boolean isFinal() {
        return isFinal;
    }

    @Override
    public String toString() {
        return visibility.symbol() + " " + name + " : " + type;
    }
}
