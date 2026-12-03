package dev.propulsionteam.computed.editor;

import static dev.propulsionteam.computed.editor.EditorTheme.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import dev.propulsionteam.computed.graph.Category;
import dev.propulsionteam.computed.graph.Connection;
import dev.propulsionteam.computed.graph.Graph;
import dev.propulsionteam.computed.graph.GraphCodec;
import dev.propulsionteam.computed.graph.GraphEvaluator;
import dev.propulsionteam.computed.graph.NodeData;
import dev.propulsionteam.computed.graph.NodeRegistry;
import dev.propulsionteam.computed.graph.NodeType;
import dev.propulsionteam.computed.graph.NodeValues;
import dev.propulsionteam.computed.graph.PortType;
import dev.propulsionteam.computed.graph.Wiring;
import io.github.humbleui.skija.Canvas;
import io.github.humbleui.skija.Font;
import io.github.humbleui.skija.Paint;
import io.github.humbleui.skija.PaintMode;
import io.github.humbleui.skija.PaintStrokeCap;
import io.github.humbleui.skija.Path;
import io.github.humbleui.types.Point;
import io.github.humbleui.types.RRect;
import io.github.humbleui.types.Rect;

public class EditorCore implements AutoCloseable {
    private static final float MIN_ZOOM = 0.25f;
    private static final float MAX_ZOOM = 3f;
    private static final float PILL_W = 38f;
    private static final float PILL_H = 14f;
    private static final float ARROW_W = 10f;
    private static final float ARROW_H = 32f;
    private static final int KEY_DELETE = 261;
    private static final int KEY_BACKSPACE = 259;
    private static final int UNSAVED_COLOR = 0xFFE0B04A;

    private enum Mode { NONE, PAN, MOVE, MARQUEE, WIRE, NEW_NODE }

    private record Row(Category category, NodeType type, float x, float y, float w, float h) {
        boolean isHeader() {
            return type == null;
        }

        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private final Font font;
    private final Font titleFont;
    private final Consumer<byte[]> onSave;
    private final Runnable onClose;
    private final Draw draw = new Draw();
    private final FieldEditor editor = new FieldEditor();

    private Graph graph;
    private byte[] savedState;
    private Map<Integer, NodeValues> live = new HashMap<>();
    private boolean unsaved;

    private float width;
    private float height;
    private final Set<String> collapsed = new HashSet<>();
    private final Set<Integer> selection = new LinkedHashSet<>();

    private float panX = 60;
    private float panY = 60;
    private float zoom = 1f;

    private boolean sidebarOpen = true;
    private float sidebarT = 1f;
    private float sidebarScroll;
    private long lastFrameNanos;

    private Mode mode = Mode.NONE;
    private float mouseX;
    private float mouseY;

    private float moveStartX;
    private float moveStartY;
    private final Map<Integer, float[]> moveOrigins = new HashMap<>();
    private boolean moved;
    private NodeData clickedNode;
    private boolean clickedWasSelected;

    private float marqueeX;
    private float marqueeY;
    private final Set<Integer> marqueeBase = new LinkedHashSet<>();

    private int wireNode;
    private int wirePort;
    private boolean wireFromOutput;

    private NodeType dragType;

    public EditorCore(Font font, Font titleFont, byte[] initialGraph, Consumer<byte[]> onSave, Runnable onClose) {
        this.font = font;
        this.titleFont = titleFont;
        this.onSave = onSave;
        this.onClose = onClose;
        try {
            graph = GraphCodec.decode(initialGraph);
        } catch (IOException | RuntimeException e) {
            graph = new Graph();
        }
        savedState = GraphCodec.encode(graph);
    }

