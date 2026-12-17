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
- Emit a wrapper around a widget's element in its mold, so `$n()` is the outermost node (as Checkbox does). DOM added outside `$n()` after render cannot be covered by overriding `getFirstNode_`/`setDomVisible_`: `insertChildHTML_` (after a Native sibling), `_getFirstNodeDown` and Inputgroup's `insertChildHTML_` read `$n()` directly, so siblings land inside the wrapper
- `fire(eventName, data)` reaches the server only when the Java class registers the event with `addClientEvent` and a server listener exists, when its flags include `CE_IMPORTANT`, or when the call passes `toServer` (or `sendAhead`) in its options
- Use `rerender()` sparingly — prefer direct DOM manipulation in setters
- `zk/noMixedHtml` decides HTML context by name: a call with an argument named `*HTML` makes every other argument HTML input, and `/*safe*/` before a `this` argument is never seen. Put `/*safe*/` before the whole call, as `Grid.ts` does with `/*safe*/ child.redrawHTML_()`
- Each package's `index.ts` is its own webpack entry and `webpack.config.js` externalises only `jquery` and `moment`, so an npm module imported by two packages ships twice and objects from one copy are foreign to the other. Extend another package's library-based widget through the library instance it holds, or a zk global (`DOMPurify`), not a second import
