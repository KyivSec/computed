package dev.propulsionteam.computed.graph.nodes.logic;

import static dev.propulsionteam.computed.graph.PortType.*;

import dev.propulsionteam.computed.graph.Category;
import dev.propulsionteam.computed.graph.NodeIO;
import dev.propulsionteam.computed.graph.NodeType;

public final class EqualNode extends NodeType {
    public EqualNode() {
        super("equal", "Equal", Category.LOGIC);
        input("a", NUMBER);
        input("b", NUMBER);
        output("result", BOOL);
    }

    @Override
    protected void evaluate(NodeIO io) {
        io.set(0, io.number(0) == io.number(1));
    }
}
