package dev.propulsionteam.computed.editor;

import static dev.propulsionteam.computed.editor.EditorTheme.CELL;

import dev.propulsionteam.computed.graph.NodeData;
import dev.propulsionteam.computed.graph.NodeType;

final class NodeLayout {
    static final float WIDTH = CELL * 10;

    static final float PAD = 8f;
    static final float FIELD_BOX_X = 56f;
    static final float PORT_HIT = 7f;

    record Box(float x, float y, float w, float h) {
        boolean contains(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    private NodeLayout() {}

    static int portRows(NodeType t) {
        return Math.max(t.inputs().size(), t.outputs().size());
    }

    static float height(NodeType t) {
        return CELL * (1 + portRows(t) + t.fields().size() + (t.isView() ? 1 : 0));
    }

    static boolean contains(NodeData n, double px, double py) {
        return px >= n.x && px < n.x + WIDTH && py >= n.y && py < n.y + height(n.type);
    }

    static boolean intersects(NodeData n, float x0, float y0, float x1, float y1) {
        return n.x < x1 && n.x + WIDTH > x0 && n.y < y1 && n.y + height(n.type) > y0;
    }

    static float rowCenter(NodeData n, int row) {
        return n.y + CELL * (1 + row) + CELL / 2f;
    }

    static float inputX(NodeData n) {
        return n.x;
    }

    static float outputX(NodeData n) {
        return n.x + WIDTH;
    }

    static float portY(NodeData n, int port) {
        return rowCenter(n, port);
    }

    static Box fieldBox(NodeData n, int field) {
        float top = n.y + CELL * (1 + portRows(n.type) + field);
        return new Box(n.x + FIELD_BOX_X, top + 2, WIDTH - FIELD_BOX_X - PAD, CELL - 4);
    }

    static float fieldCenterY(NodeData n, int field) {
        return n.y + CELL * (1 + portRows(n.type) + field) + CELL / 2f;
    }

    static Box viewBox(NodeData n) {
        float top = n.y + CELL * (1 + portRows(n.type) + n.type.fields().size());
        return new Box(n.x + PAD, top + 2, WIDTH - PAD * 2, CELL - 4);
    }

    static float viewCenterY(NodeData n) {
        return n.y + CELL * (1 + portRows(n.type) + n.type.fields().size()) + CELL / 2f;
    }

    static int inputAt(NodeData n, double px, double py) {
        for (int i = 0; i < n.type.inputs().size(); i++) {
            if (Math.hypot(px - inputX(n), py - portY(n, i)) <= PORT_HIT) {
                return i;
            }
        }
        return -1;
    }

    static int outputAt(NodeData n, double px, double py) {
        for (int i = 0; i < n.type.outputs().size(); i++) {
            if (Math.hypot(px - outputX(n), py - portY(n, i)) <= PORT_HIT) {
                return i;
            }
        }
        return -1;
    }

    static int fieldAt(NodeData n, double px, double py) {
        for (int i = 0; i < n.type.fields().size(); i++) {
            if (fieldBox(n, i).contains(px, py)) {
                return i;
            }
        }
        return -1;
    }
}
