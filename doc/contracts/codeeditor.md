# Component: codeeditor (theme design)
tier: T3
category: input
shared-css-file: zul/src/main/resources/web/js/zul/code/css/codeeditor.css
siblings: []
preview: ${PREVIEW_URL}/codeeditor.zul
rules: see .claude/skills/zk-component-rules/components/codeeditor.md
contract-approved: true
zk-version: 11.0.0-jakarta.FL.20260904
js-source-files:
  - zul/code/Codeeditor.ts
  - zul/code/mold/codeeditor.js
js-source-hash: 7041c98df9ada3a34d15341994baf153faccd316620782a12b2d51ff5545fb80
closest-sibling: textbox (chrome only — border/radius/bg/fg/hover/focus color roles; see the
  skill's "Sibling decomposition"). Tier is **T3, not T1**, because the payload rendered below
  `.z-codeeditor-cave` — everything from `.cm-editor` down — is CodeMirror 6's own DOM, injected
  asynchronously at runtime and only partially reachable (a handful of named anchor classes are a
  legitimate styling surface; internal generated structure — per-token highlight spans, CodeMirror's
  own `.ͼ*` hash classes — is not). This is the same "chrome from one sibling, third-party payload
  underneath" shape as `tbeditor` (chrome from `window`/`toolbar`, Trumbowyg DOM opaque) and
  `pdfviewer` (thin chrome, PDF.js viewport opaque) — codeeditor sits at the more-reachable end of
  that T3 spectrum (closer to `goldenlayout`'s "named classes ARE styleable" posture than to
  `pdfviewer`'s "internal DOM is forbidden" posture), but the third-party-runtime-DOM structural fact
  is what forces T3 over T1 despite the chrome being a straight textbox copy.
mockup-needed: Y — no ZKDoc canonical image exists for codeeditor (no
  `ZKCompRef_Codeeditor*.png` and no `zk_component_ref/codeeditor.md` entry — the component is
  `@since 11.0.0`), so condition (1) of the mockup-decision rule fires automatically. The HTML
  mockup is the only visual reference for this contract, alongside the live Marble preview page
  itself (`zkthemelab/src/main/webapp/web/codeeditor.zul`).
mockup-rationale: see mockup-needed above — condition (1), no ZKDoc image, forces Y.

## References
- MUI CSS: **partial analog only** — `Inputs/OutlinedInput.css`
  for the outlined-field chrome (border/radius/color roles) — the same file textbox's own contract
  cites. MUI ships no code-editor component of any kind; the chrome is a *pattern* reuse,
  not a component-for-component analog, which is part of why this is T3 rather than T1.
- doc/spec/DESIGN.md sections: "Surface Palette" (root/light-gutter fills), "Text Colors" (foreground
  roles), "Corner Radii" (`--zk-shape-corner-extra-small`, the rule for interactive controls), "Typography" (body-medium
  size/line-height; DESIGN.md §7 has no monospace entry, see the typography token file citation
  below), "State-Layer Overlays" (disabled-content opacity), "Motion" (standard duration/easing
  pair), "Density" (the auxhead "faint tonal band" precedent the gutter
  reuses), "Border Rules" (default, hover and focus
  color rules; also documents the *literal* 2px-focus-border mechanism this component deliberately
  does not use, see Design Contract).
- `tokens/_typography.css` — `--zk-typescale-mono-family` is defined here, not in a DESIGN.md
  "Typography" section (§7 has no monospace entry; monospace code text is a novel
  role this component introduces).
- `marble-theme reference/focus-affordance-no-layout-shift.md` — Mechanism A (inset box-shadow ring, border
  stays 1px) is why the focus row departs from DESIGN.md "Border Rules" literal "text-input focus ring (2px, `--zk-input-border-color-focus`)" prescription;
  same precedent as daterangebox/timepicker/selectbox/the wrapper-border combo-trio family, for a
  different structural reason (zero root padding, not min-height-pinned children — see Design
  Contract).
- `doc/spec/component-theme-variables.md` — the sections "Codeeditor dark surface (measured 2026-09-08)"
  and "Naming exceptions: fileupload and codeeditor" (this contract's CTV knob table below
  restates them) record the two-family knob split and the WCAG measurement backing the literal
  dark-surface default.
- `doc/spec/important-inventory.md` — the "Beats a third-party stylesheet injected UNLAYERED at
  runtime" section records the live A/B evidence for the `!important` declarations this
  component's CSS carries (and the one that was tested and found *removable*, `.cm-scroller`
  `font-size`) — cited per-row in Expected values below rather than repeated here.
- ZKDoc canonical: none found — see `mockup-needed` above.
- Iceblue baseline: none. `org.zkoss.zul.Codeeditor` is a new 11.0 component (`@since 11.0.0`) and
  has no IceBlue counterpart; the live ZK 11 Marble preview (`${PREVIEW_URL}/codeeditor.zul`) plus
  the shipped mold source are the references.
- HTML contract: doc/contracts/codeeditor.html.

## Design Contract

Codeeditor reads as one outlined text field — the same chrome recipe as textbox, just holding a
CodeMirror viewport instead of an `<input>`: `1px solid outline` border, the input-family corner
radius (`--zk-shape-corner-extra-small`), `--zk-color-surface` background, `--zk-color-on-surface`
foreground — so a codeeditor sitting next to a textbox in a form (see the preview's "Focus order"
section) reads as a sibling control, not an imported widget. All five of these roles are exposed as
codeeditor's own knobs (`--zk-codeeditor-bg/-fg/-radius/-border-color[-hover|-focus]`) rather than
reusing textbox's `--zk-input-*` names directly, because the two widgets are independently
overridable — a page repainting one input family should not have to also repaint the code editor.

**Focus departs from the literal mechanism in DESIGN.md "Border Rules", and that departure is itself the design
decision, not an oversight.** "Border Rules" prescribes "text-input focus ring (2px, `--zk-input-border-color-focus`)" — the literal
mechanism textbox uses (border-width bump, absorbed by padding compensation). Codeeditor's root has
**zero padding** between its border and the CodeMirror viewport (the cave fills the content box
edge-to-edge, since giving CodeMirror its own internal gutter/scroller chrome makes a second layer
of padding redundant) — so a 1px→2px border bump would shove the entire editor viewport sideways by
a pixel on every focus/blur, the exact layout-shift bug
`marble-theme reference/focus-affordance-no-layout-shift.md` catalogs. The fix is Mechanism A: the border stays
`1px` in every state, and the second ring pixel is an **inset** `box-shadow` (never outset — an
outset ring would be clipped by the root's own `overflow: hidden`, needed to clip CodeMirror's
square corners to the rounded frame). This is the same mechanism the wrapper-border combo-trio
family (datebox/timebox/spinner/bandbox/timepicker) already uses, but for an unrelated structural
reason — their constraint is min-height-pinned children fighting a shrinking content box; codeeditor
has no padding to shrink from at all. CodeMirror's own default `outline: 1px dotted` on `.cm-focused`
is suppressed (`outline: none !important` — an irreducible `!important`, since that
outline is unlayered) so only the theme's own ring reads, avoiding a double ring one pixel apart.

**The ring is drawn on an `::after` overlay, not on the root — and for this component that is
mandatory, not stylistic**. An inset `box-shadow` paints on the
element's own background layer, *below* every child. Because the root has zero padding, CodeMirror's
DOM sits flush against the border, and it paints opaque: `.cm-gutters` always, and the whole
`.cm-editor` on the dark surface. With the ring on the root it was therefore painted *under* the
payload — measured `1/2/2/2` px (left/top/right/bottom) on the light surface, where the gutter ate
the left pixel, and `1/1/1/1` on the dark surface, where the ring vanished entirely and only the
bare border survived. The overlay (`position: absolute; inset: 0; pointer-events: none`, anchored by
`position: relative` on the root and rounded-clipped by its `overflow: hidden`) is a single element
above both children, so the ring is uniform **by construction**. This is the same overlay variant
timepicker uses, and it generalises to any widget whose payload is a third-party editor mounted into
a cave. Note that this defect was invisible to computed-style checking — `getComputedStyle(root)`
reported `inset 0 0 0 1px primary` in both broken states — which is why c32 is specified in painted
pixels.

**The dark surface takes its own focus colour (c31/c33).** It previously reused the light knob on the
argument that light-scheme primary already clears `3.45:1` against the dark fill (`--zk-codeeditor-background`). That is true
against WCAG 1.4.11's 3:1 UI-component floor and it was still reported unreadable in design review —
MD3 does not put the light-scheme primary on a dark surface at all; the dark scheme carries primary
at **tone 80**. `--zk-codeeditor-dark-border-color-focus` derives that tone by absolute OKLCH
lightness off the same seed the palette's containers use, so a brand override
(`doc/spec/brand-override.md`) stays hue-consistent instead of pinning a literal blue. Measured
`8.45:1`.

**The gutter reuses DESIGN.md "Density" auxhead "faint tonal band" convention**, not a new decision:
`--zk-codeeditor-gutter-bg` defaults to `--zk-color-surface-container-low`, the exact token that section
already establishes for "one distinguishing signal" on a structurally-adjacent-but-different region
(there, a multi-level header row; here, the line-number rail beside the content pane). The gutter
foreground (`--zk-color-on-surface-variant`) and its divider (`--zk-color-outline-variant`, a plain
DESIGN.md "Border Rules" "Dividers and row separators" rule) complete a self-consistent "this is a secondary rail, not the
text you're editing" read, at the same "muted, not competing" strength every other secondary-region
convention in this theme uses.

**The dark surface (`theme="dark"`) is a deliberate, literal near-black — not `--zk-color-inverse-surface`
— and this is the one place in this component's CSS that knowingly refuses a theme token.** The ten
syntax-token colors (`--zk-codeeditor-token-*`) are VS Code Dark+ literals fixed by ZK core inside
the widget JS, not derived from Marble's palette — the surface has to stay legible *against those
specific fixed colors*, not against whatever Marble's inverse-surface token happens to resolve to
under a future palette revision or a brand override. Measured 2026-09-08 (recorded in full in
`component-theme-variables.md`'s "Codeeditor dark surface" section): all twelve dark-mode foregrounds (ten tokens +
gutter + primary text) clear WCAG AA (4.5:1) against the shipped `--zk-codeeditor-background` fill, worst case 4.52:1 — five
of the same twelve fail against `--zk-color-inverse-surface` (keyword/tag 4.07, comment
3.60, meta 3.39, gutter 3.25). This is the identical "contrast can't key off theme tokens here"
carve-out carousel's overlay chrome already documents, applied to a second, unrelated component for
the same underlying reason: a fixed foreground palette this component's own CSS does not control.
Within the dark surface, the root repaints (not just `.cm-editor`) because the root owns the rounded
corners — leaving it on the light fill would show four pale wedges peeking out around a dark inner
editor. The frame also switches to its own **light-alpha** border pair (c28-c30): the shared
black-alpha knobs composite onto the near-black fill, which left the hover state computing a
different value while producing no visible difference (`rgb(23,23,23)` -> `rgb(4,4,4)`, 1.14:1) —
dark mode had a hover rule but no hover affordance. The component's outline was never at risk (the
fill alone reads ~16.6:1 against the page); it was the state *change* that was invisible, which is
why an assertion that merely compares two states for inequality cannot catch it. Hover is
deliberately **not** a full mirror of the light pair, which would land near `rgb(252)` and read as
a white halo around a black box; `--zk-codeeditor-dark-border-color-hover` clears the 3:1 UI-state bar at 3.17:1
without that, on a light page (on a dark page the frame takes the shared pair). Focus takes its own dark knob (`--zk-codeeditor-dark-border-color-focus`; c31, c31b, c33) and must be
**re-asserted** after the dark hover rule, since the shared `:focus-within` rule sits earlier
in the file at equal specificity. The dark gutter is kept **flush** with the surface (`background-color` identical to the
editor body, `border-right-color: transparent`, on a dark page the shared gutter border) rather than CodeMirror's own lighter-slab default —
distinguishing the rail from the content purely by the line-number color, a quieter separation than
the light mode's tonal-band + divider pairing, matching how a dark IDE theme conventionally reads
(gutter and body as one continuous dark canvas, numbers the only differentiator).

