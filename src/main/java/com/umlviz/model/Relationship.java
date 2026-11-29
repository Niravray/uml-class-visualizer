package com.umlviz.model;

import java.util.Objects;

public class Relationship {

    private final String from;
    private final String to;
    private final RelationType type;
    private final String label;
    private final String multiplicity;

    public Relationship(String from, String to, RelationType type,
                        String label, String multiplicity) {
        this.from = Objects.requireNonNull(from);
        this.to = Objects.requireNonNull(to);
        this.type = Objects.requireNonNull(type);
        this.label = label == null ? "" : label;
        this.multiplicity = multiplicity == null ? "" : multiplicity;
    }

    public Relationship(String from, String to, RelationType type) {
        this(from, to, type, "", "");
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public RelationType getType() {
        return type;
    }

    public String getLabel() {
        return label;
    }

    public String getMultiplicity() {
        return multiplicity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Relationship)) {
            return false;
        }
        Relationship other = (Relationship) o;
        return from.equals(other.from) && to.equals(other.to) && type == other.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to, type);
    }

    @Override
    public String toString() {
        return from + " --" + type + "--> " + to;
    }
}
