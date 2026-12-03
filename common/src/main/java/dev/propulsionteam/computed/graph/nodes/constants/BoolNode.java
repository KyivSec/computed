package dev.propulsionteam.computed.graph.nodes.constants;

import static dev.propulsionteam.computed.graph.PortType.*;

import dev.propulsionteam.computed.graph.Category;
import dev.propulsionteam.computed.graph.NodeType;

public final class BoolNode extends NodeType {
    public BoolNode() {
        super("bool", "Bool", Category.CONSTANTS);
        constant(BOOL);
    }
}
