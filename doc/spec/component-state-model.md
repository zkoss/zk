# Marble — Component State Model (readonly vs disabled)

Normative rules for how Marble distinguishes `readonly`, `disabled`, and status/emphasis states — so an operable control never reads as a broken one.

## 1. Readonly ≠ disabled for popup controls

A dropdown/popup control — **combobox, datebox, bandbox** — MUST render `readonly` as an *active outlined field*, never greyed or disabled-looking. In ZK there is no dedicated "select-only" mode; `readonly="true"` is the *normal, active* state for a select-style dropdown, and the popup is still openable (mouse via the button, keyboard via `Alt+↓`). Styling it as de-emphasis misuses the disabled language and misleads the user.

**Applied rule:** the `.z-*-readonly` block is a `cursor: pointer` rule plus `caret-color: transparent` on the input, because a readonly input must not show a blinking text caret (that suggests it can be typed into). For combobox the selection highlight is hidden too (its `::selection` rule). Timepicker's input is readonly by default and is styled by `.z-timepicker-input[readonly]`; `readonly="false"` keeps it typeable with its caret. Otherwise it falls through to the active-field styling (white surface, visible `1px solid` outline, full-opacity text, working button). Genuinely `disabled` controls keep the opacity of `--zk-state-disabled-opacity`.

A readonly popup control MUST render identical to its editable counterpart, except that its input shows no text caret and no selection highlight. Never set `pointer-events: none` or reduced opacity on the button of a readonly popup control — that leaves the primary open affordance dead.

## 2. Scope

Applies to **combobox, datebox, bandbox, timepicker, daterangebox**.

**Timebox, spinner, doublespinner** have no popup, but their up/down buttons stay operable when readonly: ZK ignores the buttons only when the field is disabled, and the Timebox Javadoc says the value of a read-only timebox can be changed by clicking the up or down button. Only typing is blocked. Their buttons keep `pointer-events` and full opacity, as in §1; the field itself follows the normal readonly treatment (outline border, `--zk-color-on-surface-variant` text).

## 3. Grey is reserved for disabled

Grey / `--zk-state-disabled-opacity` opacity is the reserved language of `disabled` — it communicates "not interactive." NEVER apply it to a control the user can still operate. Appearance must honestly reflect interactivity.

Every disabled single-line field (textbox and the numeric boxes, combobox, bandbox, datebox, timebox, spinner, doublespinner, timepicker, daterangebox, chosenbox, searchbox, selectbox, cascader, colorbox) draws the same disabled surface: `--zk-color-surface-container-low` fill, `--zk-color-disabled-outline` border (`--zk-color-outline-variant` in light) at rest and on hover, dimmed by `--zk-state-disabled-opacity`. One disabled field beside a textbox then reads as disabled instead of as an enabled one that is merely faded.

**Dark exception.** In the dark scheme (`data-color-scheme="dark"`, and `auto` on a dark OS) `--zk-color-disabled-outline` is `--zk-color-outline`, the enabled field's border, still dimmed once by the same opacity: dimmed twice, outline-variant all but vanished on the dark page (about 1.2:1 against it; the outline gives about 1.9:1). Fill, text and opacity stay as in light. The token carries the difference, so no field has a dark rule of its own and whatever wins over the disabled border in light wins in dark too. Light, and `auto` on a light OS, keep outline-variant.

This is an accepted MD3 deviation: MD3 draws a disabled outlined field's border in on-surface at 12% in both schemes; in dark Marble keeps the stronger cue so a disabled field stays visible as a field.

## 4. Step / status dots

"Todo" / "upcoming" step indicators (e.g. stepbar `.z-step-icon-empty`) MUST use `--zk-color-outline` (grey), not `--zk-color-primary`. This makes done vs. todo read at a glance and matches the un-lit connector; solid-primary is reserved for complete/active steps.

## 5. Delta & status colors are semantic

Delta and status colors MUST be driven by *meaning* (good vs. bad), never by arrow direction. "Low Stock ↓2" is an improvement and reads **green**, even though the arrow points down; "Open Tickets ↑" is a regression and reads **red**.

## 6. Button emphasis footgun

A bare `.z-button` defaults to **filled primary**. Secondary and tertiary actions MUST explicitly add `z-button-outlined` (or `z-button-text`) — otherwise every button reads as a primary CTA and the emphasis hierarchy collapses. A screen should carry one high-emphasis (filled) action; companions such as Cancel/Back sit lower.

`z-button-light` and `z-button-dark` are neutral filled variants at the same emphasis level as the other filled variants: `z-button-light` takes `--zk-color-light`, `--zk-color-on-light` and a `--zk-color-light-outline` border, `z-button-dark` takes `--zk-color-dark` and `--zk-color-on-dark`.
