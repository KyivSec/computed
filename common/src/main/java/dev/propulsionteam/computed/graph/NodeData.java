package dev.propulsionteam.computed.graph;

public final class NodeData {
    public final int id;
    public final NodeType type;
    public float x;
    public float y;
    public final Object[] fields;

    public NodeData(int id, NodeType type, float x, float y) {
        this.id = id;
        this.type = type;
        this.x = x;
        this.y = y;
        this.fields = new Object[type.fields().size()];
        for (int i = 0; i < fields.length; i++) {
            fields[i] = type.fields().get(i).defaultValue();
        }
    }
}
