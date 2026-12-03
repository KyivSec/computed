package dev.propulsionteam.computed.graph;

public final class Wiring {
    private Wiring() {}

    public static boolean canConnect(Graph graph, int fromNode, int fromPort, int toNode, int toPort) {
        NodeData from = graph.node(fromNode);
        NodeData to = graph.node(toNode);
        if (from == null || to == null || fromNode == toNode) {
            return false;
        }
        if (fromPort < 0 || fromPort >= from.type.outputs().size()
                || toPort < 0 || toPort >= to.type.inputs().size()) {
            return false;
        }
        if (from.type.outputs().get(fromPort).type() != to.type.inputs().get(toPort).type()) {
            return false;
        }
        return !reaches(graph, toNode, fromNode, 0);
    }

    public static boolean connect(Graph graph, int fromNode, int fromPort, int toNode, int toPort) {
        if (!canConnect(graph, fromNode, fromPort, toNode, toPort)) {
            return false;
        }
        Connection existing = graph.connectionTo(toNode, toPort);
        if (existing != null) {
            graph.mutableConnections().remove(existing);
        }
        graph.mutableConnections().add(new Connection(fromNode, fromPort, toNode, toPort));
        return true;
    }

    public static void disconnect(Graph graph, Connection connection) {
        graph.mutableConnections().remove(connection);
    }

    private static boolean reaches(Graph graph, int start, int target, int depth) {
        if (start == target) {
            return true;
        }
        if (depth > 4096) {
            return true;
        }
        for (Connection c : graph.connections()) {
            if (c.fromNode() == start && reaches(graph, c.toNode(), target, depth + 1)) {
                return true;
            }
        }
        return false;
    }
}