**Disabled** applies the theme's ordinary content-opacity convention
(`--zk-state-disabled-opacity`) to the whole root — the same button/input convention, not a
codeeditor-specific knob — plus `pointer-events: none` on `.cm-editor`. The root still takes
the pointer, so its tooltip shows (ZK-6406); the hover rules leave a disabled editor out with
`:where(:not(.z-codeeditor-disabled))`, which adds no specificity, so the focus rule still wins.
Blocking `.cm-editor` keeps a click from focusing the text area and
drawing the focus ring, which is what separates `disabled` from readonly. **Readonly renders identically to enabled** — the look needs no `.z-codeeditor-readonly`
class or `[readonly]` rule. A readonly instance is fully
legible, focusable, and copy-selectable; only keystroke edits are blocked, entirely inside
CodeMirror's editable compartment. This mirrors the theme's established "readonly stays interactive,
disabled alone gets the dimmed treatment" convention (see `doc/spec/component-state-model.md` and
the timepicker/daterangebox precedent) — deliberately, not by omission.

**Typography** consumes `--zk-typescale-mono-family` (a font stack DESIGN.md "Typography" (§7) does not cover
— code text is a role this component introduces) at the editor's default size,
`--zk-typescale-body-medium-size` (the body size DESIGN.md "Typography" (§7) sets, which every other field's text also uses) — deliberately reusing the UI body size rather than inventing a
code-specific scale, so a codeeditor's text sits at the same visual weight as the label above it.

## Outcome assertions

Codeeditor is architecturally simple (two server-rendered elements plus a fixed CodeMirror anchor
subtree) but carries several independent repaint surfaces that must all agree — root chrome, gutter
presence, dark-mode completeness, and a focus ring that must not shift the box — so it earns a full
outcome-row set rather than a `visual-goal: trivial` declaration. No `::before`/`::after` glyph is
mentioned anywhere in the Design Contract prose above (codeeditor draws zero icons), so the mandatory
glyph-row rule does not apply to this component — this is a deliberate absence, not an oversight.

| id | predicate | rationale |
|----|-----------|-----------|
| M1 | `.z-codeeditor` has visible framing: `border-width ≥ 1px AND border-style ≠ none` OR `box-shadow ≠ none` OR `background ≠ transparent` | visual closure — must read as an outlined field, the same "at least one framing signal" disjunction every bordered-container contract in this theme uses |
| M2 | `.z-codeeditor-cave`'s rendered width/height equals `.z-codeeditor`'s content-box width/height (±1px on each edge) | the cave must fill the frame edge-to-edge with no visible gap — a consequence of the zero-padding composition invariant; a regression here (e.g. an accidental padding re-introduction) would either clip the editor or leave a dead margin |
| M3 | Once CodeMirror has mounted (`.cm-editor` present), `.cm-scroller`'s rendered content area covers ≥ 95% of `.z-codeeditor-cave`'s content-box area | no dead space between the outer chrome and the actual editable viewport |
| M4 | When an explicit `height` (or `vflex`) is set on the component, `.z-codeeditor-cave`'s rendered height is within ±2px of the root's content-box height | the "both cave and `.cm-editor` resolve to height:100%" composition invariant, checked as a rendered outcome rather than a computed-style read — catches the case where the invariant holds on paper (both declare `height:100%`) but an intervening ancestor breaks the percentage chain |
| M-gutter-visible | when `lineNumbers` is at its default (`true`): `.cm-gutters` has a non-zero bounding rect, its `bbox.right` is ≤ `.cm-content`'s `bbox.left` (gutter sits fully to the left, no overlap), and its `bbox.height` is within ±2px of `.cm-content`'s `bbox.height` (spans the same visible line range) | the line-number rail is a documented default-on feature; this row catches it silently collapsing to zero width/height (invisible but structurally present) as well as a numbers-column that starts short or tall relative to the code it's meant to number |
| M5 | Comparing `.z-codeeditor-dark` against an unmodified instance: **all three** of `.z-codeeditor`'s own `background-color`, `.cm-editor`'s `background-color`, and `.cm-gutters`' `background-color` differ from their light-mode values (no single one may be left un-repainted) | the "root must repaint too, not just the inner editor" design-contract claim, checked as a hard AND rather than a disjunction — a partial repaint (e.g. root forgotten) produces the literal "pale wedge around a dark editor" defect the Design Contract prose calls out by name |
| M6 | `.z-codeeditor`'s bounding-box height and width when `:focus-within` are each within ±0px of the same instance at rest, AND at least one of `border-color`/`box-shadow`/`outline` differs between the two states | the Mechanism-A "no layout shift" guarantee (zero tolerance, unlike most geometry rows — this specific class of bug is a snap-to-exact-match check elsewhere in this theme too, e.g. timepicker's M5) plus a plain state-differs check that some focus signal exists |
| M7 | `.z-codeeditor-disabled` has `opacity < 1` AND `.z-codeeditor-disabled .cm-editor` resolves `pointer-events: none` | both halves of the disabled contract (visual dimming + interaction block) must hold together — a theme that dims the chrome but forgets to block pointer events on the inner editor leaves a "looks disabled, still edits" trap |

