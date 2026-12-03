package dev.propulsionteam.computed.graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Graph {
    private final List<NodeData> nodes = new ArrayList<>();
    private final List<Connection> connections = new ArrayList<>();
    private int nextId = 1;

    public List<NodeData> nodes() {
        return Collections.unmodifiableList(nodes);
    }

    public List<Connection> connections() {
        return Collections.unmodifiableList(connections);
    }

    public NodeData add(NodeType type, float x, float y) {
        return add(nextId, type, x, y);
    }

    NodeData add(int id, NodeType type, float x, float y) {
        NodeData node = new NodeData(id, type, x, y);
        nodes.add(node);
        nextId = Math.max(nextId, id + 1);
        return node;
    }

    public NodeData node(int id) {
        for (NodeData n : nodes) {
            if (n.id == id) {
                return n;
            }
        }
        return null;
    }

    public void remove(NodeData node) {
        nodes.remove(node);
        connections.removeIf(c -> c.fromNode() == node.id || c.toNode() == node.id);
    }

    public Connection connectionTo(int node, int inputPort) {
        for (Connection c : connections) {
            if (c.toNode() == node && c.toPort() == inputPort) {
                return c;
            }
        }
        return null;
    }

    public void bringToFront(NodeData node) {
        if (nodes.remove(node)) {
            nodes.add(node);
        }
    }

    List<Connection> mutableConnections() {
        return connections;
    }
}
