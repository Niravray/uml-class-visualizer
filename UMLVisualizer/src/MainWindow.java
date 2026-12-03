import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class MainWindow extends JFrame {

    private static final Color DARK = new Color(15, 23, 42);
    private static final Color ACCENT = new Color(37, 99, 235);
    private static final Color SOFT = new Color(51, 65, 85);
    private static final Font UI = new Font("Segoe UI", Font.PLAIN, 13);

    private DiagramPanel panel = new DiagramPanel();
    private JLabel status = new JLabel("Ready");
    private JLabel zoomLabel = new JLabel("100%");
    private JTextField search = new JTextField();
    private DefaultListModel<ClassInfo> listModel = new DefaultListModel<>();
    private JList<ClassInfo> classList = new JList<>(listModel);
    private JavaReader reader = new JavaReader();
    private List<ClassInfo> classes = new ArrayList<>();
    private List<Relation> relations = new ArrayList<>();

    public MainWindow() {
        super("UML Class Visualizer");
        add(buildHeader(), BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);
        add(panel, BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        panel.onZoomChange(() -> zoomLabel.setText(panel.zoomPercent() + "%"));
        allowDragAndDrop();
        setSize(1200, 800);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private JComponent buildHeader() {
        JLabel title = new JLabel("UML Class Visualizer");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JButton upload = button("Upload", ACCENT);
        JButton png = button("Save PNG", SOFT);
        JButton svg = button("Save SVG", SOFT);
        JButton uml = button("Save PlantUML", SOFT);
        upload.addActionListener(e -> chooseFiles());
        png.addActionListener(e -> save(new PngExporter(panel)));
        svg.addActionListener(e -> save(new SvgExporter(panel)));
        uml.addActionListener(e -> save(new PlantUmlExporter(classes, relations)));
        svg.setToolTipText("Vector image: stays sharp however far you zoom");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(upload);
        buttons.add(png);
        buttons.add(svg);
        buttons.add(uml);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DARK);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 10));
        header.add(title, BorderLayout.WEST);
        header.add(buttons, BorderLayout.EAST);
        return header;
    }

    private JComponent buildSidebar() {
        JLabel heading = new JLabel("CLASSES");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 12));
        heading.setForeground(SOFT);

        search.setFont(UI);
        search.setToolTipText("Search for a class");
        search.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { fillList(); }
            public void removeUpdate(DocumentEvent e) { fillList(); }
            public void changedUpdate(DocumentEvent e) { fillList(); }
        });

        classList.setFont(UI);
        classList.setFixedCellHeight(28);
        classList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        classList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, isSelected, focus);
                ClassInfo c = (ClassInfo) value;
                setText(c.name);
                setIcon(dot(DiagramPanel.headerColor(c.kind)));
                setIconTextGap(10);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
        classList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && classList.getSelectedValue() != null) {
                panel.focus(classList.getSelectedValue());
            }
        });

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(search, BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(classList);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel side = new JPanel(new BorderLayout(0, 10));
        side.setBackground(Color.WHITE);
        side.setPreferredSize(new Dimension(230, 0));
        side.setBorder(BorderFactory.createEmptyBorder(14, 12, 12, 12));
        side.add(top, BorderLayout.NORTH);
        side.add(scroll, BorderLayout.CENTER);
        return side;
    }

    private JComponent buildFooter() {
        JButton out = button("  -  ", SOFT);
        JButton in = button("  +  ", SOFT);
        JButton fit = button("Fit", SOFT);
        out.addActionListener(e -> panel.zoomOut());
        in.addActionListener(e -> panel.zoomIn());
        fit.addActionListener(e -> panel.fit());

        status.setFont(UI);
        zoomLabel.setFont(UI);

        JPanel zoom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        zoom.setOpaque(false);
        zoom.add(out);
        zoom.add(zoomLabel);
        zoom.add(in);
        zoom.add(fit);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(6, 14, 6, 8)));
        footer.add(status, BorderLayout.CENTER);
        footer.add(zoom, BorderLayout.EAST);
        return footer;
    }

    private JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setUI(new BasicButtonUI());
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // small coloured circle shown next to each class name
    private Icon dot(Color color) {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(x, y, 11, 11);
                g2.setColor(color.darker());
                g2.drawOval(x, y, 11, 11);
                g2.dispose();
            }

            public int getIconWidth() { return 12; }

            public int getIconHeight() { return 12; }
        };
    }

    private void fillList() {
        String wanted = search.getText().toLowerCase();
        listModel.clear();
        classes.stream()
                .filter(c -> c.name.toLowerCase().contains(wanted))
                .sorted(Comparator.comparing(c -> c.name))
                .forEach(listModel::addElement);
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
            search.setText("");
            fillList();
            status.setText(classes.size() + " classes, " + relations.size() + " links   |   "
                    + "drag to move, scroll to zoom");
            if (!reader.getSkipped().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Skipped files with errors: " + reader.getSkipped());
            }
        } catch (UmlException e) {
            showError(e.getMessage());
        }
    }

    private void save(DiagramExporter exporter) {
        String extension = exporter.extension();
        if (panel.isEmpty()) {
            showError("Upload some Java files first.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("diagram." + extension));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith("." + extension)) {
                file = new File(file.getPath() + "." + extension);
            }
            try {
                exporter.export(file);
                status.setText("Saved " + file.getName());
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
