package dev.propulsionteam.computed.graph.nodes.math;

import static dev.propulsionteam.computed.graph.PortType.*;

import dev.propulsionteam.computed.graph.Category;
import dev.propulsionteam.computed.graph.NodeIO;
import dev.propulsionteam.computed.graph.NodeType;

public final class SubtractNode extends NodeType {
    public SubtractNode() {
        super("subtract", "Subtract", Category.MATH);
        input("a", NUMBER);
        input("b", NUMBER);
        output("result", NUMBER);
    }

    @Override
    protected void evaluate(NodeIO io) {
        io.set(0, io.number(0) - io.number(1));
    }
}
