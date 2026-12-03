package dev.propulsionteam.computed.graph.nodes.displays;

import static dev.propulsionteam.computed.graph.PortType.*;

import dev.propulsionteam.computed.graph.Category;
import dev.propulsionteam.computed.graph.NodeType;

public final class NumberViewNode extends NodeType {
    public NumberViewNode() {
        super("number_view", "Number View", Category.DISPLAYS);
        view(NUMBER);
    }
}
