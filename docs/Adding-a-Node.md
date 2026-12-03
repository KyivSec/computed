# Adding a Node

Two steps: write the class, list it in `NodeRegistry`. There is nothing else to wire: the sidebar entry, header
colour, ports, wiring, saving and live preview all come from the declaration.

## 1. Write the class

Put it in `common/src/main/java/dev/propulsionteam/computed/graph/nodes/<category>/`, one node per file.

### A computing node

```java
package dev.propulsionteam.computed.graph.nodes.math;

import static dev.propulsionteam.computed.graph.PortType.*;

import dev.propulsionteam.computed.graph.Category;
import dev.propulsionteam.computed.graph.NodeIO;
import dev.propulsionteam.computed.graph.NodeType;

public final class AddNode extends NodeType {
    public AddNode() {
        super("add", "Add", Category.MATH);
        input("a", NUMBER);
        input("b", NUMBER);
        output("result", NUMBER);
    }

    @Override
    protected void evaluate(NodeIO io) {
        io.set(0, io.number(0) + io.number(1));
    }
}
```

### A constant (no logic)

```java
public final class NumberNode extends NodeType {
    public NumberNode() {
        super("number", "Number", Category.CONSTANTS);
        constant(NUMBER);
    }
}
```

### A display (no logic)

```java
public final class NumberViewNode extends NodeType {
    public NumberViewNode() {
        super("number_view", "Number View", Category.DISPLAYS);
        view(NUMBER);
    }
}
```

## 2. Register it

Add one line to the static block in `graph/NodeRegistry.java`:

```java
register(new AddNode());
```

Order in the list is the order in the sidebar within its category.

## Rules and gotchas

- **Id is permanent.** It is stored in save files. Renaming or removing an id makes saved graphs that use it fail to
  load (the codec rejects unknown types).
- **No Minecraft imports** in node classes. They live in `common/`.
- **Keep `evaluate` pure.** It runs every frame in the editor preview and must not depend on or change outside state.
- **Guard impossible maths.** Divide returns `0` on a zero divisor; do the same for anything that could produce
  `NaN` or infinity, as the codec rejects non-finite saved numbers.
- Declared port order is the port index used in `evaluate` and in saved connections. Reordering ports of an
  existing node breaks saved graphs; add new ports at the end or use a new id.
- Changing a field or port **type** of an existing node has the same effect. Prefer a new node id.
- A node's width is fixed and its height is derived from its ports and fields. Nodes are not individually styled.
