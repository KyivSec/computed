# Saving and Networking

## Flow

1. The player right-clicks a Computer block. The server sends `OpenComputerPayload(pos, graphBytes)` to that
   player and the editor opens with the saved graph (empty bytes give an empty graph; undecodable bytes also fall
   back to an empty graph).
2. The player edits a local copy. The title shows ` - Unsaved *` whenever the graph differs from the last save.
3. **Save** sends `SaveGraphPayload(pos, graphBytes)` to the server. The server accepts it only if the player is
   within 8 blocks of a loaded computer block and the bytes decode as a valid graph, then stores them in the block
   entity NBT (tag `graph`, byte array). **Close** discards unsaved edits.

The saved graph stays in the block entity; it is not yet carried on the item when the block is broken.

## Binary format (`GraphCodec`, version 1)

All integers big-endian (`DataOutputStream`).

```
byte    version = 1
int     nodeCount
  per node:
    int     id
    UTF     node type id
    float   x
    float   y
    per field, in declared order:
      NUMBER: double
      BOOL:   boolean
      TEXT:   UTF
int     connectionCount
  per connection:
    int fromNode, int fromPort, int toNode, int toPort
```

Empty or null data decodes to an empty graph.

## Validation

`GraphCodec.decode` throws `IOException` for untrusted or corrupt data when any of these hold:

- wrong version, or truncated data,
- more than **512** nodes or **2048** connections,
- unknown node type id, non-positive or duplicate node id,
- non-finite position or number value,
- text longer than **200** characters,
- a connection that `Wiring.connect` refuses (bad ports, type mismatch, cycle).

Packet payloads are capped at 256 KiB (`ComputedNetworking.MAX_GRAPH_BYTES`).

## Compatibility

Node type ids, port order and port/field types are part of the save format; see
[Adding a Node](Adding-a-Node.md#rules-and-gotchas). Changing the layout of the binary format itself needs a new
`VERSION` and a migration path.
