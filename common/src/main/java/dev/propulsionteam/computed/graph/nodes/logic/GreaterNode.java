package dev.propulsionteam.computed.graph.nodes.logic;

import static dev.propulsionteam.computed.graph.PortType.*;

import dev.propulsionteam.computed.graph.Category;
import dev.propulsionteam.computed.graph.NodeIO;
import dev.propulsionteam.computed.graph.NodeType;

public final class GreaterNode extends NodeType {
    public GreaterNode() {
        super("greater", ">", Category.LOGIC);
        input("a", NUMBER);
        input("b", NUMBER);
        output("result", BOOL);
    }

    @Override
    protected void evaluate(NodeIO io) {
        io.set(0, io.number(0) > io.number(1));
    }
}
