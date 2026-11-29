package com.umlviz.model;

import java.util.Objects;

public class ParameterInfo {

    private final String name;
    private final String type;

    public ParameterInfo(String name, String type) {
        this.name = Objects.requireNonNull(name);
        this.type = Objects.requireNonNull(type);
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    @Override
    public String toString() {
        return name + " : " + type;
    }
}
