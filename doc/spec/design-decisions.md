# Marble — Scope & Design Decisions

Records the deliberate scope boundaries and won't-do decisions for the theme, with the durable rationale for each.

## 1. Dark mode — opt-in color scheme (ZK-6361)

Marble ships a **dark color scheme next to the light default**; light stays the default and an app opts in with `data-color-scheme` (`dark`, or `auto` to follow the OS) through the `org.zkoss.theme.marble.colorScheme` library property, `<?root-attributes?>` or the `MarbleColorScheme` helper. The earlier won't-do weighed the cost of re-deriving elevation, status colors and contrast for every component; the token layer made that cost bounded: the dark palette re-declares in `light-dark()` only the role tokens, the elevations and the few knobs whose light value does not carry over, the other `--zk-<comp>-*` knobs follow, elevation is carried by surface tone, and the status colors keep their semantics at MD3's dark tones.

Light stays the default: the arguments against dark for dense transactional screens in bright offices still hold for the default, so an app opts in. The scheme is whole-app, not per region, like the brand presets. It covers Marble only; IceBlue and the Theme Pack palettes, some of them dark, do not react to it. Contract, token model and verification: [dark-mode.md](dark-mode.md).

## 2. Dedicated high-contrast theme — won't-do

A *separate* high-contrast theme is not maintained. The `@media (forced-colors: active)` override (see [forced-colors.md](forced-colors.md)) is the modern equivalent and what the industry ships. Restore accessibility affordances there, never in a parallel theme.

## 3. RTL / bidirectional support — sole remaining functional gap (backlog)

RTL is **not yet done** — the one remaining functional gap. Work required:

- Migrate the ~27 physical `left`/`right` CSS properties to logical properties (`inset-inline-*`, `margin-inline`, etc.).
- Flip directional glyphs (chevrons, arrows) under `[dir=rtl]`.
- Add an RTL Playwright project (mirrors the existing tablet-UA project pattern).

ZK itself supports `dir="rtl"`, so the gap is purely on the theme CSS side.

## 4. Theme priority = 500

Marble registers at priority **500**. Lower value = higher priority. Marble ships as the default theme of its own distribution; where it coexists with another theme, the host app sets `org.zkoss.theme.preferred=marble` (which always wins).

At **equal** priority the tie is resolved by non-deterministic `HashMap` order (a theme replaces the current only on *strictly* lower value). An adopter who needs their own theme auto-selected **without** setting `preferred` must register it at a priority `< 500`.

## 5. Fonts are set by `--zk-typescale-*` tokens

The `--zk-typescale-*` tokens, consumed at `body`/`.z-page`, replace the `org.zkoss.zul.theme.fontFamily*` and `org.zkoss.zul.theme.fontSize*` library properties (deprecated since the ZK 7.0.0 LESS era). Their only consumer was the LESS-era `ext.css.dsp`, which ZK 10 no longer requests, so setting them has no effect. To change a face or size, edit the token.

## 6. Minor open items

- **Color roles are primary + secondary.** MD3 also defines `tertiary`; omitting it is cosmetic unless a component needs a third accent.
- **Live theme editing is a single-seed color picker** (brand showcase). A multi-token playground (edit spacing/shape/typography, export a token set) is not offered.

## 7. ZK version support — selector-safe on 10.3.0.1

The 10.2.1 → 10.3.0.1 upgrade introduces **no DOM or CSS-class breakage** for Marble's `.z-*` selectors (verified via `git diff` on the ZK source and CaseFoundry migration notes). The one structural change — the tabbox scroll-arrow (`z-tabbox-left-scroll`/`z-tabbox-right-scroll`) and toolbar sibling reorder in `tab/mold/tabbox.js` — is safe because those elements are positioned `absolute` off the `.z-tabbox` root, so Marble's CSS has no sibling-order (`+`/`~`), `nth-child`, or `order:` dependency on them.

**Reusable rationale for future upgrades** — three whole categories of ZK's stock (IceBlue) LESS deltas are structurally N/A to a pure-CSS token theme like Marble:

- **LESS → `calc()` arithmetic migration** — compiles to identical CSS values; Marble already writes final values / `var()`s.
- **IE opacity-filter removal** (`filter:alpha(opacity=…)`) — Marble is modern-browsers-only and never emitted it.
- **ZK's new CSS-variable pipeline** — Marble already ships the custom-property architecture ZK is introducing.

Triage each stock bug-fix delta individually rather than porting blindly; most are not-applicable for the above reasons.

## 8. Mesh empty area (ZK-5921) — not adopted

ZK-5921 gives IceBlue's Listbox, Grid and Tree containers (`.z-*-header`, the mesh itself, `.z-*-footer`) a colour different from their cells, and moves the footer's top border from the container to the footer cells, so the area to the right of the last column (when the columns are narrower than the mesh) reads as "empty".

Marble deliberately **does not adopt** this: the header, body and footer style continues into that area, the way a filler column does in MUI DataGrid. Header containers and header cells are both transparent; the footer background (`--zk-color-surface-container-low` / `--zk-grid-foot-bg`) and its top border (`--zk-color-outline-variant`) sit on the footer container. `F102_ZK_5921Test` asserts the IceBlue model and is tagged `IceBlueOnly`.
