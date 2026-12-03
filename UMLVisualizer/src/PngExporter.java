import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class PngExporter extends Exporter {

    private DiagramPanel panel;

    public PngExporter(DiagramPanel panel) {
        this.panel = panel;
    } 

    @Override
    public String extension() {
        return "png";
    }

    @Override
    protected void write(File file) throws IOException {
        ImageIO.write(panel.toImage(), "png", file);
    }
}
