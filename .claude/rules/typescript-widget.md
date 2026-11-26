---
paths: "*/src/main/resources/web/js/**/*.ts"
description: ZK TypeScript widget conventions
---

# TypeScript Widget Rules

- `@zk.WrapClass('module.ClassName')` decorator registers the widget class
- Extend base widget: `zul.Widget`, `zul.mesh.MeshWidget`, etc.
- Private fields prefixed with `_`: `_value`, `_disabled`, `_label`
- Setters return `this` and accept `opts?: Record<string, boolean>` for `force` flag
- Check `this.desktop` before any DOM operations
- `$n()` = root DOM element, `$n('sub')` = sub-node by suffix
- `fire(eventName, data)` reaches the server only when the Java class registers the event with `addClientEvent` and a server listener exists, when its flags include `CE_IMPORTANT`, or when the call passes `toServer` (or `sendAhead`) in its options
- Use `rerender()` sparingly — prefer direct DOM manipulation in setters
