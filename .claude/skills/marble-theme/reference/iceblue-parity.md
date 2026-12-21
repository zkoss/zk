# IceBlue parity and the `--zk-*` public API

**The fact that governs everything here:** IceBlue's `--zk-*` properties are **not internal
implementation — they are a documented public API** since ZK 10.3.0. The official page
`https://github.com/zkoss/zkdoc/blob/master/zk_style_customization_guide/css_variables.md` (tagged
`supported-since version="10.3.0"`) promises:

> "ZK provides hundreds of CSS custom properties for easy theming and customization **without LESS
> compilation**." … "**Override ZK CSS variables in your own CSS file**"

So those names are a product promise, not a detail. And 10.3.0 is *recent* — replacing it in 11.0
would mean shipping a customization API and retiring it one version later. The damage to trust
exceeds the technical breakage.

## The measured break

Almost every IceBlue `--zk-*` name is gone from Marble, so old overrides silently stop working.
Recompute the overlap by listing the distinct names of each theme with
`grep -ohE -- '--zk-[a-z0-9-]+'` and comparing the two lists.

The few survivors are mostly coincidence rather than design: `--zk-color-primary`,
`--zk-input-height`, `--zk-input-border-color`, `--zk-popup-border-color`,
`--zk-cascader-border-color`, `--zk-searchbox-border-color`, `--zk-signature-border-color`,
`--zk-messagebox-icon-size`, and four `--zk-rangeslider-*`.

**The sharpest evidence is the official documentation's own example.** It uses 7 tokens; **6 do
not exist in Marble** — `--zk-base-border-radius`, `--zk-color-primary-dark`,
`--zk-border-radius-small`, `--zk-border-radius-large`, `--zk-base-title-font-family`,
`--zk-base-font-size`. A customer who followed the docs gets **silent** failure on upgrade: no
error, nothing applies. That is the worst failure mode there is.

**At the component layer it is worse than a naming-style difference.** `--zk-button-*`: IceBlue
and Marble each define a set of names, and **no name overlaps**. Both describe the same thing — a button's colours, borders, radius —
and not one name matches. That is not an inevitable consequence of MD naming; it is simply
alignment work that was never done.

## Why "just use MD names everywhere" is wrong

1. **What breaks is a promise, not an implementation.** A major version may break things, but the
   legitimacy comes from *a better replacement* plus *a migration path*. Right now: most names gone,
   no mapping table, no aliases, and silent failure. All three missing.
2. **It welds a design language into a framework contract.**
   `--zk-color-surface-container-highest` presupposes MD3's tonal-elevation model. Build a Fluent-
   style or bespoke enterprise theme and that name is either meaningless or misleading. **A
   framework's variable vocabulary should not be bound to any one design language.**
3. **It destroys cross-theme portability.** An override a customer writes for Marble should *partly*
   survive a move to a non-MD theme — "make the primary colour corporate red" holds in any theme.
   If every name is MD vocabulary, that portability is zero and every theme switch is a rewrite.

## The three-tier model

Classify each token by **whether the concept is bound to a specific design language**, and give
each tier a different stability promise.

| Tier | What it is | Naming | Promise |
|---|---|---|---|
| **0 — framework-neutral contract** | ZK's own vocabulary; true in any theme | **Keep IceBlue's existing names** | Stable across major versions. This *is* ZK's API |
| **1 — design language** | Concepts only this design language has | MD naming, freely | No cross-theme existence promise |
| **2 — component `--zk-<comp>-*`** | Fully neutral ("a button's background" exists in every theme) | Should be **consistent across themes** | The worst-aligned layer today, and the one most worth fixing |

**The one-line test:**

> *"After switching to a Fluent Design theme, does this name still make sense?"*
> Yes → Tier 0 or 2, use ZK-neutral naming. No → Tier 1, MD naming is fine.

Tier 0/2 protect upgrade smoothness and cross-theme portability; Tier 1 keeps MD3's expressive
precision without diluting it for the sake of neutrality.

### Per-family verdicts

| Family | Tier | Action |
|---|---|---|
| `--zk-color-{primary,secondary,error}` | 0 | Keep; `primary` already matches. **Restore** IceBlue's `-dark`/`-light`/`-lighter` as aliases |
| `--zk-color-{success,warning}*` | 0 | Keep (IceBlue has none → pure addition) |
| `--zk-color-on-*` | 0 | Keep; **add** `--zk-text-color-*` aliases for old users |
| `--zk-color-surface-container-{lowest…highest}` | **1** | MD3 tonal elevation — keep MD naming; a non-MD theme can collapse them all to one background |
| `--zk-color-{outline,outline-variant}` | 0 | Keep; alias `--zk-base-border-color` |
| IceBlue's `accent*`, `background1/3`, `grey-*` | 0 | **Must be kept as aliases** |
| `--zk-spacing-N` | 0 | Keep (4px grid is industry convention, not MD-specific; IceBlue has none → zero breakage) |
| `--zk-shape-corner-*` | 0 (MD-ish name) | Keep the name **and** alias IceBlue's radius names — renaming costs more than it returns |
| `--zk-shape-{button,input,card,dialog,menu}` | 2 | Keep — this is the good pattern |
| `--zk-typescale-*` | **1** | Keep MD naming, **but** retain `--zk-base-font-size` + `--zk-font-size-{x-small…x-large}` as neutral Tier-0 entry points |
| `--zk-elevation-{0..5}` | 0 | Keep (IceBlue scatters many per-component shadows → consolidate the other way) |
| `--zk-state-*-opacity` | **1** | Keep, **but** retain IceBlue's `--zk-{hover,focus,active,disabled,selected,checked}-*` as Tier-0 entry points |
| `--zk-motion-*` | **1** | Keep (IceBlue has no equivalent → zero breakage) |
| `--zk-index-*` | 0 | Keep; alias `--zk-base-popup-z-index` |
| `--zk-<comp>-*` (most names) | 2 | ⚠️ **The work that matters**: compare family by family against IceBlue's names and reuse wherever possible |