## Expected values

> **Retired: c19, c27.** They asserted `border-left-color` on
> `.cm-cursor` / `.cm-dropCursor`, which the CE build never renders — those nodes come from
> CodeMirror's `drawSelection` extension and `_baseExtensions()` does not include it. The ids are
> **not reused**. The caret shape is the browser's; its color is `caret-color` on `.cm-content`, which
> CodeMirror's base theme sets and the default editor overrides on a dark page, so the caret follows
> the scheme (`codeeditor-dark.spec.ts`).

| id | selector | property | expected (token preferred) | source |
|----|----------|----------|----------------------------|--------|
| c1 | `.z-codeeditor` | border | `1px solid var(--zk-codeeditor-border-color)` → `var(--zk-color-outline)` | doc/spec/DESIGN.md "Border Rules" ("Component default border") |
| c2 | `.z-codeeditor` | border-radius | `var(--zk-codeeditor-radius)` → `var(--zk-shape-input)` → `var(--zk-shape-corner-extra-small)` | doc/spec/DESIGN.md "Corner Radii" ("`--zk-shape-corner-extra-small` for interactive controls (inputs, buttons, dropdowns, menus)") — identical role to textbox's own radius row |
| c3 | `.z-codeeditor` | background-color | `var(--zk-codeeditor-bg)` → `var(--zk-color-surface)` | doc/spec/DESIGN.md "Surface Palette" |
| c4 | `.z-codeeditor` | color | `var(--zk-codeeditor-fg)` → `var(--zk-color-on-surface)` | doc/spec/DESIGN.md "Text Colors" |
| c5 | `.z-codeeditor` | overflow | `hidden` | structural — clips CodeMirror's square corners to the root's rounding; not a design token |
| c6 | `.z-codeeditor` | transition | `border-color` on `var(--zk-motion-duration-standard) var(--zk-motion-easing-standard)` | doc/spec/DESIGN.md "Motion" |
| c6b | `.z-codeeditor::after` | transition | `box-shadow` on `var(--zk-motion-duration-standard) var(--zk-motion-easing-standard)` (the ring lives on the overlay, see c9) | doc/spec/DESIGN.md "Motion" |
| c7 | `.z-codeeditor:where(:not(.z-codeeditor-disabled)):hover` | border-color | `var(--zk-codeeditor-border-color-hover)` → `var(--zk-color-on-surface)` | doc/spec/DESIGN.md "Border Rules" ("Input hover") |
| c8 | `.z-codeeditor:focus-within` | border-color | `var(--zk-codeeditor-border-color-focus)` → `var(--zk-color-primary)` | doc/spec/DESIGN.md "Border Rules" ("text-input focus ring (2px, `--zk-input-border-color-focus`)" — color only; see c10 for the width departure) |
| c9 | `.z-codeeditor:focus-within::after` | box-shadow | `inset 0 0 0 1px var(--zk-codeeditor-border-color-focus)` — and the ROOT's own `box-shadow` must stay `none` | `marble-theme reference/focus-affordance-no-layout-shift.md` — Mechanism A, **overlay variant**. A ring on the root paints below CodeMirror's opaque children and is eaten (see c32); the overlay paints above them |
| c9b | `.z-codeeditor::after` | position / inset / pointer-events | `absolute` / `0px` on all four / `none` — present at rest with a `transparent` ring so the ring can transition | overlay must never intercept clicks or text selection in the editor |
| c10 | `.z-codeeditor:focus-within` | border-width | `1px` (must **NOT** become `2px`) | `marble-theme reference/focus-affordance-no-layout-shift.md` — the deliberate departure from the literal mechanism in DESIGN.md "Border Rules" |
| c11 | `.z-codeeditor .cm-editor.cm-focused` | outline | `none` (`!important`) | overrides CodeMirror's own unlayered `outline: 1px dotted` default — an irreducible `!important`, `important-inventory.md` |
| c12 | `.z-codeeditor-cave`, `.z-codeeditor .cm-editor` | height | `100%` | structural (composition invariant) — not a design token |
| c13 | `.z-codeeditor .cm-scroller` | font-family | `var(--zk-typescale-mono-family)` (`!important`) | `tokens/_typography.css` — not a DESIGN.md "Typography" entry; overrides CodeMirror's own unlayered `monospace` default, `important-inventory.md` |
| c14 | `.z-codeeditor .cm-scroller` | font-size | `var(--zk-typescale-body-medium-size)` (**no** `!important`) | doc/spec/DESIGN.md §7 "Typography" (body text size) and `tokens/_typography.css` — CodeMirror's own base theme sets no competing `font-size`; the `!important` here was tested and proven removable, `important-inventory.md`'s "Removed" table |
| c15 | `.z-codeeditor .cm-scroller` | line-height | `var(--zk-typescale-body-medium-line-height)` (`!important`) | doc/spec/DESIGN.md §7 "Typography" (same source as c14) — overrides CodeMirror's unlayered `1.4` default, `important-inventory.md` |
| c16 | `.z-codeeditor .cm-gutters` | background-color | `var(--zk-codeeditor-gutter-bg)` → `var(--zk-color-surface-container-low)` (`!important`) | doc/spec/DESIGN.md "Density" (auxhead "faint tonal band" precedent — see Design Contract); overrides CodeMirror's unlayered default, `important-inventory.md` |
| c17 | `.z-codeeditor .cm-gutters` | color | `var(--zk-codeeditor-gutter-fg)` → `var(--zk-color-on-surface-variant)` (`!important`) | doc/spec/DESIGN.md "Text Colors" |
| c18 | `.z-codeeditor .cm-gutters` | border-right-color | `var(--zk-codeeditor-gutter-border-color)` → `var(--zk-color-outline-variant)` (`!important`) | doc/spec/DESIGN.md "Border Rules" ("Dividers and row separators") |
| c20 | `.z-codeeditor-disabled` | opacity | `var(--zk-state-disabled-opacity)` | doc/spec/DESIGN.md "State-Layer Overlays" |
| c21 | `.z-codeeditor-disabled .cm-editor` | pointer-events | `none` (on the text area only, **not** the root) | structural/behavioral — the root takes the pointer, so its tooltip shows; a click does not focus the text area, which is what separates `disabled` from `readonly` |
| c22 | `.z-codeeditor-dark`, `.z-codeeditor-dark .cm-editor` | background-color | `var(--zk-codeeditor-background)` (literal knob default) | deliberate literal, NOT theme-derived — see Design Contract; recorded in `component-theme-variables.md`'s "Codeeditor dark surface" section |
| c23 | `.z-codeeditor-dark .cm-editor` | color | `var(--zk-codeeditor-color)` (literal knob default) | same rationale as c22 |
| c24 | `.z-codeeditor-dark .cm-gutters` | background-color | `var(--zk-codeeditor-background)` (same literal as c22, `!important`) | Design Contract — gutter kept flush with the dark surface, not CodeMirror's lighter-slab default; `important-inventory.md` |
| c25 | `.z-codeeditor-dark .cm-gutters` | color | `var(--zk-codeeditor-gutter-color)` (literal knob default; `!important`) | same rationale as c22; `important-inventory.md` |
| c26 | `.z-codeeditor-dark .cm-gutters` | border-right-color | `transparent` (`!important`); on a dark page `var(--zk-codeeditor-gutter-border-color)` | Design Contract — dark gutter separates by number color alone, not a divider line; `important-inventory.md` |
| c28 | `.z-codeeditor-dark` | border-color | `var(--zk-codeeditor-dark-border-color)` | dark surface needs a LIGHT-alpha frame: the shared black-alpha c2 collapses onto the dark fill (`--zk-codeeditor-background`); measured composite border `rgb(82, 82, 82)` — see c30 |
| c29 | `.z-codeeditor-dark:where(:not(.z-codeeditor-disabled)):hover` | border-color | `var(--zk-codeeditor-dark-border-color-hover)` | doc/spec/DESIGN.md "Border Rules" ("Input hover"), dark surface; measured composite border `rgb(165, 165, 165)` |
| c30 | `.z-codeeditor-dark:where(:not(.z-codeeditor-disabled)):hover` vs `.z-codeeditor-dark` | border-color contrast | on a light page **≥ 3:1** — measured `3.17:1` (was `1.14:1` before the fix); on a dark page the frame takes the shared pair | WCAG 2.1 SC 1.4.11 (UI state change). The component OUTLINE was never at risk (the dark fill alone is 16.67:1 against the page); it was the state CHANGE that was invisible |
| c31 | `.z-codeeditor-dark:focus-within` | border-color | `var(--zk-codeeditor-dark-border-color-focus)` → `oklch(from var(--zk-color-primary) 0.8 c h)` | must be RE-ASSERTED in the dark block: the shared `:focus-within` rule sits earlier in the file at equal specificity, so without it a hovered-and-focused dark editor would keep the hover border. The dark surface takes MD3's dark-scheme primary **tone 80**, not the light-scheme primary — see c33 |
| c31b | `.z-codeeditor-dark:focus-within::after` | box-shadow | `inset 0 0 0 1px var(--zk-codeeditor-dark-border-color-focus)` | the overlay ring must switch to the dark knob too, or the 2nd pixel stays light-scheme primary |
| c32 | `.z-codeeditor:focus-within`, `.z-codeeditor-dark:focus-within` | **painted** ring thickness | `2px` on all four edges, measured in pixels at each edge midpoint — the four values must be equal | Before the overlay fix: light `1/2/2/2` (the opaque `.cm-gutters` ate the left inset pixel), dark `1/1/1/1` (the opaque `.cm-editor` ate all four). **A computed-style check cannot see this** — the root reported `inset 0 0 0 1px primary` in both broken states, so this row must be verified from pixels |
| c33 | `.z-codeeditor-dark:focus-within` painted ring vs the dark fill | contrast | **≥ 4.5:1** — measured `8.45:1` (`#80bdff` on `#1e1e1e`, measured on the default knob values); was `3.45:1` | MD3 puts primary at tone 80 on a dark scheme. The bar is deliberately set above WCAG 1.4.11's 3:1 UI floor: the old value cleared 3:1 arithmetically and was still reported unreadable in design review |

