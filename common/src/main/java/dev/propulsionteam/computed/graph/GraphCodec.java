package dev.propulsionteam.computed.graph;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public final class GraphCodec {
    private static final int VERSION = 1;
    public static final int MAX_NODES = 512;
    public static final int MAX_CONNECTIONS = 2048;

    private GraphCodec() {}

    public static byte[] encode(Graph graph) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            out.writeByte(VERSION);
            out.writeInt(graph.nodes().size());
            for (NodeData n : graph.nodes()) {
                out.writeInt(n.id);
                out.writeUTF(n.type.id());
                out.writeFloat(n.x);
                out.writeFloat(n.y);
                for (int i = 0; i < n.fields.length; i++) {
                    switch (n.type.fields().get(i).type()) {
                        case NUMBER -> out.writeDouble((Double) n.fields[i]);
                        case BOOL -> out.writeBoolean((Boolean) n.fields[i]);
                        case TEXT -> out.writeUTF((String) n.fields[i]);
                    }
                }
            }
            out.writeInt(graph.connections().size());
            for (Connection c : graph.connections()) {
                out.writeInt(c.fromNode());
                out.writeInt(c.fromPort());
                out.writeInt(c.toNode());
                out.writeInt(c.toPort());
            }
            return bytes.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public static Graph decode(byte[] data) throws IOException {
        Graph graph = new Graph();
        if (data == null || data.length == 0) {
            return graph;
        }
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(data));
        if (in.readByte() != VERSION) {
            throw new IOException("Unsupported graph version");
        }
        int nodeCount = in.readInt();
        if (nodeCount < 0 || nodeCount > MAX_NODES) {
            throw new IOException("Too many nodes");
        }
        for (int i = 0; i < nodeCount; i++) {
            int id = in.readInt();
            NodeType type = NodeRegistry.get(in.readUTF());
            if (type == null || id <= 0 || graph.node(id) != null) {
                throw new IOException("Invalid node");
            }
            float x = in.readFloat();
            float y = in.readFloat();
            if (!Float.isFinite(x) || !Float.isFinite(y)) {
                throw new IOException("Invalid position");
            }
            NodeData node = graph.add(id, type, x, y);
            for (int f = 0; f < node.fields.length; f++) {
                node.fields[f] = switch (type.fields().get(f).type()) {
                    case NUMBER -> {
                        double d = in.readDouble();
                        if (Double.isNaN(d) || Double.isInfinite(d)) {
                            throw new IOException("Invalid number");
                        }
                        yield d;
                    }
                    case BOOL -> in.readBoolean();
                    case TEXT -> {
                        String s = in.readUTF();
                        if (s.length() > PortType.MAX_TEXT) {
                            throw new IOException("Text too long");
                        }
                        yield s;
                    }
                };
            }
        }
        int connectionCount = in.readInt();
        if (connectionCount < 0 || connectionCount > MAX_CONNECTIONS) {
            throw new IOException("Too many connections");
        }
        for (int i = 0; i < connectionCount; i++) {
            if (!Wiring.connect(graph, in.readInt(), in.readInt(), in.readInt(), in.readInt())) {
                throw new IOException("Invalid connection");
            }
        }
        return graph;
    }
}
