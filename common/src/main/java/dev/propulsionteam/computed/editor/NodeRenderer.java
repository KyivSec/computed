package dev.propulsionteam.computed.editor;

import static dev.propulsionteam.computed.editor.EditorTheme.*;

import dev.propulsionteam.computed.graph.Connection;
import dev.propulsionteam.computed.graph.Graph;
import dev.propulsionteam.computed.graph.NodeData;
import dev.propulsionteam.computed.graph.NodeType;
import dev.propulsionteam.computed.graph.NodeValues;
import dev.propulsionteam.computed.graph.PortType;
import io.github.humbleui.skija.Canvas;
import io.github.humbleui.skija.Font;
import io.github.humbleui.types.RRect;
import io.github.humbleui.types.Rect;

final class NodeRenderer {
    private static final int BOX = 0xFF14161A;
    private static final int GOOD = 0xFF7BE08A;
    private static final int BAD = 0xFFE5606E;

    private NodeRenderer() {}

    static void draw(Draw d, Canvas c, Font font, Graph graph, NodeData n, NodeValues live, boolean selected,
            FieldEditor editor, float alpha) {
        NodeType type = n.type;
        float w = NodeLayout.WIDTH;
        float h = NodeLayout.height(type);
        float pad = NodeLayout.PAD;
        float r = NODE_RADIUS;

        d.shadow(c, n.x, n.y + 2, w, h, r, Draw.withAlpha(NODE_SHADOW, alpha));
        d.fillRRect(c, n.x, n.y, w, h, r, Draw.withAlpha(NODE_BODY, alpha));
        c.save();
        c.clipRRect(RRect.makeXYWH(n.x, n.y, w, h, r), true);
        d.fillRect(c, n.x, n.y, w, CELL, Draw.withAlpha(type.category().color(), alpha));
        c.restore();
        d.text(c, type.title(), font, n.x + pad, n.y + CELL / 2f, Draw.withAlpha(0xFFFFFFFF, alpha), false);

        int text = Draw.withAlpha(NODE_TEXT, alpha);
        for (int i = 0; i < type.inputs().size(); i++) {
            float y = NodeLayout.portY(n, i);
            port(d, c, NodeLayout.inputX(n), y, type.inputs().get(i).type(),
                    graph != null && graph.connectionTo(n.id, i) != null, alpha);
            d.text(c, type.inputs().get(i).name(), font, n.x + pad, y, text, false);
        }
        for (int i = 0; i < type.outputs().size(); i++) {
            float y = NodeLayout.portY(n, i);
            port(d, c, NodeLayout.outputX(n), y, type.outputs().get(i).type(), hasOutputWire(graph, n, i), alpha);
            d.text(c, type.outputs().get(i).name(), font, n.x + w - pad, y, text, true);
        }
        for (int i = 0; i < type.fields().size(); i++) {
            d.text(c, type.fields().get(i).name(), font, n.x + pad, NodeLayout.fieldCenterY(n, i), text, false);
            field(d, c, font, n, i, editor, alpha);
        }
        if (type.isView()) {
            NodeLayout.Box box = NodeLayout.viewBox(n);
            d.fillRRect(c, box.x(), box.y(), box.w(), box.h(), 1.5f, Draw.withAlpha(BOX, alpha));
            Object value = live == null ? null : live.inputs()[0];
            PortType pt = type.inputs().get(0).type();
            String shown = value == null ? "-" : pt.format(value);
            clippedText(d, c, font, box, shown, valueColor(pt, value, alpha), box.x() + 4);
        }
        d.strokeRRect(c, n.x, n.y, w, h, r, selected ? NODE_SELECTED : Draw.withAlpha(NODE_BORDER, alpha),
                selected ? 1.5f : 1f);
    }

    private static boolean hasOutputWire(Graph graph, NodeData n, int port) {
        if (graph == null) {
            return false;
        }
        for (Connection conn : graph.connections()) {
            if (conn.fromNode() == n.id && conn.fromPort() == port) {
                return true;
            }
        }
        return false;
    }

    private static int valueColor(PortType type, Object value, float alpha) {
        int color = NODE_TEXT;
        if (value instanceof Boolean b) {
            color = b ? GOOD : BAD;
        } else if (value != null) {
            color = 0xFFFFFFFF;
        }
        return Draw.withAlpha(color, alpha);
    }

    private static void field(Draw d, Canvas c, Font font, NodeData n, int index, FieldEditor editor, float alpha) {
        NodeLayout.Box box = NodeLayout.fieldBox(n, index);
        PortType type = n.type.fields().get(index).type();
        boolean editing = editor != null && editor.isEditing(n, index);
        d.fillRRect(c, box.x(), box.y(), box.w(), box.h(), 1.5f, Draw.withAlpha(BOX, alpha));
        if (editing) {
            d.strokeRRect(c, box.x(), box.y(), box.w(), box.h(), 1.5f, ACCENT, 1f);
            float offset = editor.scrollOffset(font, box);
            c.save();
            c.clipRect(Rect.makeXYWH(box.x() + 1, box.y() + 1, box.w() - 2, box.h() - 2));
            float left = box.x() + 3 + offset;
            String text = editor.text();
            if (editor.selStart() != editor.selEnd()) {
                float a = font.measureTextWidth(text.substring(0, editor.selStart()));
                float b = font.measureTextWidth(text.substring(0, editor.selEnd()));
                d.fillRect(c, left + a, box.y() + 2, b - a, box.h() - 4, 0x663A8EDA);
            }
            d.text(c, text, font, left, box.y() + box.h() / 2f, 0xFFFFFFFF, false);
            float cx = left + font.measureTextWidth(text.substring(0, editor.caret()));
            d.fillRect(c, cx, box.y() + 2, 1f, box.h() - 4, 0xFFFFFFFF);
            c.restore();
            return;
        }
        Object value = n.fields[index];
        clippedText(d, c, font, box, type.format(value), valueColor(type, value, alpha), box.x() + 4);
    }

    private static void clippedText(Draw d, Canvas c, Font font, NodeLayout.Box box, String text, int color, float x) {
        c.save();
        c.clipRect(Rect.makeXYWH(box.x() + 1, box.y(), box.w() - 2, box.h()));
        d.text(c, text, font, x, box.y() + box.h() / 2f, color, false);
        c.restore();
    }

    static void port(Draw d, Canvas c, float x, float y, PortType type, boolean connected, float alpha) {
        int color = Draw.withAlpha(type.color(), alpha);
        if (connected) {
            d.circle(c, x, y, 3.5f, color, false, 0);
        } else {
            d.circle(c, x, y, 3.5f, Draw.withAlpha(NODE_BODY, alpha), false, 0);
            d.circle(c, x, y, 3.2f, color, true, 1.2f);
        }
    }
}
