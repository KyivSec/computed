package dev.propulsionteam.computed.graph.nodes.displays;

import static dev.propulsionteam.computed.graph.PortType.*;

import dev.propulsionteam.computed.graph.Category;
import dev.propulsionteam.computed.graph.NodeType;

public final class TextViewNode extends NodeType {
    public TextViewNode() {
        super("text_view", "Text View", Category.DISPLAYS);
        view(TEXT);
    }
}
