package com.umlviz.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class MethodInfo {

    private final String name;
    private final String returnType;
    private final List<ParameterInfo> parameters;
    private final Visibility visibility;
    private final boolean isStatic;
    private final boolean isAbstract;
    private final boolean isConstructor;

    public MethodInfo(String name, String returnType, List<ParameterInfo> parameters,
                      Visibility visibility, boolean isStatic, boolean isAbstract,
                      boolean isConstructor) {
        this.name = Objects.requireNonNull(name);
        this.returnType = Objects.requireNonNull(returnType);
        this.parameters = new ArrayList<>(parameters);
        this.visibility = Objects.requireNonNull(visibility);
        this.isStatic = isStatic;
        this.isAbstract = isAbstract;
        this.isConstructor = isConstructor;
    }

    public String getName() {
        return name;
    }

    public String getReturnType() {
        return returnType;
    }

    public List<ParameterInfo> getParameters() {
        return Collections.unmodifiableList(parameters);
    }

    public Visibility getVisibility() {
        return visibility;
    }

    public boolean isStatic() {
        return isStatic;
    }

    public boolean isAbstract() {
        return isAbstract;
    }

    public boolean isConstructor() {
        return isConstructor;
    }

    @Override
    public String toString() {
        String parameterText = "";
        for (ParameterInfo parameter : parameters) {
            if (!parameterText.isEmpty()) {
                parameterText += ", ";
            }
            parameterText += parameter;
        }

        String text = visibility.symbol() + " " + name + "(" + parameterText + ")";
        if (!isConstructor) {
            text += " : " + returnType;
        }
        return text;
    }
}
