# Density (compact / data-dense mode)

Marble's default sizing targets general business UIs. ERP-class data-dense apps need to pack far
more onto a screen. The customer-facing spec is `doc/spec/data-dense-mode.md`.

## The one thing to understand first

**Density is a system-wide property.** A first draft shrank only data rows and inputs and was
correctly rejected: rows at 32px while buttons stay 36, toolbars/menus/tabs stay 48 and window
headers stay 56 makes the page look broken — tight data islands floating in generous chrome.
Everything scales. There are no exempt landmarks.

**The default tier reproduces today's rendering exactly.** Every comfortable value equals the
current px. Only the customer's compact override changes anything.

## Three layers, all in `tokens/_sizing.css`

**Layer 1 — the control-height ladder (the seed; this is what a customer flips):**
`--zk-control-height-xs` (28px), `-sm` (32px), `-md` (40px, the default), `-lg` (48px) and `-xl`
(56px). The declarations are in `tokens/_sizing.css`; `--zk-control-height` is kept as an alias of
`-md` for existing consumers.

**Layer 2 — the semantic alias layer.** Every component binds to a rung **by meaning**, never to
a raw px (`--zk-input-height`, `--zk-toolbar-height`, `--zk-window-header-height`, …; the full list
is in `tokens/_sizing.css`). This is the discipline that prevents drift: the intentional
relationships (`--zk-input-height` above `--zk-button-height`, `--zk-toolbar-height` above
`--zk-input-height`) survive a tier change because the relationship is defined once, here. The aliases
marked `off-ladder` in `tokens/_sizing.css` are relative to a rung: the rung minus a step (4px in the
default tier, 2px in compact), so they follow that rung. Each one is marked `off-ladder` in its comment
in `tokens/_sizing.css`; that marker, not a list here, is the record of which aliases they are. The
values no rung drives (for example `--zk-header-padding-y`) are stated in each density block instead.

A normal customer flips only the 5 rungs plus the values that no rung drives (`--zk-header-padding-y`,
`--zk-paging-padding-y` and the Layer 3 cell padding); every alias follows automatically.

**Layer 3 — data-cell padding:** `--zk-grid-cell-padding`, `--zk-grid-detail-padding`, `--zk-listbox-cell-padding`,
`--zk-tree-cell-padding`, `--zk-tree-header-padding`, and the group-row pair `--zk-group-padding-y`/`--zk-group-padding-x`.
**All seven must be declared at `:root`**, not on the component —
see the cascade-shadowing trap in `reference/tokens.md`.

## The switch

Two equivalent delivery mechanisms, both a `:root` override that loads after the theme and wins
the cascade: the customer pastes a compact `:root{}` block, or sets `data-density="compact"` on
`<html>` (whole app) or on any container (one region). `tokens/_sizing.css` carries the
`[data-density="compact"]` block. `MarbleDensity` is the Java API for the same thing.

The architecture was chosen after surveying Ant Design, Material 3, MUI, Salesforce Lightning,
IBM Carbon and Bootstrap. **Salesforce Lightning** supplied the delivery model (one root-scope
flip re-points token values; components consume tokens and reflow). **Ant Design and Carbon**
supplied the discipline (a small height ladder plus a semantic alias layer). MUI and Bootstrap
are the cautionary tale: with no seed, "global density" degenerates into hand-listing every
component — which is the state Marble was in before this work, with only a few chrome sites
using a height token and most hardcoding 28/32/36/40/44/48/56.

## Two issues found during verification, both now designed for

- **Padding-driven headers.** Window and panel headers are sized by 16px vertical padding, not by
  `min-height`, so a height-only ladder cannot compress them. `--zk-header-padding-y` exists for
  this; without it the header stays at 57px while everything around it shrinks.
- **Cascade shadowing.** The three cell-padding tokens were declared on the component and
  shadowed the `:root` override. Hoisted. Any new overridable token needs the same check.
- **Button padding in compact.** A label line (`--zk-typescale-label-large-line-height`) plus the
  default `--zk-button-padding-y` is taller than the compact `--zk-button-height`, and an outlined
  button adds its 1px borders on top. Compact lowers `--zk-button-padding-y` (in `_component-theme.css`,
  after `:root`, because `html[data-density=compact]` is `:root` itself), so filled, text,
  icon+label, outlined, confirmpopup and messagebox buttons are all exactly `--zk-button-height`; icon-only
  stays at `--zk-icon-button-size`. Default is unchanged.
- **Colorbox swatch in compact.** The colorbox is square, so at the compact 32px its padding,
  gap and 14px chevron button left an 8px swatch. Compact sets `--zk-colorbox-padding: 2px` and
  `--zk-colorbox-button-width: 12px` (same block as the button padding), which gives a 12px swatch;
  a `data-density="comfortable"` region takes the defaults back.

## Verifying a density change

1. Build the zul CSS with `scripts/build-css.js`.
2. **Default unchanged is the critical gate.** Screenshot button, toolbar, menu, tabbox, window,
   panel, grid, listbox, tree, datebox, checkbox plus the employee-grid and order-entry use-cases,
   and pixel-compare against a pre-change baseline. It must be *identical* — that is what proves
   the ladder/alias refactor changed no default value.
3. **Compact applied:** inject the compact block, reload the same pages, confirm the whole page
   shrinks coherently. Watch specifically for clipping in the nested date/time/spinner/bandbox
   inputs and for checkbox/radio centring — the latter needs auto/flex centring, not the old
   fixed `margin: 11px`, or the 18/20px mold decentres at other control heights.
4. Run `.claude/skills/marble-theme/scripts/audit-css.sh` — no new hardcoded-px regressions; new tokens show as referenced.

The last verified probe run was 8/8: button 36→30 (every variant, outlined included), tabs 49→46, window header 57→48, tree row
52→32, datebox 40→32 (inner 38→30), textbox 40→32, checkbox row 40→32, grid cell padding
16px→6px 12px.
