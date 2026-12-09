# Component: timepicker (theme design)
tier: T1
category: input
preview: ${PREVIEW_URL}/timepicker.zul
rules: see .claude/skills/zk-component-rules/components/timepicker.md
contract-approved: true
zk-version: 10.2.1-jakarta
js-source-files:
  - zkmax/src/main/resources/web/js/zkmax/inp/Timepicker.ts  (in the zkcml repo)
  - zkmax/src/main/resources/web/js/zkmax/inp/mold/timepicker.js  (delegates to ComboWidget.$redraw)
js-source-hash: 64eba4112b076c7eea3def04a9630731319d58f297d41ab5157b9890b2e56cce
closest-sibling: timebox (via combo-trio pattern)
mockup-needed: N
mockup-rationale: ZKDoc canonical image ZKCompRef_Timepicker.png exists; Marble's token-swap of the input chrome matches the ZKDoc default appearance — no structural redesign.

## References
- MUI CSS: Inputs/OutlinedInput.css (input chrome); Inputs/Select.css (popup list)
- `doc/spec/DESIGN.md` sections (cited below as `DESIGN.md "<heading>"`): "Typography" (input typography — body-medium), "Corner Radii" (corner-extra-small for inputs), "Border Rules" (1px outline), "State-Layer Overlays" (disabled opacity), "Elevation / Shadow", "Brand & Status Colors"
- Iceblue baseline: doc/contracts/baselines/timepicker-iceblue.png (captured 2026-06-08)
- ZKDoc canonical: https://github.com/zkoss/zkdoc/blob/master/zk_component_ref/images/ZKCompRef_Timepicker.png
- HTML contract: doc/contracts/timepicker.html (mockup-needed: N — skip)

## Design Contract

