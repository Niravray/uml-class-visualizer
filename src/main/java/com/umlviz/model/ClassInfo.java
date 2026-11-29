package com.umlviz.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class ClassInfo {

    private final String name;
    private final String packageName;
    private final ClassKind kind;
    private final String parentName;
    private final List<String> interfaceNames;
    private final List<FieldInfo> fields = new ArrayList<>();
    private final List<MethodInfo> methods = new ArrayList<>();

    public ClassInfo(String name, String packageName, ClassKind kind,
                     String parentName, List<String> interfaceNames) {
        this.name = Objects.requireNonNull(name);
        this.packageName = packageName == null ? "" : packageName;
        this.kind = Objects.requireNonNull(kind);
        this.parentName = parentName;
        this.interfaceNames = new ArrayList<>(interfaceNames);
    }

    public void addField(FieldInfo field) {
        fields.add(Objects.requireNonNull(field));
    }

    public void addMethod(MethodInfo method) {
        methods.add(Objects.requireNonNull(method));
    }

    public String getName() {
        return name;
    }

    public String getPackageName() {
        return packageName;
    }

    public ClassKind getKind() {
        return kind;
    }

    public String getParentName() {
        return parentName;
    }

    public List<String> getInterfaceNames() {
        return Collections.unmodifiableList(interfaceNames);
    }

    public List<FieldInfo> getFields() {
        return Collections.unmodifiableList(fields);
    }

    public List<MethodInfo> getMethods() {
        return Collections.unmodifiableList(methods);
    }

    public String getFullName() {
        if (packageName.isEmpty()) {
            return name;
        }
        return packageName + "." + name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ClassInfo)) {
            return false;
        }
        ClassInfo other = (ClassInfo) o;
        return getFullName().equals(other.getFullName());
    }

    @Override
    public int hashCode() {
        return getFullName().hashCode();
    }

    @Override
    public String toString() {
        return kind + " " + getFullName();
    }
}
