package dev.propulsionteam.computed.graph;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class GraphEvaluator {
    private GraphEvaluator() {}

    public static Map<Integer, NodeValues> evaluate(Graph graph) {
        Map<Integer, NodeValues> done = new HashMap<>();
        Set<Integer> visiting = new HashSet<>();
        for (NodeData node : graph.nodes()) {
            resolve(graph, node, done, visiting);
        }
        return done;
    }

    private static NodeValues resolve(Graph graph, NodeData node, Map<Integer, NodeValues> done, Set<Integer> visiting) {
        NodeValues known = done.get(node.id);
        if (known != null) {
            return known;
        }
        if (!visiting.add(node.id)) {
            return null;
        }
        List<NodeType.Port> ins = node.type.inputs();
        Object[] in = new Object[ins.size()];
        for (int i = 0; i < in.length; i++) {
            Object value = null;
            Connection c = graph.connectionTo(node.id, i);
            if (c != null) {
                NodeData source = graph.node(c.fromNode());
                NodeValues sv = source == null ? null : resolve(graph, source, done, visiting);
                if (sv != null) {
                    value = sv.outputs()[c.fromPort()];
                }
            }
            in[i] = value != null ? value : ins.get(i).type().defaultValue();
        }
        List<NodeType.Port> outs = node.type.outputs();
        Object[] out = new Object[outs.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = outs.get(i).type().defaultValue();
        }
        node.type.run(new NodeIO(in, node.fields, out));
        visiting.remove(node.id);
        NodeValues values = new NodeValues(in, out);
        done.put(node.id, values);
        return values;
    }
}