## State matrix

| state | selector | properties to check |
|-------|----------|---------------------|
| default (light, resting) | `.z-codeeditor` | c1–c6, c6b, M1, M2, M3 |
| hover | `.z-codeeditor:where(:not(.z-codeeditor-disabled)):hover` | c7 |
| focus-within | `.z-codeeditor:focus-within` | c8, c9, c9b, c10, c11, c32, M6 |
| disabled | `.z-codeeditor-disabled` | c20, c21, M7 |
| readonly | `.z-codeeditor` with the `readonly` attribute set | **no distinct row** — renders identically to default; see Design Contract's "Readonly renders identically to enabled" |
| gutter (lineNumbers=true, default) | `.z-codeeditor .cm-gutters` | c16, c17, c18, M-gutter-visible |
| gutter absent (lineNumbers=false) | `.z-codeeditor:not(:has(.cm-gutters))` | structural — confirms the subtree is absent, not merely hidden |
| dark surface, resting | `.z-codeeditor-dark` | c22, c23, c24, c25, c26, c28, M5 |
| dark surface, hover | `.z-codeeditor-dark:where(:not(.z-codeeditor-disabled)):hover` | c29, c30 |
| dark surface, focus + hover | `.z-codeeditor-dark:focus-within:hover` | c31, c31b — focus must win over hover |
| dark surface, focus | `.z-codeeditor-dark:focus-within` | c31, c31b, c32, c33 |
| disabled, hover | `.z-codeeditor-disabled:hover` | border-color must NOT change from c1 (dark surface: c28) |
| explicit height set | `.z-codeeditor[style*="height"] .z-codeeditor-cave` | M4 |

