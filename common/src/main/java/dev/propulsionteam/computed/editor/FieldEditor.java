package dev.propulsionteam.computed.editor;

import dev.propulsionteam.computed.graph.NodeData;
import dev.propulsionteam.computed.graph.PortType;
import io.github.humbleui.skija.Font;

final class FieldEditor {
    private static final int ENTER = 257;
    private static final int KP_ENTER = 335;
    private static final int ESCAPE = 256;
    private static final int BACKSPACE = 259;
    private static final int DELETE = 261;
    private static final int RIGHT = 262;
    private static final int LEFT = 263;
    private static final int HOME = 268;
    private static final int END = 269;
    private static final int KEY_A = 65;
    private static final int MOD_SHIFT = 1;
    private static final int MOD_CTRL = 2;

    private NodeData node;
    private int field;
    private final StringBuilder text = new StringBuilder();
    private int caret;
    private int anchor;

    boolean isActive() {
        return node != null;
    }

    boolean isEditing(NodeData n, int f) {
        return node == n && field == f;
    }

    String text() {
        return text.toString();
    }

    int selStart() {
        return Math.min(caret, anchor);
    }

    int selEnd() {
        return Math.max(caret, anchor);
    }

    int caret() {
        return caret;
    }

    void begin(NodeData n, int f) {
        node = n;
        field = f;
        text.setLength(0);
        text.append(n.type.fields().get(f).type().format(n.fields[f]));
        anchor = 0;
        caret = text.length();
    }

    void commit() {
        if (node != null) {
            PortType type = node.type.fields().get(field).type();
            node.fields[field] = type.parse(text.toString(), node.fields[field]);
        }
        node = null;
    }

    void cancel() {
        node = null;
    }

    void setCaretAt(Font font, NodeLayout.Box box, double px) {
        float left = box.x() + 3f;
        float offset = scrollOffset(font, box);
        double local = px - (left + offset);
        int best = 0;
        double bestDistance = Double.MAX_VALUE;
        for (int i = 0; i <= text.length(); i++) {
            double d = Math.abs(font.measureTextWidth(text.substring(0, i)) - local);
            if (d < bestDistance) {
                bestDistance = d;
                best = i;
            }
        }
        caret = best;
        anchor = best;
    }

    float scrollOffset(Font font, NodeLayout.Box box) {
        float caretPx = font.measureTextWidth(text.substring(0, Math.min(caret, text.length())));
        return Math.min(0f, box.w() - 7f - caretPx - 2f);
    }

    boolean charTyped(char c) {
        if (node == null || c < 32 || c == 127) {
            return false;
        }
        PortType type = node.type.fields().get(field).type();
        if (type == PortType.NUMBER && "0123456789+-.eE".indexOf(c) < 0) {
            return true;
        }
        replaceSelection(String.valueOf(c));
        return true;
    }

    boolean keyPressed(int key, int mods) {
        if (node == null) {
            return false;
        }
        boolean shift = (mods & MOD_SHIFT) != 0;
        switch (key) {
            case ENTER, KP_ENTER -> commit();
            case ESCAPE -> cancel();
            case BACKSPACE -> {
                if (selStart() != selEnd()) {
                    replaceSelection("");
                } else if (caret > 0) {
                    text.deleteCharAt(--caret);
                    anchor = caret;
                }
            }
            case DELETE -> {
                if (selStart() != selEnd()) {
                    replaceSelection("");
                } else if (caret < text.length()) {
                    text.deleteCharAt(caret);
                }
            }
            case LEFT -> move(Math.max(0, caret - 1), shift);
            case RIGHT -> move(Math.min(text.length(), caret + 1), shift);
            case HOME -> move(0, shift);
            case END -> move(text.length(), shift);
            case KEY_A -> {
                if ((mods & MOD_CTRL) != 0) {
                    anchor = 0;
                    caret = text.length();
                }
            }
            default -> {
            }
        }
        return true;
    }

    private void move(int to, boolean extend) {
        caret = to;
        if (!extend) {
            anchor = to;
        }
    }

    private void replaceSelection(String insert) {
        int a = selStart();
        int b = selEnd();
        text.replace(a, b, insert);
        if (text.length() > PortType.MAX_TEXT) {
            text.setLength(PortType.MAX_TEXT);
        }
        caret = Math.min(a + insert.length(), text.length());
        anchor = caret;
    }
}
