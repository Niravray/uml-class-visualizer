// One arrow between two classes
public class Relation {

    public enum Type { EXTENDS, IMPLEMENTS, HAS, USES }

    ClassInfo from;
    ClassInfo to;
    Type type;
    String label;

    public Relation(ClassInfo from, ClassInfo to, Type type, String label) {
        this.from = from;
        this.to = to;
        this.type = type;
        this.label = label;
    }
}