The timepicker input chrome follows the Marble outlined-input pattern: `1px solid --zk-color-outline` border on the root span, `--zk-shape-corner-extra-small` radius, `--zk-typescale-body-medium-size` font for both the input text and the popup option list. The clock-icon button shares the right border radius of the root span and uses `--zk-color-on-surface-variant` for the icon color. On hover the border brightens to `--zk-color-on-surface`; on focus-within the border-color becomes `--zk-color-primary` and the second pixel of the focus ring is drawn by an always-present `::after` **overlay** (`inset 0 0 0 1px --zk-color-primary`, transparent at rest). The ring lives on the overlay (`pointer-events:none`, clipped to the rounded shape by the root's `overflow:hidden`) so it paints above both children and reads uniformly across the field. The border-WIDTH stays `1px` so the field does not resize on focus (a `border-width:2px` increase would shrink the border-box content area and the min-height-pinned input/button would force the root 2px taller; see `marble-theme reference/focus-affordance-no-layout-shift.md`). The root sets `overflow: hidden` to clip the focus overlay (and any child background) to the rounded corners. The disabled state applies `opacity: var(--zk-state-disabled-opacity)` to the root via the `.z-timepicker-disabled` class. The readonly state reads as an **active** outlined field (transparent input, `cursor: pointer`) — not disabled — because a readonly timepicker is still interactive (the popup opens); the greyed treatment is reserved for `disabled`, matching the readonly combobox/datebox/bandbox (see `doc/spec/component-state-model.md` and ZK-6122). The detached dropdown popup is aligned with the canonical combobox dropdown: `position: absolute` with `z-index: 1600` (ZK detaches the popup to `<body>` and sets inline `left`/`top`, which require a positioned box), a `4px` top-margin gap below the trigger, `--zk-elevation-dropdown` box-shadow, `--zk-shape-menu` radius, `--zk-timepicker-popup-bg` background, and no border (the elevation shadow defines the edge). Each popup option is `--zk-typescale-body-medium-size` with `--zk-color-on-surface` color; the selected option uses `--zk-color-primary` color; hover on an option uses `--zk-color-surface-container` background (in dark a translucent `--zk-color-on-surface`, because the popup itself is on that step). Inplace mode shows a transparent-border, transparent-background input with the button hidden. Invalid state adds `1px solid --zk-color-error` to the root.

## Outcome assertions

| id | predicate | rationale |
|----|-----------|-----------|
| M1 | `.z-timepicker` has `border-width ≥ 1px` AND `border-color ≠ transparent` | root must read as an outlined input field |
| M2 | `.z-timepicker` bbox height ≥ 28px | minimum touch target; input must not collapse |
| M3 | `.z-timepicker-input` bbox.right ≤ `.z-timepicker` bbox.right AND `.z-timepicker-button` bbox.right ≤ `.z-timepicker` bbox.right ± 2px | input + button fit inside root; no overflow |
| M4 | `.z-timepicker.z-timepicker-disabled` has `opacity < 0.5` OR children have `color` with `alpha < 0.5` | disabled state is visually apparent |
| M5 | `.z-timepicker` bbox height when `:focus-within` == bbox height at rest (±0px) | focus affordance must not resize the field — the blue ring is an inset box-shadow, not a border-width increase |
| M6 | `.z-timepicker-input` bbox does not extend past the root's rounded corner on the left edge (root `overflow: hidden`) | children (focus-ring overlay + any child bg) are clipped to the root border-radius — no square corner bleed |

## Expected values

| id | selector | property | expected (token preferred) | source |
|----|----------|----------|----------------------------|--------|
| c1 | `.z-timepicker` | border | `1px solid var(--zk-color-outline)` | DESIGN.md "Border Rules" — component default (outline) |
| c2 | `.z-timepicker` | border-radius | `var(--zk-shape-corner-extra-small)` | DESIGN.md "Corner Radii" — inputs use 4px |
| c3 | `.z-timepicker-input` | font-size | `var(--zk-typescale-body-medium-size)` | DESIGN.md "Typography" — input/placeholder size; overrides bundle default 14px |
| c4 | `.z-timepicker-disabled` | opacity | `var(--zk-state-disabled-opacity)` | DESIGN.md "State-Layer Overlays" — disabled content opacity |
| c5 | `.z-timepicker:focus-within::after` | box-shadow | `inset 0 0 0 1px var(--zk-color-primary)` | marble-theme reference/focus-affordance-no-layout-shift.md — the focus ring is drawn on an always-present `::after` OVERLAY (transparent at rest), painted above both children (`pointer-events:none`, clipped to the rounded shape by `overflow:hidden`) so it reads uniformly. Border stays 1px → no layout shift. |
| c5b | `.z-timepicker:focus-within` | border-color | `var(--zk-color-primary)` | DESIGN.md "Border Rules" — focus tint; border-WIDTH stays 1px (the `::after` overlay supplies the visual 2nd px) |
| c5c | `.z-timepicker:focus-within` | border-width | `1px` | marble-theme reference/focus-affordance-no-layout-shift.md — MUST NOT increase to 2px (that is the layout-shift bug) |
| c5d | `.z-timepicker:focus-within` | box-shadow | `none` | marble-theme reference/focus-affordance-no-layout-shift.md — the ring lives on the `::after` overlay (c5), not a root inset shadow; the root's own box-shadow stays `none` |
| c6 | `.z-timepicker:hover` | border-color | `var(--zk-color-on-surface)` | DESIGN.md "Border Rules" — Input hover border |
| c7 | `.z-timepicker-popup` | box-shadow | `var(--zk-elevation-dropdown)` | DESIGN.md "Elevation / Shadow" — shared dropdown elevation token; aligns with combobox/bandbox |
| c8 | `.z-timepicker-popup` | border-radius | `var(--zk-timepicker-popup-radius)` → `var(--zk-shape-menu)` | DESIGN.md "Corner Radii" — shared menu/dropdown radius token; aligns with combobox/bandbox |
| c9 | `.z-timepicker-popup` | background-color | `var(--zk-timepicker-popup-bg)` (→ `--zk-color-surface`; in dark `--zk-color-surface-container`) | popup-tokens.md — all floating popups share this surface token |
| c16 | `.z-timepicker-popup` | position | `absolute` | floating-popup-in-body.md — ZK detaches popup to `<body>` and sets inline `left`/`top`; without `position: absolute` those offsets are inert and the popup falls to bottom-left of body flow |
| c17 | `.z-timepicker-popup` | z-index | `1600` | align with combobox/bandbox dropdown stacking (datebox calendar uses 1700) |
| c10 | `.z-timepicker-option` | font-size | `var(--zk-typescale-body-medium-size)` | DESIGN.md "Typography" — option list text at input density |
| c11 | `.z-timepicker-option-selected` | color | `var(--zk-color-primary)` | DESIGN.md "Brand & Status Colors" — selected state uses primary |
| c12 | `.z-timepicker-inplace .z-timepicker-input` | background-color | `transparent` | DESIGN.md — inplace hides chrome; transparent bg |
| c13 | `.z-timepicker-inplace .z-timepicker-button` | visibility | `hidden` | DESIGN.md — inplace hides the button |
| c14 | `.z-timepicker:has(.z-timepicker-invalid)` | border-color | `var(--zk-color-error)` | DESIGN.md "Brand & Status Colors" — error/invalid uses error color. ZK puts `.z-timepicker-invalid` on the INPUT child; `:has()` tints the root border. Rule carries `transition:none` (the base border-color transition restarts every recalc while `:has()` matches, stranding the error color at the transition start). |
| c15 | `.z-timepicker-readonly .z-timepicker-input` | cursor | `pointer` | readonly is interactive (the popup opens) → active affordance, not disabled; only `cursor:pointer` signals the popup. See doc/spec/component-state-model.md + ZK-6122. |
| c15b | `.z-timepicker-readonly .z-timepicker-input` | background-color | `transparent` (rgba(0,0,0,0)) — MUST NOT be `surface-container` | readonly reads as an ACTIVE outlined field like the editable timepicker and readonly combobox/datebox/bandbox; the grey/dimmed treatment is reserved for `disabled`. Input is made non-typeable by ZK's `readonly` attribute, not by styling. |
| c18 | `.z-timepicker` | overflow | `hidden` | components/timepicker.md — clips the `::after` focus-ring overlay (and any child background) to the root's `border-radius` so the rounded corners read correctly. |
| va1 | `.z-timepicker` (root) | vertical-align | `middle` — Safari 18 gives an inline-flex box whose first item is an empty input the input's bottom edge as its baseline, so an empty field sat about 14px off the text line and jumped when typed into; centring the box avoids it (WebKit bug 294558, fixed in Safari 26; B50-3032885, B50-ZK-577). Side effect: text beside the field sits about 1px above the field centre | `doc/spec/DESIGN.md` form-row alignment |

## State matrix

| state | selector | properties to check |
|-------|----------|---------------------|
| default | `.z-timepicker` | c1, c2, c18 |
| hover | `.z-timepicker:hover` | c6 |
| focus-within | `.z-timepicker:focus-within` (ring on `::after`) | c5, c5b, c5c, c5d (M5) |
| disabled | `.z-timepicker.z-timepicker-disabled` | c4 (M4) |
| readonly | `.z-timepicker.z-timepicker-readonly .z-timepicker-input` | c15, c15b |
| inplace-blurred | `.z-timepicker.z-timepicker-inplace .z-timepicker-input` | c12 |
| inplace-button | `.z-timepicker.z-timepicker-inplace .z-timepicker-button` | c13 |
| invalid | `.z-timepicker:has(.z-timepicker-invalid)` (class is on the input child) | c14 |
| popup-default | `.z-timepicker-popup` | c7, c8, c9, c16, c17 |
| popup-option | `.z-timepicker-option` | c10 |
| popup-option-selected | `.z-timepicker-option.z-timepicker-option-selected` | c11 |

## States to evaluate
- [ ] default
- [ ] hover
- [ ] focus-within (use `:focus-within` — focus target is the inner input)
- [ ] disabled
- [ ] readonly
- [ ] inplace (blurred and focused sub-states)
- [ ] invalid (constraint violated)
- [ ] popup open — option list, selected option highlight
<!-- buttonVisible-false intentionally NOT evaluated: Timepicker extends DateTimeFormatInputElement
     (not ComboElement), so it has no setButtonVisible — the .z-timepicker-button.z-timepicker-disabled
     state is structurally unreachable. Setting buttonVisible="false" in ZUL throws a 500. The matching
     CSS rule in timepicker.css is dead code (flagged for removal). -->
