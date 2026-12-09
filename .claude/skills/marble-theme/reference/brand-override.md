# Brand-colour override

**The promise to the customer:** override **one** seed token, `--zk-color-primary`, and a
coherent palette derives from it — containers, overlays and the focus ring all follow. Before
this existed, the palette was hardcoded and a rebrand left every container fill stuck on the old
blue.

The customer-facing contract is `doc/spec/brand-override.md`. This file records *why* it is built
the way it is, so nobody re-opens the decision.

## The mechanism: `oklch()` relative colour, absolute tone

The derived tokens — the `container` / `on-container` pairs for the roles, plus `inverse-primary`
and the `*-fill` tokens — are derived from their role seed using relative colour syntax, for
example (`tokens/_colors.css`):

```css
oklch(from var(--zk-color-primary) 0.92 calc(c * 0.25) h)
```

`--zk-color-primary-container`, `--zk-color-secondary-container`, every `--zk-color-on-*-container`
and `--zk-color-inverse-primary` pin
**lightness to an absolute tone** while keeping the seed's hue and scaling its chroma by a per-token
factor `calc(c * k)`. The error, warning, success and info containers are status tints instead (see the
end of the next section). The `*-fill` tokens differ: in light,
`oklch(from <seed> min(l, 0.54) c h)` caps lightness at 0.54 and keeps the seed's chroma and hue
(a seed that is already darker keeps its own lightness). The seeds are primary, error, warning and success (secondary is
itself derived from primary); the light `on-<role>` whites, neutral surfaces and the `status-*`
colours (of the badges, only info and neutral use them) stay literal. See `doc/spec/brand-override.md` for the customer-facing list.

## Why not `color-mix()` — this was a real fork in the road

The first shipped implementation used `color-mix(in srgb, <seed> N%, #fff|#000)` with per-role
ratios fitted to the legacy MD3 hexes by least-ΔE. It worked for the default blue and passed
contrast and visual regression. It was then replaced, deliberately.

`color-mix()` and `oklch()` are not competitors — **`oklch` is the better engine, `color-mix` is
the better syntax**, and there were three candidate designs, not two:

| Option | Recipe | Cross-hue consistency | Auto foreground | Verdict |
|---|---|---|---|---|
| A. `color-mix(in srgb …)` | `mix(seed 23%, #fff)` | ✗ lightness drifts with hue | ✗ | shipped first, then superseded |
| B. `color-mix(in oklch …)` | `mix(in oklch, seed 23%, #fff)` | ⚠ cleaner midtones, still ratio-based → lightness still drifts | ✗ | half a fix; not worth doing alone |
| C. `oklch(from seed L c h)` | absolute tone | ✓ any hue lands at the same perceived lightness | ✓ can pick `on-*` by tone | **adopted 2026-07-07** |

**The reason this matters is the promise itself.** A fixed 23% mix applied to a dark blue and to a
pale yellow produces containers of visibly different lightness, because an sRGB ratio mix
preserves the seed's own lightness contribution. The ratios had been calibrated against the
*default blue*; a customer seeding teal or amber would get a skewed ramp. Absolute tone sidesteps
that entirely — "container = tone 92, on-container = tone 20" holds at every hue. It is a scaled-
down HCT/MD3 tonal-palette model, and the natural bridge to a full seed→palette generator if one
is ever built.

Option C also lets `on-*` foregrounds be derived by tone, which is what would remove the
mid-to-dark-seed caveat below.

**The status containers went back to a mix, on the designer's decision** (marble-issue #111 and
#115): error, warning, success and info surfaces should be a light tint of their accent over the
surface, in dark too. The drift above does not hurt them, because the accent's share is small in both
schemes and the `on-*-container` text stays tone-pinned. Do not re-pin them to a tone.

## Known limits

- **Solid-fill-only contrast.** The derivation guarantees contrast for solid fills. Light seeds
  may still require the adopter to override `--zk-color-on-primary` by hand — the caveat is
  stated in the customer spec.
- **Warning container accent.** `--zk-color-warning-container` is a tint of
  `--zk-color-status-warning`, while `--zk-color-on-warning-container` keeps the hue of the
  `--zk-color-warning` seed (`tokens/_colors.css`), so a rebrand of warning overrides both.
- **Verified once, empirically, and worth re-verifying after any minifier change:** the relative
  colour syntax survives minification, cross-hue containers land at a consistent L ≈ 0.92, and
  every `on-`/container pair clears WCAG AA. Minifiers corrupt this class of syntax silently —
  see `reference/pitfalls.md`.

## When you change any of this

Overriding the seed shifts the default container tints, which **will** fail the Playwright visual
baselines for the pages that show containers (alerts, selected rows). That is expected; it needs
a deliberate baseline-refresh pass, not a tolerance bump.
