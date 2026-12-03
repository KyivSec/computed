package dev.propulsionteam.computed.graph.nodes.displays;

import static dev.propulsionteam.computed.graph.PortType.*;

import dev.propulsionteam.computed.graph.Category;
import dev.propulsionteam.computed.graph.NodeType;

public final class BoolViewNode extends NodeType {
    public BoolViewNode() {
        super("bool_view", "Bool View", Category.DISPLAYS);
        view(BOOL);
    }
}
