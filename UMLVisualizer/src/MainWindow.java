import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.datatransfer.DataFlavor;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainWindow extends JFrame {

    private DiagramPanel panel = new DiagramPanel();
    private JLabel status = new JLabel(" Ready");
    private JavaReader reader = new JavaReader();
    private List<ClassInfo> classes = new ArrayList<>();
    private List<Relation> relations = new ArrayList<>();

    public MainWindow() {
        super("UML Class Visualizer");

        JButton upload = new JButton("Upload");
        JButton png = new JButton("Save PNG");
        JButton uml = new JButton("Save PlantUML");
        upload.addActionListener(e -> chooseFiles());
        png.addActionListener(e -> save(new PngExporter(panel), "diagram.png"));
        uml.addActionListener(e -> save(new PlantUmlExporter(classes, relations), "diagram.puml"));

        JToolBar bar = new JToolBar();
        bar.add(upload);
        bar.add(png);
        bar.add(uml);

        add(bar, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        allowDragAndDrop();
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void chooseFiles() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose Java files, a folder or a zip");
        chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        chooser.setMultiSelectionEnabled(true);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            open(Arrays.asList(chooser.getSelectedFiles()));
        }
    }

    private void allowDragAndDrop() {
        panel.setTransferHandler(new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }

            @Override
            @SuppressWarnings("unchecked")
            public boolean importData(TransferSupport support) {
                try {
                    open((List<File>) support.getTransferable().getTransferData(DataFlavor.javaFileListFlavor));
                    return true;
                } catch (Exception e) {
                    showError("Could not read the dropped files.");
                    return false;
                }
            }
        });
    }

    public void open(List<File> uploads) {
        try {
            classes = reader.read(uploads);
            relations = new RelationFinder().find(classes);
            panel.show(classes, relations);
            status.setText(" " + classes.size() + " classes, " + relations.size() + " links");
            if (!reader.getSkipped().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Skipped files with errors: " + reader.getSkipped());
            }
        } catch (UmlException e) {
            showError(e.getMessage());
        }
    }

    private void save(Exporter exporter, String defaultName) {
        if (panel.isEmpty()) {
            showError("Upload some Java files first.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(defaultName));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                exporter.export(chooser.getSelectedFile());
                status.setText(" Saved " + chooser.getSelectedFile().getName());
            } catch (UmlException e) {
                showError(e.getMessage());
            }
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }
}
