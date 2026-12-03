import java.util.*;

public class RelationFinder {

    private Map<String, ClassInfo> byName = new HashMap<>();
    private Map<String, Relation> found = new LinkedHashMap<>();

    public List<Relation> find(List<ClassInfo> classes) {
        byName.clear();
        found.clear();
        for (ClassInfo c : classes) {
            byName.put(c.name, c);
        }

        // order matters: the first (strongest) link between two classes wins
        for (ClassInfo c : classes) {
            if (c.parent != null) {
                add(c, c.parent, Relation.Type.EXTENDS, "");
            }
            for (String name : c.interfaces) {
                Relation.Type type = c.kind.equals("interface") ? Relation.Type.EXTENDS : Relation.Type.IMPLEMENTS;
                add(c, name, type, "");
            }
            for (int i = 0; i < c.fieldTypes.size(); i++) {
                String typeText = c.fieldTypes.get(i);
                boolean many = typeText.contains("<") || typeText.contains("[");
                String label = c.fieldNames.get(i) + (many ? " *" : "");
                for (String name : words(typeText)) {
                    add(c, name, Relation.Type.HAS, label);
                }
            }
            for (String typeText : c.usedTypes) {
                for (String name : words(typeText)) {
                    add(c, name, Relation.Type.USES, "");
                }
            }
        }
        return new ArrayList<>(found.values());
    }

    private String[] words(String typeText) {
        return typeText.split("[^A-Za-z0-9_]+");
    }

    private void add(ClassInfo from, String toName, Relation.Type type, String label) {
        ClassInfo to = byName.get(toName);
        if (to == null || to == from) {
            return;
        }
        found.putIfAbsent(from.name + ">" + to.name, new Relation(from, to, type, label));
    }
}
