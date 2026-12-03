package dev.propulsionteam.computed.graph.nodes.constants;

import static dev.propulsionteam.computed.graph.PortType.*;

import dev.propulsionteam.computed.graph.Category;
import dev.propulsionteam.computed.graph.NodeType;

public final class TextNode extends NodeType {
    public TextNode() {
        super("text", "Text", Category.CONSTANTS);
        constant(TEXT);
    }
}
