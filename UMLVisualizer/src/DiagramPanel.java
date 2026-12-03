import javax.swing.JPanel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

public class DiagramPanel extends JPanel {

    private static final Font TITLE = new Font("SansSerif", Font.BOLD, 14);
    private static final Font TEXT = new Font("Monospaced", Font.PLAIN, 12);
    private static final int LINE = 16;

    private List<ClassInfo> classes = new ArrayList<>();
    private List<Relation> relations = new ArrayList<>();
    private Map<ClassInfo, Rectangle> boxes = new LinkedHashMap<>();

    private double zoom = 1;
    private int shiftX = 0;
    private int shiftY = 0;
    private ClassInfo dragged;
    private Point last;

    public DiagramPanel() {
        setBackground(Color.WHITE);
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                last = e.getPoint();
                dragged = null;
                Point p = new Point((int) ((e.getX() - shiftX) / zoom), (int) ((e.getY() - shiftY) / zoom));
                for (ClassInfo c : boxes.keySet()) {
                    if (boxes.get(c).contains(p)) {
                        dragged = c;
                    }
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                int dx = e.getX() - last.x;
                int dy = e.getY() - last.y;
                if (dragged != null) {
                    boxes.get(dragged).translate((int) (dx / zoom), (int) (dy / zoom));
                } else {
                    shiftX += dx;
                    shiftY += dy;
                }
                last = e.getPoint();
                repaint();
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                zoom *= e.getWheelRotation() < 0 ? 1.1 : 0.9;
                repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);
    }

    public void show(List<ClassInfo> classes, List<Relation> relations) {
        this.classes = classes;
        this.relations = relations;
        zoom = 1;
        shiftX = 0;
        shiftY = 0;
        arrange();
        repaint();
    }

    public boolean isEmpty() {
        return classes.isEmpty();
    }

    // parents go on top, children below them
    private void arrange() {
        boxes.clear();
        Map<Integer, List<ClassInfo>> levels = new TreeMap<>();
        for (ClassInfo c : classes) {
            levels.computeIfAbsent(level(c, 0), k -> new ArrayList<>()).add(c);
        }

        FontMetrics metrics = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB)
                .createGraphics().getFontMetrics(TEXT);
        int y = 30;
        for (List<ClassInfo> row : levels.values()) {
            int x = 30;
            int tallest = 0;
            for (ClassInfo c : row) {
                int width = 140;
                for (String s : c.fields) width = Math.max(width, metrics.stringWidth(s) + 20);
                for (String s : c.methods) width = Math.max(width, metrics.stringWidth(s) + 20);
                int height = 56 + (c.fields.size() + c.methods.size()) * LINE;

                if (x + width > 1400 && x > 30) {
                    x = 30;
                    y += tallest + 70;
                    tallest = 0;
                }
                boxes.put(c, new Rectangle(x, y, width, height));
                x += width + 50;
                tallest = Math.max(tallest, height);
            }
            y += tallest + 70;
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

    public BufferedImage toImage() {
        int width = 100;
        int height = 100;
        for (Rectangle box : boxes.values()) {
            width = Math.max(width, box.x + box.width + 30);
            height = Math.max(height, box.y + box.height + 30);
        }
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        draw(g);
        g.dispose();
        return image;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        if (isEmpty()) {
            g.drawString("Click \"Upload\" or drag Java files, a folder or a zip here.", 40, 40);
        } else {
            g.translate(shiftX, shiftY);
            g.scale(zoom, zoom);
            draw(g);
        }
        g.dispose();
    }

    private void draw(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (Relation r : relations) {
            drawArrow(g, r);
        }
        for (ClassInfo c : boxes.keySet()) {
            drawBox(g, c, boxes.get(c));
        }
    }

    private void drawBox(Graphics2D g, ClassInfo c, Rectangle box) {
        g.setStroke(new BasicStroke(1.2f));
        g.setColor(c.kind.equals("interface") ? new Color(220, 240, 255) : new Color(255, 250, 215));
        g.fill(box);
        g.setColor(Color.DARK_GRAY);
        g.draw(box);

        g.setFont(TEXT);
        if (!c.kind.equals("class")) {
            g.drawString("<<" + c.kind + ">>", box.x + 10, box.y + 15);
        }
        g.setFont(TITLE);
        g.drawString(c.name, box.x + 10, box.y + 32);

        g.setFont(TEXT);
        int y = box.y + 40;
        g.drawLine(box.x, y, box.x + box.width, y);
        for (String field : c.fields) {
            y += LINE;
            g.drawString(field, box.x + 10, y);
        }
        y += 8;
        g.drawLine(box.x, y, box.x + box.width, y);
        for (String method : c.methods) {
            y += LINE;
            g.drawString(method, box.x + 10, y);
        }
    }

    private void drawArrow(Graphics2D g, Relation r) {
        Rectangle a = boxes.get(r.from);
        Rectangle b = boxes.get(r.to);
        Point start = edge(a, b);
        Point end = edge(b, a);

        boolean dashed = r.type == Relation.Type.IMPLEMENTS || r.type == Relation.Type.USES;
        g.setColor(Color.GRAY);
        g.setStroke(dashed
                ? new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[] {6}, 0)
                : new BasicStroke(1.2f));
        g.drawLine(start.x, start.y, end.x, end.y);
        g.setStroke(new BasicStroke(1.2f));

        double angle = Math.atan2(end.y - start.y, end.x - start.x);
        Polygon head = new Polygon();
        head.addPoint(end.x, end.y);
        head.addPoint((int) (end.x - 14 * Math.cos(angle - 0.45)), (int) (end.y - 14 * Math.sin(angle - 0.45)));
        head.addPoint((int) (end.x - 14 * Math.cos(angle + 0.45)), (int) (end.y - 14 * Math.sin(angle + 0.45)));

        if (r.type == Relation.Type.EXTENDS || r.type == Relation.Type.IMPLEMENTS) {
            // hollow triangle
            g.setColor(Color.WHITE);
            g.fill(head);
            g.setColor(Color.GRAY);
            g.draw(head);
        } else {
            g.drawLine(end.x, end.y, head.xpoints[1], head.ypoints[1]);
            g.drawLine(end.x, end.y, head.xpoints[2], head.ypoints[2]);
        }

        if (!r.label.isEmpty()) {
            g.setColor(Color.BLACK);
            g.setFont(TEXT);
            // closer to the start, so two opposite arrows don't print on top of each other
            int x = start.x + (end.x - start.x) / 4;
            int y = start.y + (end.y - start.y) / 4;
            g.drawString(r.label, x + 6, y - 4);
        }
    }

    // where the line from the middle of one box to the other leaves the first box
    private Point edge(Rectangle from, Rectangle to) {
        double dx = to.getCenterX() - from.getCenterX();
        double dy = to.getCenterY() - from.getCenterY();
        double t = Math.min(
                dx == 0 ? 1 : from.width / 2.0 / Math.abs(dx),
                dy == 0 ? 1 : from.height / 2.0 / Math.abs(dy));
        t = Math.min(t, 1);
        return new Point((int) (from.getCenterX() + dx * t), (int) (from.getCenterY() + dy * t));
    }
}
