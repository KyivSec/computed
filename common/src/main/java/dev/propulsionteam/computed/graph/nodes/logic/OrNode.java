package dev.propulsionteam.computed.graph.nodes.logic;

import static dev.propulsionteam.computed.graph.PortType.*;

import dev.propulsionteam.computed.graph.Category;
import dev.propulsionteam.computed.graph.NodeIO;
import dev.propulsionteam.computed.graph.NodeType;

public final class OrNode extends NodeType {
    public OrNode() {
        super("or", "Or", Category.LOGIC);
        input("a", BOOL);
        input("b", BOOL);
        output("result", BOOL);
    }

    @Override
    protected void evaluate(NodeIO io) {
        io.set(0, io.bool(0) || io.bool(1));
    }
}