## Cross-cutting features

### Component Theme Variables
ctv: shipped
ctv-knobs: --zk-codeeditor-bg, --zk-codeeditor-fg, --zk-codeeditor-radius,
  --zk-codeeditor-border-color, --zk-codeeditor-border-color-hover, --zk-codeeditor-border-color-focus,
  --zk-codeeditor-dark-border-color-focus,
  --zk-codeeditor-gutter-bg, --zk-codeeditor-gutter-fg, --zk-codeeditor-gutter-border-color,
  --zk-codeeditor-background, --zk-codeeditor-color, --zk-codeeditor-gutter-color,
  --zk-codeeditor-dark-border-color, --zk-codeeditor-dark-border-color-hover
ctv-probe: { knob: --zk-codeeditor-radius, property: border-radius, value: 2px }

Fifteen knobs in **two families that must not be homogenized** — documented in
`component-theme-variables.md` ("Codeeditor dark surface" and "Naming exceptions: fileupload and
codeeditor"; this list restates them). Nine are Marble's own, following the ordinary field convention
(`-bg`/`-fg`/`-radius`/`-border-color[-hover|-focus]` plus the three gutter roles), and three more
are the dark surface's own frame (`-dark-border-color[-hover|-focus]`, c28-c31b): the shared black-alpha
pair composites onto the near-black fill and left dark mode with a 1.14:1 (invisible) hover
change, so in light the dark frame needs light alphas. Three keep
names ZK core authored (`-background`/`-color`/`-gutter-color`) because they are documented public
API on the componentreference page — the spelling is fixed and does not become Marble's
`-bg`/`-fg` pattern. Two further ZK-core-documented names — `-active-line` and the ten
`-token-*` syntax colors — are **deliberately not declared** anywhere in Marble's token file: the
CE extension set never emits `.cm-activeLine` (so an `-active-line` default would be an orphan
token, no CSS consumer), and the ten token colors are consumed entirely inside widget JS with their
own literal fallbacks (so a CSS-file default would duplicate a value with no CSS consumer either —
see the skill's Notes section, and the checklist's orphan-token rule, which counts only component
CSS as a consumer).

### Density
density: N/A — no intrinsic control-height. Unlike textbox (bound to `--zk-control-height` at
rest), codeeditor is normally given an explicit `width`/`height` (or `vflex`) per instance by the
page author — a multi-line code surface has no single natural "row height" the way a one-line
field does, so there is nothing in the `_sizing.css` control-height ladder for it to bind to, and
binding it anyway would fight the author's own explicit sizing on every instance. The chrome
(border/radius/padding-equivalent-via-zero-padding) does not scale with density either way.

### Forced colors
fc-risk: [box-shadow-focus]
fc-guards: shipped — `.z-codeeditor:focus-within` is in the block "(1b) Text-input focus"
  selector list in `tokens/_forced-colors.css` (`outline: 2px solid Highlight; outline-offset: -1px`),
  alongside `.z-datebox`/`.z-timebox`/`.z-spinner`/`.z-doublespinner`/`.z-bandbox`/`.z-combobox`/
  `.z-timepicker`/`.z-searchbox-search`/`.z-selectbox`.

Codeeditor's focus ring is carried **only** by an inset `box-shadow` (c9) with the border staying
`1px` in every state (c10) — exactly the pattern block (1b) exists to fix: under
`forced-colors: active`, `box-shadow` is stripped entirely and the border color force-maps to the
same system color whether focused or not, so **no visible focus change** survives. This is the
identical failure mode already fixed for every other Mechanism-A composite input, so codeeditor
sits in the same selector list. No other risk applies: the root already
carries a permanent `border` (not a background-only shape), so `background-affordance` does not
apply to the chrome; there is no selected/checked state anywhere in this widget, so `selection`
does not apply; there is no masked icon anywhere in this component, so `mask-glyph` does not apply.
The gutter's light/dark fill and divider losing their distinct color under forced-colors is a real
but purely cosmetic loss (the line numbers themselves, `CanvasText`-on-`Canvas`, stay legible
either way) — the same class of "known minor limitation" the spec already accepts for the baked-gray
dropdown chevron, not a new guard.

### Brand override
brand-allowed-literals: `#1e1e1e` (`--zk-codeeditor-background`), `#d4d4d4` (`--zk-codeeditor-color`),
  `#858585` (`--zk-codeeditor-gutter-color`) — reason: these three knob defaults intentionally do
  not derive from `--zk-color-inverse-surface` (or any brand-adjacent token) because they exist to
  stay legible against a **fixed**, non-brand-derived ten-color VS Code Dark+ syntax palette that
  ZK core itself bakes into the widget JS — see Design Contract for the measured WCAG evidence
  (5 of 12 foregrounds fail AA against the inverse-surface alternative). A brand/region override can
  still replace all three outright via the knobs — this is a non-token-rooted **default**, not an
  un-overridable hardcoded value, the same status carousel's `--zk-carousel-arrow-bg-hover` literal
  has.

Every other design-bearing value in the Expected-values table above is either a `var(--zk-*)`
token or an explicitly-literal non-color/non-spacing keyword (`hidden`, `100%`, `none`,
`transparent`).

### Tablet
tablet: N/A — codeeditor has no discrete small tap-target sub-controls of any kind (no
icon/button/stepper anywhere in its DOM — contrast breadcrumb's ellipsis button or carousel's
arrow/indicator pair, which is exactly what makes those `needs-specific`). The entire surface is
one large content-editable region whose box size is set explicitly by the page author per instance
(every state-matrix instance in the preview is ≥110px tall × ≥260px wide, and the component has no
intrinsic-height default to shrink below in the first place — see Density above), well clear of any
`--zk-touch-target-min` concern. CodeMirror's own touch-typing/selection/scroll interaction is a JS
concern internal to the library and works identically at any box size — unaffected by the tablet
CSS bundle either way, the same "unaffected either way" reasoning carousel's own JS-driven swipe
gesture already documents for a different component.

### Dark color scheme
dark: dark-values — `--zk-codeeditor-background`: `--zk-color-surface-container-lowest`, so the dark editor
takes the dark page's neutrals; `--zk-codeeditor-dark-border-color[-hover]`: `--zk-codeeditor-border-color[-hover]`,
and the gutter's edge `--zk-codeeditor-gutter-border-color`, because the fill is then a neutral of the scheme

## States to evaluate
- [ ] default (light, resting)
- [ ] hover
- [ ] focus-within (no layout shift; ring visible)
- [ ] disabled (dimmed root + inert text area; the tooltip still shows)
- [ ] readonly (renders identically to default — confirm no accidental divergence)
- [ ] gutter present (lineNumbers=true, default)
- [ ] gutter absent (lineNumbers=false — subtree missing, not hidden)
- [ ] disabled, hover (border-color must NOT move off c1)
- [ ] dark surface, resting (full repaint: root + editor + gutter + light-alpha frame)
- [ ] dark surface on a light page, hover (border change must clear 3:1 against the resting border)
- [ ] dark surface, focus + hover (focus must win — the dark hover rule sits later at equal specificity)
- [ ] explicit height set (cave/editor fill it, no collapse)

## T3 wrapper boundary

codeeditor is T3: CodeMirror 6 owns and writes the `.cm-*` DOM tree below `.z-codeeditor-cave`. ZK
only renders `.z-codeeditor` (the root `<div>`) and `.z-codeeditor-cave` (the empty mount point).
Unlike goldenlayout's GoldenLayoutJS, CodeMirror's own base theme is applied via an *unlayered*
runtime `<style>` StyleModule tag rather than an imported stylesheet the theme replaces wholesale —
so the handful of anchor classes below are styled by **beating** that injected stylesheet
(`!important`, recorded per-row in Expected values and in `important-inventory.md`), not by writing
into a vacuum the way goldenlayout's `lm_*` selectors are.

```yaml
wrapper-selectors:
  - .z-codeeditor
  - .z-codeeditor-cave
  - .z-codeeditor-dark        # modifier, not a distinct element
  - .z-codeeditor-disabled    # modifier, not a distinct element
styled-internal-selectors:
  # CodeMirror-injected but a legitimate, intended styling surface under .z-codeeditor scope:
  - .z-codeeditor .cm-editor
  - .z-codeeditor .cm-editor.cm-focused
  - .z-codeeditor .cm-scroller
  - .z-codeeditor .cm-gutters
forbidden-selectors:
  # Generated per-token highlight spans carry INLINE style from HighlightStyle — there is no
  # stable class to select, and none should be invented:
  - ".z-codeeditor .cm-content span[style]"
  # Never emitted by the CE extension set (_baseExtensions has no highlightActiveLine/drawSelection)
  # — authoring a rule here is dead CSS today and risks becoming a false "it's themed" assumption
  # if an EE build later enables the extension without a matching CSS review:
  - ".z-codeeditor .cm-activeLine"
  - ".z-codeeditor .cm-activeLineGutter"
  - ".z-codeeditor .cm-selectionLayer"
  - ".z-codeeditor .cm-selectionBackground"
  # CodeMirror's own StyleModule-generated hash classes (implementation detail, not a public
  # styling surface — content differs per CodeMirror build/version):
  - ".z-codeeditor [class^='ͼ']"
theme-bridge:
  strategy: token-passthrough   # ZK core itself bridges: its widget JS reads var(--zk-codeeditor-token-*, <fallback>)
                                # strings and hands the resolved value to CodeMirror's own
                                # HighlightStyle/EditorView.theme JS APIs — CodeMirror itself has no
                                # native CSS custom-property theming hook.
  available: true               # true via ZK-core's JS-level bridge; CodeMirror's OWN mechanism has none
  variables:
    # ZK-core-authored, consumed only inside widget JS — never inside this component's own CSS file:
    - --zk-codeeditor-token-keyword
    - --zk-codeeditor-token-string
    - --zk-codeeditor-token-comment
    - --zk-codeeditor-token-number
    - --zk-codeeditor-token-function
    - --zk-codeeditor-token-type
    - --zk-codeeditor-token-variable
    - --zk-codeeditor-token-tag
    - --zk-codeeditor-token-attribute
    - --zk-codeeditor-token-meta
    - --zk-codeeditor-active-line   # documented, but never emitted by the CE extension set — see forbidden-selectors
```
