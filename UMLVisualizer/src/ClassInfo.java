import java.util.ArrayList;
import java.util.List;

// Everything we know about one class
public class ClassInfo {

    String name;
    String kind = "class";
    String parent;
    List<String> interfaces = new ArrayList<>();
    List<String> fields = new ArrayList<>();
    List<String> methods = new ArrayList<>();

    List<String> fieldTypes = new ArrayList<>();
    List<String> fieldNames = new ArrayList<>();
    List<String> usedTypes = new ArrayList<>();

    public ClassInfo(String name) {
        this.name = name;
    }
}
