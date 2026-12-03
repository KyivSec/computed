package dev.propulsionteam.computed.graph.nodes.constants;

import static dev.propulsionteam.computed.graph.PortType.*;

import dev.propulsionteam.computed.graph.Category;
import dev.propulsionteam.computed.graph.NodeType;

public final class NumberNode extends NodeType {
    public NumberNode() {
        super("number", "Number", Category.CONSTANTS);
        constant(NUMBER);
    }
}
