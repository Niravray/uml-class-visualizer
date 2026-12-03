import java.io.File;

// anything that can save the diagram to a file
public interface DiagramExporter {

    void export(File file) throws UmlException;

    // the file ending, without the dot
    String extension();
}
