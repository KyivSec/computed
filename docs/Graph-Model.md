# Graph Model

## Data

| Class | Role |
| --- | --- |
| `Graph` | A list of nodes and a list of connections. Plain data. |
| `NodeData` | A placed node: unique `id`, its `NodeType`, position `x`/`y`, and `fields[]` values. |
| `Connection` | A wire: `fromNode`, `fromPort` (output index), `toNode`, `toPort` (input index). |
| `NodeValues` | Result of evaluating one node: resolved `inputs[]` and computed `outputs[]`. |

Node ids are positive integers unique within a graph and are never reused after a node is removed. Removing a node
removes its wires.

## Wiring rules (`Wiring`)

`Wiring.canConnect(...)` is true only when:

1. both nodes exist and are different,
2. both port indexes are valid,
3. the output and input have the **same `PortType`**,
4. the new wire would **not create a cycle**.

`Wiring.connect(...)` checks the above, then replaces any wire already feeding that input (an input takes at most
one wire; an output can feed many). `Wiring.disconnect(...)` removes a wire.

Because cycles are impossible, the graph is always a directed acyclic graph.

## Evaluation (`GraphEvaluator`)

```java
Map<Integer, NodeValues> GraphEvaluator.evaluate(Graph graph)
```

Dataflow, computed lazily with memoisation:

1. For a node, each input takes the value of the output it is wired to (evaluating that node first), or the type
   default when unconnected.
2. Outputs start at their type defaults.
3. `NodeType.evaluate(NodeIO)` runs once and fills the outputs.

Every node in the graph is evaluated, including ones with no consumers. The editor runs this each frame for the
live View values; nothing is evaluated on the server yet.

## Fields

`NodeData.fields[i]` holds the value of the i-th declared field, as `Double`, `Boolean` or `String` matching its
`PortType`. The editor changes them; `NodeType.evaluate` does not read them directly. Constants pass the field to
their output through `constant(...)`.