The proposed compatibility layer is **one file** of aliases for the most-used globals.
Cheap, and it buys "an existing customer's override still works".

## Important context that changes the framing

**Marble and IceBlue are two *parallel* theme choices, not a migration path.** ZK 11.0 makes
Marble the default and splits IceBlue out as a separately selectable theme so legacy apps upgrade
unchanged. Under that ruling **Marble owes IceBlue's vocabulary no compatibility** — which
dismisses the decision items premised on it owing some. The "dead" IceBlue names are a
*different vocabulary*, not a broken API, and FA-dependent apps stay on IceBlue.

Read the analysis above as the case for *voluntary* alignment where it is cheap (Tier 2 especially),
not as an obligation.

## Porting Marble's utility CSS back to IceBlue

Assessed 2026-07-28: technically feasible, but **not "copy 9 CSS files"**. Two blocking
prerequisites, both of which are really naming/foundation work rather than build work:

1. **The utility layer references many tokens that IceBlue does not have** (only
   `--zk-color-primary` exists in both). The whole spacing / shape / typescale / elevation / z-index / semantic-colour foundation has to go
   first.
2. **IceBlue has no `@layer` at all** (measured: 0 occurrences). Marble's utilities rely on
   `@layer zk-utilities` sorting last to beat component styles. Dropped into IceBlue without a
   layer mechanism, `.z-p-3` and `.z-button` have identical specificity `(0,1,0)` and the utility
   sits in the **earliest-loaded** `norm.css.dsp` → **component styles win and the whole utility
   set silently does nothing.**

A third suspected blocker was **eliminated by measurement**: `zkless-engine` compiles modern CSS
fine — `@layer`, `@container`, `@scope` and `oklch(from …)` all pass through unchanged. The one
prerequisite is bumping its `less` dependency from `^3.13.1` to `^4.x`: **LESS 3.13.1 silently
miscompiles 9 places** (the brand-colour derivation tokens, `z-grid-fill`, `grid-column: 1 / -1`)
while the build still exits 0.

## Theme Pack palettes

The Theme Pack palettes (zkmax `web/zkmax/css/themepack/<name>.css.dsp`) are `:root{--zk-*}` CSS; only the
dark ones (loading and slider images) and the WCAG ones (focus rings, no animated images) add other rules. They reference
IceBlue token names, of which only `--zk-color-primary` exists in Marble. CSS ignores unknown custom
properties, so those compile, deploy, and **no-op**. The palettes travel with IceBlue, because they are
written in its vocabulary.

## IceBlue release build and Marble on zkThemeTemplate master

`zkThemeTemplate/release/build.sh`, on `master`, makes the iceblue and iceblue_c jars from the LESS of
whatever tree the `zkThemeTemplate` checkout holds. Marble is pure CSS: once it lands on that repo's
`master`, the next clean release build has no LESS to compile and fails, later and for someone else. As
long as IceBlue stays on LESS (open, see `doc/spec/css-dsp-file-structure.md` § 4), the release needs a
tree that keeps it, for example a branch cut from `master` before Marble lands. The existing `iceblue`
branch is not one: it is pure CSS too, and its own build makes neither of the two jars.

## Theme jars: missing files, fallback and Font Awesome

- **Missing file in a theme jar:** first check the same theme jar of the same ZK version. Describe a gap between versions as a version mismatch, not as a property of the theme itself.
- **RD documents** mention only supported themes (ZK 10+: iceblue_c and Theme Pack). breeze, sapphire, silvertail and atlantic have been deprecated since 10.0.0.
- **Fallback:** if a legacy theme lacks a file that another theme has under a different name (`button.css` vs `button.css.dsp`), fall back within that legacy theme. Files that only Marble has (`reset.css`, `reset-embed.css`) do not fall back.
- **A jar theme serves only its own CSS:** `StandardThemeProvider.beforeWidgetCSS` passes zul's widget CSS through `ServletFns.resolveThemeURL`, which rewrites `~./` to `~./<theme>/` for every jar theme other than Marble, with no fallback to zul's copy. A Marble CSS change therefore never reaches iceblue, iceblue_c or the Theme Pack: fix a defect seen only under one of them in zkThemeTemplate or its palette in `../zkcml/zkmax/src/main/resources/web/zkmax/css/themepack/`, and test it under that theme (`IceBlueOnly`), since on Marble the test passes without exercising the fix.
- **Font Awesome** (the stylesheet and the font files) has been in the separate legacy theme jars only (iceblue and iceblue_c, which also serve the Theme Pack and WCAG themes) since 11.0. The default theme, Marble, does not include it. When you fix a problem in a legacy theme, zul must handle two cases: the default theme, and an extra legacy theme jar loaded alongside it. Do not restore legacy theme assets into zul. To detect the default theme, call a named method such as `isDefaultTheme()`; do not write `getThemeFileSuffix() == null` at the call site.
