import java.awt.Color;
import java.awt.Point;
import java.awt.Rectangle;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

// SVG stores shapes and text instead of pixels, so it stays sharp at any zoom
public class SvgExporter extends Exporter {

    private DiagramPanel panel;

    public SvgExporter(DiagramPanel panel) {
        this.panel = panel;
    }

    @Override
    public String extension() {
        return "svg";
    }

    @Override
    protected void write(File file) throws IOException {
        Map<ClassInfo, Rectangle> boxes = panel.getBoxes();
        Rectangle size = panel.diagramSize();

        try (PrintWriter out = new PrintWriter(file, "UTF-8")) {
            out.println("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"" + size.width + "\" height=\""
                    + size.height + "\" viewBox=\"0 0 " + size.width + " " + size.height + "\">");
            out.println("<rect width=\"100%\" height=\"100%\" fill=\"white\"/>");
            for (Relation r : panel.getRelations()) {
                writeArrow(out, r, boxes);
            }
            for (ClassInfo c : boxes.keySet()) {
                writeBox(out, c, boxes.get(c));
            }
            out.println("</svg>");
        }
    }

    private void writeBox(PrintWriter out, ClassInfo c, Rectangle box) {
        Color header = DiagramPanel.headerColor(c.kind);
        String color = String.format("#%02x%02x%02x", header.getRed(), header.getGreen(), header.getBlue());
        int bottom = box.y + DiagramPanel.HEADER;

        out.println("<rect x=\"" + box.x + "\" y=\"" + box.y + "\" width=\"" + box.width + "\" height=\""
                + box.height + "\" rx=\"7\" fill=\"white\" stroke=\"#94a3b8\"/>");
        // header with rounded top corners
        out.println("<path d=\"M" + box.x + "," + bottom + " v-" + (DiagramPanel.HEADER - 7)
                + " q0,-7 7,-7 h" + (box.width - 14) + " q7,0 7,7 v" + (DiagramPanel.HEADER - 7)
                + " z\" fill=\"" + color + "\"/>");

        if (!c.kind.equals("class")) {
            text(out, box.x + 12, box.y + 15, "<<" + c.kind + ">>", false);
        }
        text(out, box.x + 12, box.y + 32, c.name, true);

        int y = bottom;
        for (String field : c.fields) {
            y += DiagramPanel.LINE;
            text(out, box.x + 12, y, field, false);
        }
        y += 8;
        line(out, box.x, y, box.x + box.width, y, false);
        for (String method : c.methods) {
            y += DiagramPanel.LINE;
            text(out, box.x + 12, y, method, false);
        }
    }

    private void writeArrow(PrintWriter out, Relation r, Map<ClassInfo, Rectangle> boxes) {
        Point start = panel.edge(boxes.get(r.from), boxes.get(r.to));
        Point end = panel.edge(boxes.get(r.to), boxes.get(r.from));
        boolean dashed = r.type == Relation.Type.IMPLEMENTS || r.type == Relation.Type.USES;
        line(out, start.x, start.y, end.x, end.y, dashed);

        double angle = Math.atan2(end.y - start.y, end.x - start.x);
        int x1 = (int) (end.x - 14 * Math.cos(angle - 0.45));
        int y1 = (int) (end.y - 14 * Math.sin(angle - 0.45));
        int x2 = (int) (end.x - 14 * Math.cos(angle + 0.45));
        int y2 = (int) (end.y - 14 * Math.sin(angle + 0.45));

        if (r.type == Relation.Type.EXTENDS || r.type == Relation.Type.IMPLEMENTS) {
            out.println("<polygon points=\"" + end.x + "," + end.y + " " + x1 + "," + y1 + " " + x2 + "," + y2
                    + "\" fill=\"white\" stroke=\"#64748b\"/>");
        } else {
            line(out, end.x, end.y, x1, y1, false);
            line(out, end.x, end.y, x2, y2, false);
        }

        if (!r.label.isEmpty()) {
            text(out, start.x + (end.x - start.x) / 4 + 6, start.y + (end.y - start.y) / 4 - 4, r.label, false);
        }
    }

    private void line(PrintWriter out, int x1, int y1, int x2, int y2, boolean dashed) {
        String dash = dashed ? " stroke-dasharray=\"6\"" : "";
        out.println("<line x1=\"" + x1 + "\" y1=\"" + y1 + "\" x2=\"" + x2 + "\" y2=\"" + y2
                + "\" stroke=\"#64748b\"" + dash + "/>");
    }

    private void text(PrintWriter out, int x, int y, String value, boolean title) {
        String font = title
                ? "font-family=\"Arial, sans-serif\" font-size=\"14\" font-weight=\"bold\""
                : "font-family=\"Courier New, monospace\" font-size=\"12\"";
        String safe = value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        out.println("<text x=\"" + x + "\" y=\"" + y + "\" fill=\"#1e293b\" " + font + ">" + safe + "</text>");
    }
}
