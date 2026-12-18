# Brand-Color Override

Marble ships a blue brand palette, but enterprise customers routinely need "make it
*our* brand color." Marble exposes this as a **seed override**: set one CSS custom
property — `--zk-color-primary` — and the whole theme re-derives a coherent palette
from it. No forking, no build step, no theme recompilation. The container tints,
state-layer overlays, focus ring, and every selected-row tint all
cascade from that single value.

## How it works

Each semantic **role** (primary, error, warning, success) is a *seed*. Its two
partners — the `*-container` fill and the `on-*-container` foreground — are **derived**
rather than hand-picked, by `oklch(from …)` relative color or, for the status containers,
a tint ([Derivation reference](#derivation-reference)). So a new seed re-tints them
automatically, except the warning container, a tint of `--zk-color-status-warning`.

`secondary` is the exception: it is **not** a seed. MD3 builds secondary out of the
source color (same hue, lower chroma), so Marble derives it from `--zk-color-primary`
and its container pair then derives from *that* — a two-level relative color, which
browsers resolve through `var()` (verified in Chrome). One consequence worth knowing:
overriding primary alone re-tints secondary too, which is the point — a literal
secondary would leave a blue-grey accent beside an orange-brown primary under
`data-brand="copper"`. This is defined once in
[_colors.css](../../zul/src/main/resources/web/zul/css/tokens/_colors.css):

```css
--zk-color-primary: #376fd0;                                                       /* seed */
--zk-color-primary-container:    oklch(from var(--zk-color-primary) 0.92 calc(c * 0.25) h);
--zk-color-on-primary-container: oklch(from var(--zk-color-primary) 0.23 calc(c * 0.45) h);
```

`oklch(from <seed> L c h)` keeps the seed's **hue** (`h`) and a scaled **chroma**
(`calc(c * k)`), but pins an **absolute lightness** (`L`). That absolute tone is the
whole point: a fixed-ratio blend (`color-mix`) inherits the seed's own lightness, so a
container tuned for the default blue turns out too dark for a teal or too pale for a
yellow. Pinning `L` makes **every hue land at the same tone** — the container stays
light and the on-container stays dark for *any* brand color. It's MD3's tonal-palette
model in miniature (light containers ≈ tone 90, dark on-containers ≈ tone 20–40).

Two more things already track the seed with **no extra work**, because they were
authored against `--zk-color-primary` from the start:

- **State-layer overlays** (hover / focus / pressed) — built from `currentColor`
  or `color-mix()` of the seed plus the `--zk-state-*-opacity` tokens.
- **The keyboard focus ring** — `--zk-focus-ring`, which is built from `--zk-color-primary`.

So overriding the seed is genuinely a one-line change for the common case.

## How to rebrand

**From `zk.xml` (no CSS file)** — set the library property to your seed or to a built-in
preset name:

```xml
<library-property>
    <name>org.zkoss.theme.marble.brand</name>
    <value>#6a1b9a</value>   <!-- #rgb | #rrggbb | default | slate | copper -->
</library-property>
```

A hex seed is rendered as a `<style>` with two rules, `:root{--zk-color-primary:#6a1b9a}` and
its dark counterpart (see [Dark scheme](#dark-scheme)), right after the theme stylesheets
(before the page's own `<?link?>` CSS, which can still override it);
a preset name is rendered as `data-brand` on `<html>`. Either way it is in the page, so
there is no flash. Other formats are logged and ignored. Like the density property, it
applies when ZK renders the whole HTML document (a top-level ZUL page); runtime
`MarbleBrand.apply(...)` still overrides it.

**With CSS** — for more than the primary seed, add your override **after** the theme CSS loads (later in the cascade wins), scoped
to `:root` so it reaches body-appended popups (menus, modal windows, notifications)
too:

```css
:root {
    --zk-color-primary: #6a1b9a;   /* your brand color — everything else derives */
}
```

For a fuller rebrand, override the other seeds as well; each re-derives its own
container pair, except that the warning container is a tint of the status accent
`--zk-color-status-warning`, so override that one along with the warning seed. Declaring
`--zk-color-secondary` is how you **opt out** of deriving it from primary — useful when the
brand really does have a second, independent accent:

```css
:root {
    --zk-color-primary:   #6a1b9a;   /* brand purple */
    --zk-color-secondary: #00897b;   /* opts out of the primary-derived default */
    --zk-color-error:     #c62828;
    --zk-color-warning:   #ef6c00;
    --zk-color-status-warning: #ffa726;   /* accent of chips, progressmeters and the warning container */
}
```

That's the whole contract: **set the seed(s); the palette follows.**

### Dark scheme

Under `data-color-scheme="dark"` (or `"auto"` on a dark OS) Marble switches each seed to its
dark tone with `light-dark()` ([dark-mode.md](dark-mode.md)). A plain
`:root{--zk-color-primary:X}` rule replaces that declaration, so **X is used as-is in dark**:
a declaration cannot derive from the value it replaces. A mid-to-dark brand color then falls
well below 4.5:1 on the dark surface as text, icon and focus color. The label on the filled
surface derived from it stays legible ([the `-fill` cap](#filled-surfaces-stay-legible-on-any-seed--the--fill-cap)).

Two ways to give your seed its dark tone:

- Set `org.zkoss.theme.marble.brand` to the hex: it renders both rules.
- Or add, **after** your `:root` rule:

  ```css
  :root:where([data-color-scheme="dark"], [data-color-scheme="auto"]) {
      --zk-color-primary: light-dark(#6a1b9a, oklch(from #6a1b9a 0.83 min(0.09, c) h));
  }
  ```

  The light branch repeats the light seed, so the light scheme (no attribute, `light`, or
  `auto` on a light OS) is unchanged. The selector has the specificity of the plain `:root`
  rule, so it must come after it.

Every other seed follows the same rule as primary: a plain `:root` value is used as-is in
dark. For its dark tone, copy that role's dark branch from
[_colors.css](../../zul/src/main/resources/web/zul/css/tokens/_colors.css) and put your seed
in both branches (for `--zk-color-error`:
`light-dark(X, oklch(from X 0.84 calc(c * 0.45) h))`). Only the primary seed's dark rule does
not combine with a `data-brand` preset: the preset's own dark rule
(`:root[data-brand="…"]:where(…)`) is more specific and wins.

## Filled surfaces stay legible on any seed — the `-fill` cap

The primary and secondary containers are tone-pinned, the error, warning, success and info ones a
light tint of the surface, and every on-container is tone-pinned, so that pair is legible for *any*
seed lightness (measured ≥ 6.6:1 across blue/green/yellow/violet). **Solid role fills**
are handled too, via a small set of capped `-fill` tokens:

```css
--zk-color-secondary-fill: oklch(from var(--zk-color-secondary) min(l, 0.54) c h);
```

`min(l, 0.54)` **caps the fill's lightness** — it darkens a color only when it is
lighter than the cap, and leaves already-dark colors (primary, error) untouched. `0.54`
is the highest cap where white text clears WCAG AA (≥ 4.5:1) on *every* hue, including
worst-case cyan/lime. So a filled role/status surface stays legible whatever brand hue the
customer seeds — no per-role foreground override. In light it keeps **white text**. In dark the
fill is lifted and takes a dark label, except for a role seed below OKLCH lightness 0.6, which
keeps the capped fill and its white label; a status fill is always lifted and takes
`--zk-color-on-status`.

These `-fill` tokens back the filled **utility classes** `.z-bg-primary`,
`.z-bg-secondary`, `.z-bg-error`, `.z-bg-success`, `.z-bg-warning`, `.z-bg-info` — the
supported way to paint a button or surface with a role/status color. Use those (rather
than the raw seed) whenever you put white text on a colored fill:

```xml
<button label="Save" sclass="z-bg-secondary" />   <!-- fill auto-capped; white text legible -->
```

Residual limit: `-fill` produces pure white-legible fills only down to a mid-luminance
floor — a genuinely *mid*-toned vivid seed where neither black nor white can reach 4.5:1
is unreachable by any fill-only rule. And the base `.z-button` default fill uses the raw
`--zk-color-primary` (fine at Marble's blue); for a **light** primary rebrand, either
paint buttons with `.z-bg-primary` or override `--zk-color-on-primary` to a dark value.
Full automatic foreground selection (MUI/Ant style) needs `contrast-color()`, not yet
baseline; see [auto-contrast-text.md](auto-contrast-text.md).

## What is NOT re-tinted (by design)

- **Neutral surfaces** — the `--zk-color-surface*` ramp carries a faint cool tint
  that is part of Marble's identity. It is *not* re-tinted from the brand seed:
  re-tinting the entire chrome from an arbitrary brand color is high-risk and out of
  scope for this recipe.
- **Status colors** — `--zk-color-status-{success,warning,error,info,neutral}`
  are an independent semantic palette (success is always green, etc.; of the badges, only info and
  neutral use it). They do not
  track the brand seed.

Override any of these directly if you need to.

## Fine-tuning a single derived tone (escape hatch)

The derived tokens are plain custom properties, so if one auto-derived tone isn't
quite right for your brand, **pin it directly** — no special variable is required:

```css
:root {
    --zk-color-primary: #6a1b9a;
    --zk-color-primary-container: #ede7f6;   /* pin just this one; the rest still derive */
}
```

## Derivation reference

Each derived token is `oklch(from <seed> L c h)` with a pinned `L` and a chroma scale `c`. The
seed, `L` and `c` of every derived token are in
[_colors.css](../../zul/src/main/resources/web/zul/css/tokens/_colors.css).
`secondary` derives from the **primary** seed; each `*-container` / `on-*-container` derives from
its own role's seed. The error, warning, success and info containers are the exception: each mixes a
status color into `--zk-color-surface` with `color-mix(in oklab, …)`, a small share in light and a
larger one in dark, so a status surface is a tint of its accent. The accent is the role's seed,
`--zk-color-status-warning` for warning and `--zk-color-status-info` for info.

`L` was set to each legacy hex's measured OKLab lightness and the chroma scale `k` to
its measured chroma level, so the **default** palette reproduces the previous look
within a small, verified ΔE; the status tints are lighter than the legacy containers on purpose.
The `--zk-color-warning-container` takes the amber accent because a tint of the orange seed reads as the same
peach as `--zk-color-error-container` side by side. `color.spec.ts` guards the hue gap between the two.

Three seeds are intentionally not at their legacy hex, so the "reproduces the previous look"
claim does not cover them: `secondary` is derived from primary rather than set as a teal
literal; `--zk-color-warning` is a darker, slightly redder seed than the legacy `#ed6c02`, and
`--zk-color-success` an emerald instead of the legacy green, because both seeds are used as
text and must hold 4.5:1 on white and on their own hover tint (`#ed6c02` measured 3.11:1 on
white).

**Browser support:** relative-color `oklch(from …)` with `l` and `h` arithmetic computes
correctly in Chrome 122+, Safari 18+ and Firefox 128+, Marble's browser baseline; Chrome 119–121
and Safari 16.4–17.x implement it only partially.

## Built-in presets + the `MarbleBrand` runtime switcher

The seed-override contract above is the customer's *own-brand* path (a static `:root`
rule). On top of it, Marble ships three **built-in brands** — **Blue** (the default), **Slate** and
**Copper** — exposed as a runtime switch — useful for letting an end user pick a brand, or for demos. Each preset
is nothing more than the single-seed override, keyed off a `data-brand` attribute on the
document root, defined in
[_colors.css](../../zul/src/main/resources/web/zul/css/tokens/_colors.css):

```css
:root[data-brand="slate"]  { --zk-color-primary: #506274; }
:root[data-brand="copper"] { --zk-color-primary: #b45309; }
```

`:root[data-brand="…"]` (specificity 0,2,0) beats the base `:root` block (0,1,0), so it
wins regardless of bundle order. There is **no `default` block** — the default (Marble
blue) is just the base `:root`, reached by removing the attribute. All three brands are
mid-to-dark, so the literal white `--zk-color-on-primary` stays AA on their solid fills;
a light preset would also need `--zk-color-on-primary` (the caveat above).
Each preset also carries its own dark rule, `:root[data-brand="…"]:where([data-color-scheme="dark"], [data-color-scheme="auto"])`,
which gives its seed the dark tone (and Copper its dark secondary), so a preset needs no
[dark recipe](#dark-scheme).

Flip a preset from Java with the `MarbleBrand` helper
([MarbleBrand.java](../../zul/src/main/java/org/zkoss/zul/theme/MarbleBrand.java)):

```java
MarbleBrand.apply(MarbleBrand.Brand.SLATE);     // whole app
MarbleBrand.apply(MarbleBrand.Brand.DEFAULT);   // removes data-brand → back to blue
// Presets: DEFAULT (blue), SLATE, COPPER
```

**Whole-app only — by design.** Unlike density (`MarbleDensity`), which re-points size
tokens as *literals* so its `data-density` attribute works at any scope, the brand
presets override only the seed and rely on the `oklch(from …)` derivations declared at
`:root`. A `data-brand` on a descendant would *not* re-derive the containers there (they
resolved at `:root` and inherit frozen), and a brand is an app-wide identity anyway — so
`MarbleBrand` exposes a single whole-app method. Prefer the `org.zkoss.theme.marble.brand`
library property or the static `:root` rule (above, with its [dark rule](#dark-scheme) when the
app offers dark) for a fixed default; the runtime helper runs after first paint and can flash
(FOUC).

**Try it:** the `usecase/brand-switcher.zul` showcase page (nav: *Use Cases → Brand
Presets*, deep link `usecase/index.zul#usecase/brand-switcher`) has clickable swatches, a
live component preview, and the adoption snippets.