    public void setSize(float width, float height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public void close() {
        draw.close();
    }

    private float sidebarVisibleW() {
        float t = sidebarT;
        return SIDEBAR_W * (t * t * (3f - 2f * t));
    }

    private float worldX(float sx) {
        return (sx - panX) / zoom;
    }

    private float worldY(float sy) {
        return (sy - panY) / zoom;
    }

    private static float snap(float v) {
        return Math.round(v / CELL) * CELL;
    }

    private float arrowX() {
        return sidebarVisibleW();
    }

    private float arrowY() {
        return TOPBAR_H + (height - TOPBAR_H) / 2f - ARROW_H / 2f;
    }

    private boolean inArrow(double mx, double my) {
        return inRect(mx, my, arrowX(), arrowY(), ARROW_W, ARROW_H);
    }

    private float closeX() {
        return width - 6 - PILL_W;
    }

    private float saveX() {
        return closeX() - 5 - PILL_W;
    }

    private float pillY() {
        return (TOPBAR_H - PILL_H) / 2f;
    }

    private static boolean inRect(double mx, double my, float x, float y, float w, float h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private boolean inSidebar(double mx, double my) {
        return my >= TOPBAR_H && mx < sidebarVisibleW();
    }

    private List<Row> sidebarRows() {
        List<Row> rows = new ArrayList<>();
        float x = sidebarVisibleW() - SIDEBAR_W + 6;
        float w = SIDEBAR_W - 12;
        float y = TOPBAR_H + 6 - sidebarScroll;
        for (Category cat : Category.values()) {
            rows.add(new Row(cat, null, x, y, w, 16));
            y += 18;
            if (!collapsed.contains(cat.name())) {
                for (NodeType type : NodeRegistry.inCategory(cat)) {
                    rows.add(new Row(cat, type, x + 6, y, w - 6, 18));
                    y += 20;
                }
            }
            y += 4;
        }
        return rows;
    }

    private float sidebarContentHeight() {
        List<Row> rows = sidebarRows();
        Row last = rows.get(rows.size() - 1);
        return last.y() + last.h() + sidebarScroll + 6 - TOPBAR_H;
    }

    public void paint(Canvas canvas, float mouseX, float mouseY) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;

        long now = System.nanoTime();
        float dt = lastFrameNanos == 0 ? 0f : Math.min(0.1f, (now - lastFrameNanos) / 1.0e9f);
        lastFrameNanos = now;
        float target = sidebarOpen ? 1f : 0f;
        float step = dt / 0.18f;
        sidebarT = sidebarT < target ? Math.min(target, sidebarT + step) : Math.max(target, sidebarT - step);

        live = GraphEvaluator.evaluate(graph);
        unsaved = !Arrays.equals(GraphCodec.encode(graph), savedState);

        drawCanvasArea(canvas);
        drawSidebar(canvas);
        drawTopbar(canvas);
        drawDragGhost(canvas);
    }

    private void drawCanvasArea(Canvas c) {
        c.save();
        c.clipRect(Rect.makeXYWH(0, TOPBAR_H, width, height - TOPBAR_H));
        draw.fillRect(c, 0, TOPBAR_H, width, height - TOPBAR_H, CANVAS_BG);
        drawGrid(c);

        c.save();
        c.translate(panX, panY);
        c.scale(zoom, zoom);
        float phase = WireRenderer.phase(System.currentTimeMillis());
        for (Connection conn : graph.connections()) {
            NodeData from = graph.node(conn.fromNode());
            NodeData to = graph.node(conn.toNode());
            WireRenderer.draw(draw, c, NodeLayout.outputX(from), NodeLayout.portY(from, conn.fromPort()),
                    NodeLayout.inputX(to), NodeLayout.portY(to, conn.toPort()),
                    from.type.outputs().get(conn.fromPort()).type().color(), phase, true);
        }
        if (mode == Mode.WIRE) {
            drawPendingWire(c);
        }
        for (NodeData n : graph.nodes()) {
            NodeRenderer.draw(draw, c, font, graph, n, live.get(n.id), selection.contains(n.id), editor, 1f);
        }
        if (mode == Mode.MARQUEE) {
            float x0 = Math.min(marqueeX, worldX(mouseX));
            float y0 = Math.min(marqueeY, worldY(mouseY));
            float x1 = Math.max(marqueeX, worldX(mouseX));
            float y1 = Math.max(marqueeY, worldY(mouseY));
            draw.fillRect(c, x0, y0, x1 - x0, y1 - y0, 0x223A8EDA);
            draw.strokeRect(c, x0, y0, x1 - x0, y1 - y0, 0xAA5CC8FF, 1f / zoom);
        }
        c.restore();
        c.restore();
    }

    private void drawPendingWire(Canvas c) {
        NodeData anchor = graph.node(wireNode);
        if (anchor == null) {
            return;
        }
        float mx = worldX(mouseX);
        float my = worldY(mouseY);
        PortType type = wireFromOutput ? anchor.type.outputs().get(wirePort).type()
                : anchor.type.inputs().get(wirePort).type();
        float ax = wireFromOutput ? NodeLayout.outputX(anchor) : NodeLayout.inputX(anchor);
        float ay = NodeLayout.portY(anchor, wirePort);
        if (wireFromOutput) {
            WireRenderer.draw(draw, c, ax, ay, mx, my, type.color(), 0f, false);
        } else {
            WireRenderer.draw(draw, c, mx, my, ax, ay, type.color(), 0f, false);
        }
    }

    private void drawGrid(Canvas c) {
        float cell = CELL * zoom;
        boolean showMinor = cell >= 6f;
        boolean showMedium = cell * GROUP >= 6f;
        boolean showMajor = cell * GROUP * GROUP >= 6f;
        if (showMinor) {
            gridLines(c, cell, GRID_MINOR, 1f, showMedium);
        }
        if (showMedium) {
            gridLines(c, cell * GROUP, GRID_MEDIUM, 1f, showMajor);
        }
        if (showMajor) {
            gridLines(c, cell * GROUP * GROUP, GRID_MAJOR, 1.5f, false);
        }
    }

    private void gridLines(Canvas c, float spacing, int color, float stroke, boolean skipGroup) {
        int first = (int) Math.floor(-panX / spacing);
        int last = (int) Math.ceil((width - panX) / spacing);
        for (int i = first; i <= last; i++) {
            if (skipGroup && Math.floorMod(i, GROUP) == 0) {
                continue;
            }
            float x = Math.round(panX + i * spacing);
            draw.line(c, x, TOPBAR_H, x, height, color, stroke, false);
        }
        first = (int) Math.floor((TOPBAR_H - panY) / spacing);
        last = (int) Math.ceil((height - panY) / spacing);
        for (int i = first; i <= last; i++) {
            if (skipGroup && Math.floorMod(i, GROUP) == 0) {
                continue;
            }
            float y = Math.round(panY + i * spacing);
            draw.line(c, 0, y, width, y, color, stroke, false);
        }
    }

    private void drawSidebar(Canvas c) {
        float vis = sidebarVisibleW();
        if (vis > 0.5f) {
            float sx = vis - SIDEBAR_W;
            c.save();
            c.clipRect(Rect.makeXYWH(0, TOPBAR_H, vis, height - TOPBAR_H));
            draw.fillRect(c, sx, TOPBAR_H, SIDEBAR_W, height - TOPBAR_H, PANEL);
            for (Row row : sidebarRows()) {
                if (row.y() + row.h() < TOPBAR_H || row.y() > height) {
                    continue;
                }
                boolean hover = row.contains(mouseX, mouseY) && mode == Mode.NONE;
                draw.fillRRect(c, row.x(), row.y(), row.w(), row.h(), 3, hover ? CARD_HOVER : CARD);
                if (!row.isHeader()) {
                    draw.strokeRRect(c, row.x(), row.y(), row.w(), row.h(), 3, CARD_BORDER, 1f);
                }
                c.save();
                c.clipRRect(RRect.makeXYWH(row.x(), row.y(), row.w(), row.h(), 3), true);
                draw.fillRect(c, row.x(), row.y(), 3, row.h(), row.category().color());
                c.restore();
                if (row.isHeader()) {
                    boolean closed = collapsed.contains(row.category().name());
                    chevron(c, row.x() + 10, row.y() + row.h() / 2f, closed ? 0 : 1, TEXT_DIM);
                    draw.text(c, row.category().title(), titleFont, row.x() + 18, row.y() + row.h() / 2f, TEXT, false);
                } else {
                    draw.text(c, row.type().title(), font, row.x() + 10, row.y() + row.h() / 2f, TEXT, false);
                }
            }
            c.restore();
            draw.line(c, vis, TOPBAR_H, vis, height, PANEL_BORDER, 1f, false);
        }
        drawArrowTab(c);
    }

    private void drawArrowTab(Canvas c) {
        float x = arrowX();
        float y = arrowY();
        boolean hover = inArrow(mouseX, mouseY);
        c.save();
        c.clipRect(Rect.makeXYWH(x, y, ARROW_W + 2, ARROW_H));
        draw.fillRRect(c, x - 6, y, ARROW_W + 6, ARROW_H, 4, hover ? CARD_HOVER : PANEL);
        draw.strokeRRect(c, x - 6, y, ARROW_W + 6, ARROW_H, 4, PANEL_BORDER, 1f);
        c.restore();
        chevron(c, x + ARROW_W / 2f - 1, y + ARROW_H / 2f, sidebarOpen ? 2 : 3, hover ? TEXT : TEXT_DIM);
    }

    private void chevron(Canvas c, float cx, float cy, int dir, int color) {
        float s = 2.6f;
        Point[] pts = switch (dir) {
            case 1 -> new Point[] {new Point(cx - s, cy - s / 2), new Point(cx, cy + s / 2), new Point(cx + s, cy - s / 2)};
            case 2 -> new Point[] {new Point(cx + s / 2, cy - s), new Point(cx - s / 2, cy), new Point(cx + s / 2, cy + s)};
            default -> new Point[] {new Point(cx - s / 2, cy - s), new Point(cx + s / 2, cy), new Point(cx - s / 2, cy + s)};
        };
        try (Path p = Path.makePolygon(pts, false); Paint paint = new Paint()) {
            paint.setAntiAlias(true);
            paint.setMode(PaintMode.STROKE);
            paint.setStrokeWidth(1.6f);
            paint.setStrokeCap(PaintStrokeCap.ROUND);
            paint.setColor(color);
            c.drawPath(p, paint);
        }
    }

    private void drawTopbar(Canvas c) {
        draw.fillRect(c, 0, 0, width, TOPBAR_H, PANEL);
        draw.line(c, 0, TOPBAR_H, width, TOPBAR_H, PANEL_BORDER, 1f, false);

        String title = "Computer";
        String suffix = unsaved ? " - Unsaved *" : "";
        float tw = titleFont.measureTextWidth(title);
        float tx = width / 2f - (tw + titleFont.measureTextWidth(suffix)) / 2f;
        draw.text(c, title, titleFont, tx, TOPBAR_H / 2f, TEXT, false);
        if (unsaved) {
            draw.text(c, suffix, titleFont, tx + tw, TOPBAR_H / 2f, UNSAVED_COLOR, false);
        }

        pill(c, saveX(), "Save", GREEN, GREEN_HOVER);
        pill(c, closeX(), "Close", RED, RED_HOVER);
    }

    private void pill(Canvas c, float x, String label, int color, int hoverColor) {
        float y = pillY();
        boolean hover = inRect(mouseX, mouseY, x, y, PILL_W, PILL_H);
        draw.fillRRect(c, x, y, PILL_W, PILL_H, PILL_H / 2f, Draw.withAlpha(color, hover ? 0.38f : 0.18f));
        draw.strokeRRect(c, x, y, PILL_W, PILL_H, PILL_H / 2f, hover ? hoverColor : color, 1f);
        float tw = font.measureTextWidth(label);
        draw.text(c, label, font, x + PILL_W / 2f - tw / 2f, y + PILL_H / 2f, hoverColor, false);
    }

    private void drawDragGhost(Canvas c) {
        if (mode != Mode.NEW_NODE || dragType == null) {
            return;
        }
        c.save();
        c.translate(mouseX, mouseY);
        c.scale(zoom, zoom);
        NodeData ghost = new NodeData(-1, dragType, -NodeLayout.WIDTH / 2f, -CELL / 2f);
        NodeRenderer.draw(draw, c, font, null, ghost, null, false, null, 0.75f);
        c.restore();
    }

    private NodeData nodeAt(double wx, double wy) {
        List<NodeData> nodes = graph.nodes();
        for (int i = nodes.size() - 1; i >= 0; i--) {
            if (NodeLayout.contains(nodes.get(i), wx, wy)) {
                return nodes.get(i);
            }
        }
        return null;
    }

    public boolean mouseClicked(double mx, double my, int button) {
        if (editor.isActive() && !(button == 0 && clickInActiveField(mx, my))) {
            editor.commit();
        } else if (editor.isActive()) {
            return true;
        }
        if (my < TOPBAR_H) {
            if (button == 0) {
                if (inRect(mx, my, closeX(), pillY(), PILL_W, PILL_H)) {
                    onClose.run();
                } else if (inRect(mx, my, saveX(), pillY(), PILL_W, PILL_H)) {
                    save();
                }
            }
            return true;
        }
        if (button == 0 && inArrow(mx, my)) {
            sidebarOpen = !sidebarOpen;
            return true;
        }
        if (inSidebar(mx, my)) {
            if (button == 0) {
                for (Row row : sidebarRows()) {
                    if (!row.contains(mx, my)) {
                        continue;
                    }
                    if (row.isHeader()) {
                        String name = row.category().name();
                        if (!collapsed.remove(name)) {
                            collapsed.add(name);
                        }
                    } else {
                        mode = Mode.NEW_NODE;
                        dragType = row.type();
                    }
                    break;
                }
            }
            return true;
        }
        if (button == 1 || button == 2) {
            mode = Mode.PAN;
            return true;
        }
        if (button != 0) {
            return false;
        }
        return canvasPressed((float) mx, (float) my);
    }

    private boolean clickInActiveField(double mx, double my) {
        double wx = worldX((float) mx);
        double wy = worldY((float) my);
        for (NodeData n : graph.nodes()) {
            for (int i = 0; i < n.type.fields().size(); i++) {
                if (editor.isEditing(n, i)) {
                    NodeLayout.Box box = NodeLayout.fieldBox(n, i);
                    if (box.contains(wx, wy)) {
                        editor.setCaretAt(font, box, wx);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean canvasPressed(float mx, float my) {
        float wx = worldX(mx);
        float wy = worldY(my);
        boolean shift = shiftDown;
        List<NodeData> nodes = graph.nodes();
        for (int i = nodes.size() - 1; i >= 0; i--) {
            NodeData n = nodes.get(i);
            int out = NodeLayout.outputAt(n, wx, wy);
            if (out >= 0) {
                startWire(n.id, out, true);
                return true;
            }
            int in = NodeLayout.inputAt(n, wx, wy);
            if (in >= 0) {
                Connection existing = graph.connectionTo(n.id, in);
                if (existing != null) {

                    Wiring.disconnect(graph, existing);
                    startWire(existing.fromNode(), existing.fromPort(), true);
                } else {
                    startWire(n.id, in, false);
                }
                return true;
            }
        }
        NodeData hit = nodeAt(wx, wy);
        if (hit != null) {
            int field = NodeLayout.fieldAt(hit, wx, wy);
            if (field >= 0) {
                selection.clear();
                selection.add(hit.id);
                if (hit.type.fields().get(field).type() == PortType.BOOL) {
                    hit.fields[field] = !(Boolean) hit.fields[field];
                } else {
                    editor.begin(hit, field);
                }
                return true;
            }
            clickedNode = hit;
            clickedWasSelected = selection.contains(hit.id);
            if (shift) {
                if (!selection.remove(hit.id)) {
                    selection.add(hit.id);
                }
            } else if (!clickedWasSelected) {
                selection.clear();
                selection.add(hit.id);
            }
            if (selection.contains(hit.id)) {
                graph.bringToFront(hit);
                beginMove(wx, wy);
            }
            return true;
        }
        marqueeBase.clear();
        if (shift) {
            marqueeBase.addAll(selection);
        } else {
            selection.clear();
        }
        marqueeX = wx;
        marqueeY = wy;
        mode = Mode.MARQUEE;
        return true;
    }

    private void beginMove(float wx, float wy) {
        mode = Mode.MOVE;
        moved = false;
        moveStartX = wx;
        moveStartY = wy;
        moveOrigins.clear();
        for (int id : selection) {
            NodeData n = graph.node(id);
            if (n != null) {
                moveOrigins.put(id, new float[] {n.x, n.y});
            }
        }
    }

    private void startWire(int node, int port, boolean fromOutput) {
        mode = Mode.WIRE;
        wireNode = node;
        wirePort = port;
        wireFromOutput = fromOutput;
    }

    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        mouseX = (float) mx;
        mouseY = (float) my;
        switch (mode) {
            case PAN -> {
                panX += (float) dx;
                panY += (float) dy;
            }
            case MOVE -> {
                float ddx = worldX((float) mx) - moveStartX;
                float ddy = worldY((float) my) - moveStartY;
                if (!moved && Math.abs(ddx) + Math.abs(ddy) < 2f / zoom) {
                    break;
                }
                moved = true;
                for (var e : moveOrigins.entrySet()) {
                    NodeData n = graph.node(e.getKey());
                    if (n != null) {
                        n.x = snap(e.getValue()[0] + ddx);
                        n.y = snap(e.getValue()[1] + ddy);
                    }
                }
            }
            case MARQUEE -> updateMarquee();
            default -> {
            }
        }
        return mode != Mode.NONE;
    }

    private void updateMarquee() {
        float x0 = Math.min(marqueeX, worldX(mouseX));
        float y0 = Math.min(marqueeY, worldY(mouseY));
        float x1 = Math.max(marqueeX, worldX(mouseX));
        float y1 = Math.max(marqueeY, worldY(mouseY));
        selection.clear();
        selection.addAll(marqueeBase);
        for (NodeData n : graph.nodes()) {
            if (NodeLayout.intersects(n, x0, y0, x1, y1)) {
                selection.add(n.id);
            }
        }
    }

    public boolean mouseReleased(double mx, double my, int button) {
        float wx = worldX((float) mx);
        float wy = worldY((float) my);
        switch (mode) {
            case NEW_NODE -> {
                if (my > TOPBAR_H && mx > sidebarVisibleW()) {
                    NodeData placed = graph.add(dragType, snap(wx - NodeLayout.WIDTH / 2f), snap(wy - CELL / 2f));
                    selection.clear();
                    selection.add(placed.id);
                }
            }
            case WIRE -> finishWire(wx, wy);
            case MOVE -> {
                if (!moved && clickedNode != null && !shiftDown && clickedWasSelected) {
                    selection.clear();
                    selection.add(clickedNode.id);
                }
            }
            default -> {
            }
        }
        boolean was = mode != Mode.NONE;
        mode = Mode.NONE;
        dragType = null;
        clickedNode = null;
        return was;
    }

    private void finishWire(float wx, float wy) {
        List<NodeData> nodes = graph.nodes();
        for (int i = nodes.size() - 1; i >= 0; i--) {
            NodeData n = nodes.get(i);
            if (wireFromOutput) {
                int in = NodeLayout.inputAt(n, wx, wy);
                if (in >= 0) {
                    Wiring.connect(graph, wireNode, wirePort, n.id, in);
                    return;
                }
            } else {
                int out = NodeLayout.outputAt(n, wx, wy);
                if (out >= 0) {
                    Wiring.connect(graph, n.id, out, wireNode, wirePort);
                    return;
                }
            }
        }
    }

    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        if (my < TOPBAR_H) {
            return false;
        }
        if (inSidebar(mx, my)) {
            float max = Math.max(0, sidebarContentHeight() - (height - TOPBAR_H));
            sidebarScroll = Math.max(0, Math.min(max, sidebarScroll - (float) scrollY * 16f));
            return true;
        }
        float next = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom * (float) Math.pow(1.12, scrollY)));
        panX = (float) mx - (((float) mx - panX) * next / zoom);
        panY = (float) my - (((float) my - panY) * next / zoom);
        zoom = next;
        return true;
    }

    private boolean shiftDown;

    public boolean keyPressed(int key, int modifiers) {
        if (editor.isActive()) {
            return editor.keyPressed(key, modifiers);
        }
        if (key == KEY_DELETE || key == KEY_BACKSPACE) {
            if (!selection.isEmpty()) {
                for (int id : new ArrayList<>(selection)) {
                    NodeData n = graph.node(id);
                    if (n != null) {
                        graph.remove(n);
                    }
                }
                selection.clear();
                return true;
            }
        }
        return false;
    }

    public void setShiftDown(boolean down) {
        shiftDown = down;
    }

    public boolean charTyped(char c) {
        return editor.charTyped(c);
    }

    private void save() {
        editor.commit();
        byte[] data = GraphCodec.encode(graph);
        onSave.accept(data);
        savedState = data;
    }
}
