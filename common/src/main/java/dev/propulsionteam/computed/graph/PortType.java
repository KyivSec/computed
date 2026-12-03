package dev.propulsionteam.computed.graph;

import java.util.Locale;

public enum PortType {
    NUMBER(0xFF4FD1C5, 0.0),
    BOOL(0xFFE5606E, false),
    TEXT(0xFFD27BE8, "");

    public static final int MAX_TEXT = 200;

    private final int color;
    private final Object defaultValue;

    PortType(int color, Object defaultValue) {
        this.color = color;
        this.defaultValue = defaultValue;
    }

    public int color() {
        return color;
    }

    public Object defaultValue() {
        return defaultValue;
    }

    public boolean isValid(Object value) {
        return switch (this) {
            case NUMBER -> value instanceof Double;
            case BOOL -> value instanceof Boolean;
            case TEXT -> value instanceof String;
        };
    }

    public String format(Object value) {
        if (value instanceof Double d) {
            if (d == Math.rint(d) && Math.abs(d) < 1e15) {
                return Long.toString((long) (double) d);
            }
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                return d.toString();
            }
            String s = String.format(Locale.ROOT, "%.6f", d);
            s = s.replaceAll("0+$", "");
            return s.endsWith(".") ? s.substring(0, s.length() - 1) : s;
        }
        return String.valueOf(value);
    }

    public Object parse(String text, Object fallback) {
        switch (this) {
            case NUMBER:
                try {
                    double d = Double.parseDouble(text.trim());
                    return Double.isNaN(d) || Double.isInfinite(d) ? fallback : (Object) d;
                } catch (NumberFormatException e) {
                    return fallback;
                }
            case BOOL:
                return "true".equalsIgnoreCase(text.trim()) ? Boolean.TRUE
                        : "false".equalsIgnoreCase(text.trim()) ? Boolean.FALSE : fallback;
            default:
                return text.length() > MAX_TEXT ? text.substring(0, MAX_TEXT) : text;
        }
    }
}
