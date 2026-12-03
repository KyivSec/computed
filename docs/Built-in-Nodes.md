# Built-in Nodes

Ports are listed as `name:type`.

## Constants

Each has an editable `value` field and emits it on `value`.

| Node | id | Output | Field |
| --- | --- | --- | --- |
| Number | `number` | `value:NUMBER` | number (click, type, Enter) |
| Bool | `bool` | `value:BOOL` | toggled by clicking |
| Text | `text` | `value:TEXT` | text, up to 200 characters |

## Logic

| Node | id | Inputs | Output | Logic |
| --- | --- | --- | --- | --- |
| And | `and` | `a:BOOL`, `b:BOOL` | `result:BOOL` | `a && b` |
| Or | `or` | `a:BOOL`, `b:BOOL` | `result:BOOL` | `a \|\| b` |
| Equal | `equal` | `a:NUMBER`, `b:NUMBER` | `result:BOOL` | `a == b` (numbers only for now) |
| Not | `not` | `value:BOOL` | `result:BOOL` | `!value` |
| > | `greater` | `a:NUMBER`, `b:NUMBER` | `result:BOOL` | `a > b` |
| < | `less` | `a:NUMBER`, `b:NUMBER` | `result:BOOL` | `a < b` |

## Math

All take `a:NUMBER`, `b:NUMBER` and output `result:NUMBER`.

| Node | id | Logic |
| --- | --- | --- |
| Add | `add` | `a + b` |
| Subtract | `subtract` | `a - b` |
| Multiply | `multiply` | `a * b` |
| Divide | `divide` | `a / b`, or `0` when `b == 0` |

## Displays

Each has one input `value` and shows the live value on the node (`-` if unavailable). Bool values show green for
`true`, red for `false`. They have no outputs.

| Node | id | Input |
| --- | --- | --- |
| Number View | `number_view` | `value:NUMBER` |
| Bool View | `bool_view` | `value:BOOL` |
| Text View | `text_view` | `value:TEXT` |
