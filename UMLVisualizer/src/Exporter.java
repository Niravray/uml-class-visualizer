import java.io.File;
import java.io.IOException;

public abstract class Exporter implements DiagramExporter {

    @Override
    public void export(File file) throws UmlException {
        try {
            write(file);
        } catch (IOException e) {
            throw new UmlException("Could not save " + file.getName());
        }
    }

    protected abstract void write(File file) throws IOException;
}
