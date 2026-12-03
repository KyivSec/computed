# Editor Guide

Open the editor by right-clicking a Computer block.

## Layout

- **Top bar:** the title `Computer` (with ` - Unsaved *` when changed) centred, plus the green **Save** and red
  **Close** pills on the right.
- **Sidebar (left):** node categories; click a header to collapse it. The arrow tab on the sidebar's right edge
  hides or shows the sidebar. Scroll the wheel over it if the list is long.
- **Canvas:** the placement grid. Cells are 16 units; heavier lines mark every 5 cells and every 25 cells.

## Controls

| Action | How |
| --- | --- |
| Place a node | Drag an entry from the sidebar onto the canvas (snaps to the grid) |
| Pan | Right mouse drag (middle drag also works) |
| Zoom | Mouse wheel over the canvas, towards the cursor |
| Select | Left click a node; Shift+click toggles |
| Box select | Left drag on empty canvas; hold Shift to add to the selection |
| Move | Drag a selected node; all selected nodes move together |
| Delete | `Delete` or `Backspace` removes the selected nodes and their wires |
| Edit a Number/Text field | Click the field, type, `Enter` to apply, `Esc` to cancel |
| Toggle a Bool field | Click the field |
| Connect | Drag from an output port (right side) to an input port (left side) of the same colour |
| Rewire | Drag from a connected input port to move or drop the wire; dropping on empty canvas deletes it |
| Save / Close | The pills in the top bar |

While a field is being edited, `Left`/`Right`, `Home`/`End`, `Shift` selection and `Ctrl+A` work as in a text box,
and the wheel/keys do not delete nodes.

Number fields accept digits, `+ - . e E`; invalid text is discarded on `Enter` and the old value is kept.

## Visuals

Node style follows the 2.0 editor: coloured header per category, dark body, hollow port rings that fill when
connected, port colours by type. Wires are translucent curves with a travelling dash pulse; a wire being dragged is
drawn solid.

## Code map

All in `common/.../editor/`:

| Class | Responsibility |
| --- | --- |
| `EditorCore` | Top bar, sidebar, grid, input state machine, selection |
| `NodeLayout` | Node geometry, port positions and hit tests |
| `NodeRenderer` | Draws a node card |
| `WireRenderer` | Draws wires |
| `FieldEditor` | Inline text editing of fields |
| `Draw`, `EditorTheme` | Drawing helpers and colours/metrics |

The Minecraft host is `ComputerEditorScreen` in `versions/<mc>/`; it owns the Skia surface and forwards input.
