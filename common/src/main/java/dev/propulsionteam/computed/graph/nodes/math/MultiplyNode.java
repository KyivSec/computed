package dev.propulsionteam.computed.graph.nodes.math;

import static dev.propulsionteam.computed.graph.PortType.*;

import dev.propulsionteam.computed.graph.Category;
import dev.propulsionteam.computed.graph.NodeIO;
import dev.propulsionteam.computed.graph.NodeType;

public final class MultiplyNode extends NodeType {
    public MultiplyNode() {
        super("multiply", "Multiply", Category.MATH);
        input("a", NUMBER);
        input("b", NUMBER);
        output("result", NUMBER);
    }

    @Override
    protected void evaluate(NodeIO io) {
        io.set(0, io.number(0) * io.number(1));
    }
}
