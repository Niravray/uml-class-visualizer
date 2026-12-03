import javax.swing.JPanel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

public class DiagramPanel extends JPanel {

    static final int LINE = 16;
    static final int HEADER = 40;

    private static final Font TITLE = new Font("SansSerif", Font.BOLD, 14);
    private static final Font SMALL = new Font("SansSerif", Font.ITALIC, 11);
    private static final Font TEXT = new Font("Monospaced", Font.PLAIN, 12);
    private static final Color CANVAS = new Color(245, 247, 250);
    private static final Color BORDER = new Color(148, 163, 184);
    private static final Color ARROW = new Color(100, 116, 139);
    private static final Color ACCENT = new Color(37, 99, 235);
    private static final Color INK = new Color(30, 41, 59);

    private List<ClassInfo> classes = new ArrayList<>();
    private List<Relation> relations = new ArrayList<>();
    private Map<ClassInfo, Rectangle> boxes = new LinkedHashMap<>();

    private double zoom = 1;
    private double shiftX = 0;
    private double shiftY = 0;
    private ClassInfo dragged;
    private ClassInfo selected;
    private Point last;
    private Runnable zoomListener = () -> { };

    public DiagramPanel() {
        setBackground(CANVAS);
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                last = e.getPoint();
                Point p = new Point((int) ((e.getX() - shiftX) / zoom), (int) ((e.getY() - shiftY) / zoom));
                dragged = null;
                for (ClassInfo c : boxes.keySet()) {
                    if (boxes.get(c).contains(p)) {
                        dragged = c;
                    }
                }
                selected = dragged;
                setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                int dx = e.getX() - last.x;
                int dy = e.getY() - last.y;
                if (dragged != null) {
                    boxes.get(dragged).translate((int) Math.round(dx / zoom), (int) Math.round(dy / zoom));
                } else {
                    shiftX += dx;
                    shiftY += dy;
                }
                last = e.getPoint();
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                setCursor(Cursor.getDefaultCursor());
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                zoomBy(e.getWheelRotation() < 0 ? 1.15 : 1 / 1.15, e.getPoint());
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);
    }

    public void show(List<ClassInfo> classes, List<Relation> relations) {
        this.classes = classes;
        this.relations = relations;
        selected = null;
        arrange();
        fit();
    }

    public boolean isEmpty() {
        return classes.isEmpty();
    }

    public void onZoomChange(Runnable listener) {
        zoomListener = listener;
    }

    public int zoomPercent() {
        return (int) Math.round(zoom * 100);
    }

    public void zoomIn() {
        zoomBy(1.25, new Point(getWidth() / 2, getHeight() / 2));
    }

    public void zoomOut() {
        zoomBy(0.8, new Point(getWidth() / 2, getHeight() / 2));
    }

    // zooms so that the point under the mouse stays where it is
    private void zoomBy(double factor, Point around) {
        double next = Math.max(0.05, Math.min(8, zoom * factor));
        shiftX = around.x - (around.x - shiftX) * next / zoom;
        shiftY = around.y - (around.y - shiftY) * next / zoom;
        zoom = next;
        zoomListener.run();
        repaint();
    }

    // shows the whole diagram
    public void fit() {
        zoom = 1;
        shiftX = 0;
        shiftY = 0;
        if (!isEmpty() && getWidth() > 0) {
            Rectangle size = diagramSize();
            zoom = Math.min(1, Math.min((double) getWidth() / size.width, (double) getHeight() / size.height));
            zoom = Math.max(zoom, 0.15);
            shiftX = Math.max(0, (getWidth() - size.width * zoom) / 2);
        }
        zoomListener.run();
        repaint();
    }

    // moves the view to one class
    public void focus(ClassInfo c) {
        Rectangle box = boxes.get(c);
        if (box == null) {
            return;
        }
        selected = c;
        zoom = 1;
        shiftX = getWidth() / 2.0 - box.getCenterX();
        // very tall boxes are shown from the top, others in the middle
        shiftY = box.height > getHeight() - 80 ? 40.0 - box.y : getHeight() / 2.0 - box.getCenterY();
        zoomListener.run();
        repaint();
    }

    // parents go on top, children below them
    private void arrange() {
        boxes.clear();
        FontMetrics metrics = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB)
                .createGraphics().getFontMetrics(TEXT);
        Map<ClassInfo, Dimension> sizes = new HashMap<>();
        long area = 0;
        for (ClassInfo c : classes) {
            int width = 160;
            for (String s : c.fields) width = Math.max(width, metrics.stringWidth(s) + 24);
            for (String s : c.methods) width = Math.max(width, metrics.stringWidth(s) + 24);
            int height = 56 + (c.fields.size() + c.methods.size()) * LINE;
            sizes.put(c, new Dimension(width, height));
            area += (long) (width + 60) * (height + 80);
        }
        // big projects get wider rows, so the diagram doesn't turn into a tall strip
        int rowLimit = (int) Math.max(1400, Math.sqrt(area) * 1.5);

        Map<Integer, List<ClassInfo>> levels = new TreeMap<>();
        for (ClassInfo c : classes) {
            levels.computeIfAbsent(level(c, 0), k -> new ArrayList<>()).add(c);
        }

        int y = 40;
        for (List<ClassInfo> row : levels.values()) {
            int x = 40;
            int tallest = 0;
            for (ClassInfo c : row) {
                Dimension size = sizes.get(c);
                if (x + size.width > rowLimit && x > 40) {
                    x = 40;
                    y += tallest + 80;
                    tallest = 0;
                }
                boxes.put(c, new Rectangle(x, y, size.width, size.height));
                x += size.width + 60;
                tallest = Math.max(tallest, size.height);
            }
            y += tallest + 80;
        }
    }

    private int level(ClassInfo c, int depth) {
        if (depth > 20) {
            return 0;
        }
        int result = 0;
        for (Relation r : relations) {
            boolean parentLink = r.type == Relation.Type.EXTENDS || r.type == Relation.Type.IMPLEMENTS;
            if (r.from == c && parentLink) {
                result = Math.max(result, level(r.to, depth + 1) + 1);
            }
        }
        return result;
    }

    static Color headerColor(String kind) {
        return switch (kind) {
            case "interface" -> new Color(186, 230, 253);
            case "abstract" -> new Color(221, 214, 254);
            case "enum" -> new Color(187, 247, 208);
            case "record" -> new Color(254, 215, 170);
            default -> new Color(254, 240, 138);
        };
    }

    public Map<ClassInfo, Rectangle> getBoxes() {
        return boxes;
    }

    public List<Relation> getRelations() {
        return relations;
    }

    public Rectangle diagramSize() {
        int width = 100;
        int height = 100;
        for (Rectangle box : boxes.values()) {
            width = Math.max(width, box.x + box.width + 40);
            height = Math.max(height, box.y + box.height + 40);
        }
        return new Rectangle(width, height);
    }

    public BufferedImage toImage() {
        Rectangle size = diagramSize();
        // 3x resolution, but smaller for huge diagrams so we don't run out of memory
        double scale = Math.min(3, Math.sqrt(40_000_000.0 / ((double) size.width * size.height)));
        BufferedImage image = new BufferedImage((int) (size.width * scale), (int) (size.height * scale),
                BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        g.scale(scale, scale);
        draw(g, null);
        g.dispose();
        return image;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        smooth(g);
        drawGrid(g);
        if (isEmpty()) {
            drawWelcome(g);
        } else {
            g.translate(shiftX, shiftY);
            g.scale(zoom, zoom);
            draw(g, selected);
        }
        g.dispose();
    }

    private void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    private void drawGrid(Graphics2D g) {
        g.setColor(new Color(212, 219, 229));
        for (int x = 12; x < getWidth(); x += 24) {
            for (int y = 12; y < getHeight(); y += 24) {
                g.fillRect(x, y, 2, 2);
            }
        }
    }

    private void drawWelcome(Graphics2D g) {
        int w = 460;
        int h = 170;
        int x = (getWidth() - w) / 2;
        int y = (getHeight() - h) / 2;
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, w, h, 24, 24);
        g.setColor(ACCENT);
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10, new float[] {8}, 0));
        g.drawRoundRect(x, y, w, h, 24, 24);
        g.setColor(INK);
        centered(g, "Drop your Java project here", new Font("SansSerif", Font.BOLD, 20), y + 75);
        g.setColor(ARROW);
        centered(g, "Java files, a folder or a .zip  -  or click Upload", new Font("SansSerif", Font.PLAIN, 13), y + 110);
    }

    private void centered(Graphics2D g, String text, Font font, int y) {
        g.setFont(font);
        g.drawString(text, (getWidth() - g.getFontMetrics().stringWidth(text)) / 2, y);
    }

    private void draw(Graphics2D g, ClassInfo highlight) {
        smooth(g);
        for (Relation r : relations) {
            boolean active = highlight != null && (r.from == highlight || r.to == highlight);
            drawArrow(g, r, active);
        }
        for (ClassInfo c : boxes.keySet()) {
            drawBox(g, c, boxes.get(c), c == highlight);
        }
    }

    private void drawBox(Graphics2D g, ClassInfo c, Rectangle box, boolean highlight) {
        g.setColor(new Color(15, 23, 42, 28));
        g.fillRoundRect(box.x + 3, box.y + 5, box.width, box.height, 14, 14);

        Shape shape = new RoundRectangle2D.Double(box.x, box.y, box.width, box.height, 14, 14);
        g.setColor(Color.WHITE);
        g.fill(shape);

        Shape oldClip = g.getClip();
        g.clip(shape);
        g.setColor(headerColor(c.kind));
        g.fillRect(box.x, box.y, box.width, HEADER);
        g.setClip(oldClip);

        g.setStroke(new BasicStroke(highlight ? 2.6f : 1f));
        g.setColor(highlight ? ACCENT : BORDER);
        g.draw(shape);
        g.setStroke(new BasicStroke(1f));

        g.setColor(INK);
        if (!c.kind.equals("class")) {
            g.setFont(SMALL);
            g.drawString("<<" + c.kind + ">>", box.x + 12, box.y + 15);
        }
        g.setFont(TITLE);
        g.drawString(c.name, box.x + 12, box.y + 32);

        g.setFont(TEXT);
        int y = box.y + HEADER;
        for (String field : c.fields) {
            y += LINE;
            g.drawString(field, box.x + 12, y);
        }
        y += 8;
        g.setColor(BORDER);
        g.drawLine(box.x, y, box.x + box.width, y);
        g.setColor(INK);
        for (String method : c.methods) {
            y += LINE;
            g.drawString(method, box.x + 12, y);
        }
    }

    private void drawArrow(Graphics2D g, Relation r, boolean active) {
        Point start = edge(boxes.get(r.from), boxes.get(r.to));
        Point end = edge(boxes.get(r.to), boxes.get(r.from));
        Color color = active ? ACCENT : ARROW;
        float width = active ? 2.2f : 1.2f;

        boolean dashed = r.type == Relation.Type.IMPLEMENTS || r.type == Relation.Type.USES;
        g.setColor(color);
        g.setStroke(dashed
                ? new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[] {6}, 0)
                : new BasicStroke(width));
        g.drawLine(start.x, start.y, end.x, end.y);
        g.setStroke(new BasicStroke(width));

        double angle = Math.atan2(end.y - start.y, end.x - start.x);
        Polygon head = new Polygon();
        head.addPoint(end.x, end.y);
        head.addPoint((int) (end.x - 14 * Math.cos(angle - 0.45)), (int) (end.y - 14 * Math.sin(angle - 0.45)));
        head.addPoint((int) (end.x - 14 * Math.cos(angle + 0.45)), (int) (end.y - 14 * Math.sin(angle + 0.45)));

        if (r.type == Relation.Type.EXTENDS || r.type == Relation.Type.IMPLEMENTS) {
            // hollow triangle
            g.setColor(Color.WHITE);
            g.fill(head);
            g.setColor(color);
            g.draw(head);
        } else {
            g.drawLine(end.x, end.y, head.xpoints[1], head.ypoints[1]);
            g.drawLine(end.x, end.y, head.xpoints[2], head.ypoints[2]);
        }

        if (!r.label.isEmpty()) {
            g.setColor(active ? ACCENT : INK);
            g.setFont(TEXT);
            // closer to the start, so two opposite arrows don't print on top of each other
            int x = start.x + (end.x - start.x) / 4;
            int y = start.y + (end.y - start.y) / 4;
            g.drawString(r.label, x + 6, y - 4);
        }
    }

    // where the line from the middle of one box to the other leaves the first box
    Point edge(Rectangle from, Rectangle to) {
        double dx = to.getCenterX() - from.getCenterX();
        double dy = to.getCenterY() - from.getCenterY();
        double t = Math.min(
                dx == 0 ? 1 : from.width / 2.0 / Math.abs(dx),
                dy == 0 ? 1 : from.height / 2.0 / Math.abs(dy));
        t = Math.min(t, 1);
        return new Point((int) (from.getCenterX() + dx * t), (int) (from.getCenterY() + dy * t));
    }
}
