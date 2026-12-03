# Node API

All types are in `dev.propulsionteam.computed.graph` (module `common`).

## `NodeType`

Abstract base class of every node. A node file contains only its **definition** (ports) and, if it computes
something, its **logic**. Wiring, layout, editing, drawing and saving are handled by the framework.

```java
protected NodeType(String id, String title, Category category)
```

| Argument | Meaning |
| --- | --- |
| `id` | Stable unique key written to save files (e.g. `"add"`). Never change it once released. |
| `title` | Name shown on the node header and in the sidebar. |
| `category` | Sidebar group and header colour. |

### Declaration methods (call from the constructor)

| Method | Effect |
| --- | --- |
| `input(String name, PortType type)` | Adds an input port. Inputs are indexed in declaration order (0, 1, ...). |
| `output(String name, PortType type)` | Adds an output port, indexed independently of inputs. |
| `field(String name, PortType type)` | Adds an editable value shown on the node body (default = the type's default). Fields are indexed in declaration order. Fields are not ports and cannot be wired. **Limitation:** `NodeIO` has no field accessor yet, so today only `constant(...)` makes use of them; a node that needs its own settings will need an accessor added first. |
| `constant(PortType type)` | Shorthand: one field `value` plus one output `value`, with the field passed straight to the output. No logic needed. |
| `view(PortType type)` | Shorthand: one input `value` and a live-value row on the node. No logic needed. |

### Logic

```java
protected void evaluate(NodeIO io)
```

Override to compute outputs from inputs. The default implementation only handles `constant(...)`. It is called at
most once per evaluation, after every node feeding it has been computed. See [Graph Model](Graph-Model.md).

### Accessors

`id()`, `title()`, `category()`, `inputs()`, `outputs()`, `fields()` (read-only lists of `Port` / `Field` records),
`isView()`.

## `NodeIO`

What `evaluate` receives. Input index = declaration order.

| Method | Description |
| --- | --- |
| `double number(int input)` | Value of a `NUMBER` input. |
| `boolean bool(int input)` | Value of a `BOOL` input. |
| `String text(int input)` | Value of a `TEXT` input. |
| `void set(int output, double v)` | Sets a `NUMBER` output. |
| `void set(int output, boolean v)` | Sets a `BOOL` output. |
| `void set(int output, String v)` | Sets a `TEXT` output. |

Rules:

- Use the getter matching the declared port type; a mismatch throws `ClassCastException`.
- Use the `set` overload matching the declared output type. The overload is chosen by the Java type of the value.
- Unconnected inputs read the type default (`0`, `false`, `""`). Outputs not set keep their default.
- Evaluation must be **pure**: no side effects, no stored state. The same inputs give the same outputs.

## `PortType`

| Type | Java value | Default | Colour |
| --- | --- | --- | --- |
| `NUMBER` | `Double` | `0` | teal `#4FD1C5` |
| `BOOL` | `Boolean` | `false` | red `#E5606E` |
| `TEXT` | `String` (max 200 characters) | `""` | purple `#D27BE8` |

Helpers: `color()`, `defaultValue()`, `isValid(Object)`, `format(Object)` (display text, e.g. `6` not `6.0`),
`parse(String, Object fallback)` (used by field editing; invalid input keeps the fallback).

Typing is **strict**: a wire connects only ports of the same type, and there is no implicit conversion.

## `Category`

Enum, in sidebar order: `CONSTANTS`, `LOGIC`, `MATH`, `DISPLAYS`. Each has a `title()` and a header `color()`.
To add a category, add an enum constant; the sidebar and node header pick it up automatically.

## `NodeRegistry`

```java
NodeType get(String id)
List<NodeType> inCategory(Category category)
```

The registry is a fixed list built in a static initializer. Registering a duplicate id throws at startup.
