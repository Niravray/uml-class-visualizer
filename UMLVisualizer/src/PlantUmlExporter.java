import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class PlantUmlExporter extends Exporter {

    private List<ClassInfo> classes;
    private List<Relation> relations;

    public PlantUmlExporter(List<ClassInfo> classes, List<Relation> relations) {
        this.classes = classes;
        this.relations = relations;
    }

    @Override
    public String extension() {
        return "puml";
    }

    @Override
    protected void write(File file) throws IOException {
        try (PrintWriter out = new PrintWriter(file, "UTF-8")) {
            out.println("@startuml");
            for (ClassInfo c : classes) {
                String kind = c.kind.equals("abstract") ? "abstract class"
                        : c.kind.equals("record") ? "class" : c.kind;
                out.println(kind + " " + c.name + " {");
                c.fields.forEach(f -> out.println("  " + f));
                c.methods.forEach(m -> out.println("  " + m));
                out.println("}");
            }
            for (Relation r : relations) {
                out.println(r.from.name + " " + arrow(r.type) + " " + r.to.name);
            }
            out.println("@enduml");
        }
    }

    private String arrow(Relation.Type type) {
        return switch (type) {
            case EXTENDS -> "--|>";
            case IMPLEMENTS -> "..|>";
            case HAS -> "-->";
            case USES -> "..>";
        };
    }
}
