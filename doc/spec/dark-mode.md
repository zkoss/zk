# Dark Color Scheme

Marble has a light and a dark color scheme. The light one is the default and is what a page
renders when nothing selects a scheme. This spec defines how an app selects the scheme, how the
tokens carry it, which surfaces behave differently, and how the scheme is verified.

## The switch

The scheme is a `data-color-scheme` attribute on the document root (`<html>`):

| Value | Palette | Used `color-scheme` |
|---|---|---|
| none (default) | light, whatever the OS prefers | the browser's default |
| `light` | light, whatever the OS prefers | `light`: native controls stay light on a dark OS |
| `dark` | dark, whatever the OS prefers | `dark` |
| `auto` | follows `prefers-color-scheme` | `light dark` |

The attribute works on the document root only, like `data-brand`: the dark rules match `:root`
alone, and the derived tokens resolve there and inherit, so an attribute on a descendant changes
nothing. The scheme is a whole-app setting.

**Browser support:** `dark` and `auto` need Chrome or Edge 123+, Safari 18+ and Firefox 128+: the
dark rules use `light-dark()` (Chrome 123+), one Chrome version above the light scheme, whose
`oklch(from …)` with `l` and `h` arithmetic needs Chrome 122+, Safari 18+ and Firefox 128+.

Three ways set it:

- **`zk.xml` library property** `org.zkoss.theme.marble.colorScheme` (`light`, `dark` or `auto`,
  case-insensitive). `PageRenderer` renders it on `<html>` with the page, so the first paint is
  already in the chosen scheme. `light` renders no attribute (the default). Any other value is
  logged and ignored. Like the density and brand properties, it applies when ZK renders the whole
  HTML document (a top-level ZUL page).
- **`<?root-attributes data-color-scheme="…"?>`** on a page: it wins over the library property
  and the stored choice, which then render nothing for that attribute. A page that owns its
  `<html>` tag puts the attribute there.
- **Runtime helper** `org.zkoss.zul.theme.MarbleColorScheme.apply(Scheme)` (`LIGHT`, `DARK`,
  `AUTO`): sets the attribute through `Clients.evalJavaScript` inside an execution; `LIGHT` removes
  it. Every component, open pop-ups included, follows without a reload. Called while a top-level
  page is created, it is rendered with that page; called in a later request it runs after the
  first paint and can flash the other scheme, so use the property for a fixed scheme.
  It also stores the choice in the `zkColorScheme` cookie (30 days, Secure over HTTPS, the
  context path; HttpOnly over an HTTP AU response, but not under the EE WebSocket AU, whose client
  script sets it), `LIGHT` as `light`. `PageRenderer` reads the cookie on every top-level page
  and renders it like the property, so the choice survives a reload: a stored `light` renders no
  attribute even when the property says `dark`, and a cookie that is not `light`, `dark` or `auto`
  is ignored. Storing needs an HTTP response to the browser, so a call in a portlet, or in a thread
  attached with `Executions.activate` under the EE WebSocket transport, stores nothing. The
  WebSocket AU's script cannot replace an HttpOnly cookie an HTTP response stored earlier, so that
  earlier choice can come back after a reload.

Precedence, highest first: the page's `<?root-attributes?>`, the stored choice, the library property.

**Reading it:** `MarbleColorScheme.getScheme()` returns the scheme of the current desktop: the
last `apply` there, else what the page rendered by the precedence above (a `data-color-scheme`
value the theme does not match counts as `LIGHT`). It is kept per desktop until the desktop
renders a page again (a forward, or a desktop reused by the EE `DesktopRecycle`); in an `Initiator`'s
`doInit` the page's `<?root-attributes?>` is not read yet, so it is the scheme of the cookie or the property there. `getResolvedScheme()`
returns the palette painted: for `AUTO`, the `prefers-color-scheme` the browser reports,
`null` until a report arrives and again after each `apply(AUTO)`. The browser reports while `<html>` carries `data-color-scheme="auto"`:
on load, when the preference changes, and after `apply(AUTO)`. The report waits for the next request
to the server. On a page whose `<html>` ZUL's page renderer does not write (its own `<html>` tag,
ZHTML, JSP, a portlet, an EE embedded page) it can stay `null` until `apply(AUTO)`; on an EE stateless
page in cloud mode it always is. Both know only what ZK sets: `apply` and what a top-level ZUL page
renders. A page that puts the attribute on its own `<html>` tag is not seen; until `apply`,
`getScheme()` returns the scheme named by the page's `<?root-attributes?>`, the cookie or the property, in that order (`LIGHT` when none does), and
`getResolvedScheme()` the same unless that scheme is `AUTO`.

The cookie's path is the context path, so an application at the root context (`/`) shares the
stored choice with every other Marble application on the same host, as the `zktheme` cookie of
`CookieThemeResolver` does.

## Token model

The dark palette lives in the token files, as one token rule per file, plus the brand presets' own rules
in `tokens/_colors.css` and the card's in `tokens/_component-theme.css`. The token rule:

```css
:root:where([data-color-scheme="dark"], [data-color-scheme="auto"]) {
    --zk-color-surface: light-dark(<the light value>, <the dark value>);
    …
}
```

- **`light-dark()` under one selector.** The used `color-scheme` picks the branch, so `auto` needs
  no `@media (prefers-color-scheme)` copy and `dark` and `auto` share one declaration list.
- **The light branch equals the light declaration.** `auto` on a light OS, `light` and no
  attribute resolve to the same tokens; `zkthemelab/scripts/tests/light-dark-branches.test.mjs`
  guards it, and `dark-mode.spec.ts` compares the color roles in the browser. The exception is a knob
  an app sets at `:root`, inside a card ([Floating surfaces](#floating-surfaces)).
- **Only role tokens are re-declared** (`--zk-color-*` in `tokens/_colors.css`, the elevation
  shadows in `tokens/_elevation.css`). The component theme variables (`--zk-<comp>-*`) derive
  from the roles and follow them; `tokens/_component-theme.css` re-declares only the knobs whose
  light value does not carry over (the floating surfaces below, except the floating window, the
  carousel's foregrounds, which sit on its scrim, dark in both schemes, and the dark code editor's
  values).
- **`:where()` keeps `:root` specificity** (0,1,0), so an adopter's later `:root` rule still wins
  in both schemes.
- **Dark values follow the MD3 dark scheme**: material-color-utilities `SchemeTonalSpot` for the
  primary seed, the error, warning, success and info seeds as custom colors. A role sits near tone
  80, its `on-` color near 20, its container near 30 and the on-container near 90, each written in
  OKLCH against the seed (`oklch(from <seed> L c h)`) so a brand seed keeps its hue
  (warning alone turns, toward amber). The error, warning, success and info containers are status
  tints of the surface instead, stronger in dark
  ([brand-override.md](brand-override.md#derivation-reference)). The neutrals
  stay brand-independent like the light ones, and `--zk-color-surface-variant` mirrors the light
  palette's (equal to `--zk-color-surface-container`), not MD3's tone 30. Each departure from the
  reference is listed with its reason and bound in `zkthemelab/doc/md3-deviations.json`.
- **A seed's dark tone is derived from the seed literal**: a declaration cannot read the value it
  replaces. So each brand preset repeats its seed in its own dark rule, and an app's own seed
  needs one rule as well ([Brand seeds](#brand-seeds)).
- **Shadows deepen.** A light-scheme black shadow does not show on a dark surface, so the dark
  branch of each `--zk-elevation-*` keeps the geometry and raises the opacity, and so does the
  frozen-column boundary shadow (`frozen.css`). The hierarchy is
  carried by the surface tone first (next section).
- **Row, item and selection layers derive from a role**, not a black alpha
  (`rgb(from var(--zk-color-on-surface) r g b / <alpha>)`); a filled button darkens with
  `--zk-state-darken-color` instead. The checkbox and selected-row check
  glyphs are masks painted with `--zk-color-on-primary`, so both follow the scheme; the mark of a disabled checkbox
  (default mold) takes `--zk-color-surface`.

## Floating surfaces

MD3 marks elevation in dark by tone. Embedded containers (an embedded window, a panel, a grid)
stay on `--zk-color-surface`. Menus and pop-ups (the drop-downs of the input components and the
native select pickers, the menupopup, the popup, the pull hint of the EE scrollview) sit on
`--zk-color-surface-container`; dialogs and floating windows (overlapped, popup, modal, highlighted,
the messagebox, the EE drawer, the tbeditor insert dialog and the runtime error dialog `z-error`) on
`--zk-color-surface-container-high`. A `z-paper` is raised content, so it rises
one step to `--zk-paper-bg`, `--zk-color-surface-container-low` in dark: above the page, below the pop-ups. What it
holds takes its fill: the dark `.z-paper` rule in `tokens/_component-theme.css` points `--zk-color-surface` and the
fill knobs of the embedded containers and fields (`--zk-grid-bg`, `--zk-panel-bg`, `--zk-input-bg` and the others it lists:
every `--zk-*-bg` whose default is `--zk-color-surface`, except the pop-ups and dialogs) at the card's fill, so
an app restyles them inside a card on the `.z-paper`. The card hides a value set at `:root` or on a region
around it, in dark and under `auto` on a light OS too. A faint mark painted with `--zk-color-surface-container-low` (a read-only field;
the foot, the auxhead and the frozen tray of a mesh; the header of a 3d groupbox) does not show on a dark card,
because that is the card's fill. A floating window takes `--zk-window-floating-bg` when an app
sets it, at `:root` or on a region, in both schemes. Unset (its default), the fill is the
`--zk-window-bg` the window inherits in light, a region override included, and
`--zk-color-surface-container-high` in dark, whatever `--zk-window-bg` is; `window.css` holds both
fallbacks. A window nested in a floating window is an embedded container and stays on its own fill. Each notification type keeps the surface of the toast of
that type, its status tone mixed into `--zk-color-surface` (more of it in dark) with `--zk-color-on-surface`, in both schemes. The tooltip
popup (`z-popup-tooltip`) is the MD3 plain tooltip in dark: `--zk-color-inverse-surface` with
`--zk-color-inverse-on-surface`, light on the dark page like the slider tooltip. It is for text: a label,
native text or an `<html>`; a component with its own colours goes in an ordinary popup.

The `--zk-color-status-*` colours and the error and success roles keep their hue in dark;
`--zk-color-warning` turns toward amber there, because at that lightness its own hue reads like the
error tone. A status chip mixes its tint into the surface in oklab, not oklch, because the dark
surface carries a blue hue that a polar mix would rotate the tint toward.
`--zk-color-warning-container` is a tint of the amber `--zk-color-status-warning` in both schemes, not
of `--zk-color-warning`, which is more orange in light, so it does not read as a second error
container. Grid and
listbox rows have no stripe in either scheme: the stripe tokens stay on `--zk-color-surface`.

## Surfaces that behave differently

- **Print** stays light: `@media print` forces `color-scheme: light`, so every `light-dark()`
  resolves to its light branch ([print-styles.md](print-styles.md)).
- **Forced colors** owns the palette: under `forced-colors: active` the attribute changes nothing
  and the pairs opted out of forced colors keep their light values
  ([forced-colors.md](forced-colors.md)).
- **Codeeditor** keeps its two `colorScheme` values. The default (light) editor takes the page's
  surface tokens, so on a dark page it turns dark and its syntax colors switch to the dark palette
  through `light-dark()`. A `colorScheme="dark"` editor sits on
  `--zk-color-surface-container-lowest`, the darkest step of the dark surface ladder, instead of its
  own near-black ([component-theme-variables.md](component-theme-variables.md), Codeeditor dark
  surface).
- **Signature** (EE) keeps a white pad: it is paper.
- **Captcha** keeps its white image with square corners: the captcha engine draws the image and
  its frame, and a theme radius or border would clip or double that frame (`captcha.css`).
- **Skeleton** (PE) placeholders take `--zk-color-surface-container-highest` in dark, the top step,
  so they show on the page and on every container up to a dialog; light keeps
  `--zk-color-surface-variant`. The fill stays opaque because it hides the element's own text.
- **App bar**: a toolbar inside borderlayout `<north>` takes `--zk-color-surface-container` in dark
  instead of the brand fill it has in light, so the controls it holds keep their own colors
  ([navigation-surface-rules.md](navigation-surface-rules.md), rule 2). Its labels, toolbarbuttons and
  menus inherit the bar's color in dark, so a fill with its own text color (`sclass="z-bg-primary"` on
  the bar or on a part of it) keeps them readable (`dark-mode.spec.ts`, "toolbar — a fill an
  application gives the app bar …"). The toolbar of a tabbox is not an app bar.
- **Errorbox**: the border and the beak take `--zk-color-error` in both schemes, so in dark they
  outline the `--zk-color-error-container` body against the page.
- **Styled placeholders** and a calendar's outside-month days take `--zk-color-on-surface-muted`, the
  secondary text color in light and a quieter one in dark, where the secondary text is almost as
  bright as a typed value.
- **Disabled fields**: every disabled single-line field draws its border in
  `--zk-color-disabled-outline`: `--zk-color-outline` in dark instead of the light scheme's
  `--zk-color-outline-variant`, still dimmed by
  `--zk-state-disabled-opacity`, so it stays visible on the dark page (about 1.9:1 against it
  instead of 1.2:1). Light keeps `--zk-color-outline-variant`
  ([component-state-model.md](component-state-model.md) §3).
- **Content the theme does not paint** (an iframe or pdfviewer document, media, a page's own
  stylesheet) is not changed by the scheme.
- **`z-button-light` / `z-button-dark`** keep their meaning: the light button stays the lighter
  fill on a dark page and the dark button the darker one.

## Add-ons

The add-ons are out of scope: ZK Charts, Pivottable, Keikai and ZK Calendar (the add-on, not the
zul `<calendar>`) ship their own styles and do not follow the dark scheme.

## Adopter overrides

- A later `:root` override of a role or a `--zk-<comp>-*` knob wins in both schemes, because the
  dark rules keep `:root` specificity. A value set that way is used as-is in dark. It does not reach:
  - a component inside a `z-paper`, in dark and under `auto` on a light OS
    ([Floating surfaces](#floating-surfaces));
  - the primary seed under a brand preset
    ([brand-override.md, Dark scheme](brand-override.md#dark-scheme));
  - in dark, a part that takes another token there. The component CSS reads the knob in the light
    branch only, `light-dark(var(--zk-<comp>-…), …)`: for example `--zk-window-bg` on a floating
    window, `--zk-popup-fg` on a tooltip and `--zk-tbeditor-popup-bg` on the insert dialog of the
    tbeditor (EE).
- To give an override its own dark value, write it the way the theme does, after the theme CSS:
  `:root:where([data-color-scheme="dark"], [data-color-scheme="auto"]) { --zk-<name>: light-dark(<light>, <dark>); }`.
- An app's own literal colors (a hard-coded `#fff` background in its CSS) are not adjusted; tie
  them to a role token to follow the scheme.

## Brand seeds

- **Presets** (`data-brand`, `MarbleBrand`) carry their own dark rule
  (`:root[data-brand="…"]:where(…)`), so a preset and a scheme combine freely.
- **A hex seed in `org.zkoss.theme.marble.brand`** renders the light rule and its dark counterpart
  (`oklch(from <seed> 0.83 min(0.09, c) h)`, tone 80 with the seed's OKLCH hue and chroma,
  capped at 0.09; a grey seed stays grey and a muted one muted, where MD3's TonalSpot lifts every seed to chroma 36).
- **A plain `:root{--zk-color-primary:X}`** is used as-is in dark, and a mid-to-dark seed then
  fails 4.5:1 as text on the dark surface. The adopter adds one rule after it, or sets the hex in
  the library property instead: [brand-override.md, Dark scheme](brand-override.md#dark-scheme).

## Verification

| Layer | What it checks | Where |
|---|---|---|
| Token and switch | the switch matrix (no attribute, `light`, `dark`, `auto` × OS light/dark × print), AA of the role pairs for each brand seed, the container ladder, the document background of each page, the fills of named parts, adopter overrides and the dark recipe, floating hierarchy, forced colors, rendered text and non-text contrast | Playwright project `dark`: `dark-mode.spec.ts` |
| MD3 reference | each dark role against material-color-utilities `SchemeTonalSpot` in HCT, with the listed deviations | `dark-md3.spec.ts` (project `dark`); `zkthemelab/scripts/gen-md3-reference.mjs` regenerates `zkthemelab/doc/md3-scheme-tonalspot.json` |
| Components | EE hover layers and pop-up headers, the signature pad, the code editor, the disabled-field border | `dark-ee.spec.ts`, `codeeditor-dark.spec.ts`, `dark-mode.spec.ts` `dark-disabled` (project `dark`) |
| Pixel baselines | sectioned screenshots of the representative pages (`VARIANT_PAGES`) in dark, `<page>-dark-<NN>-<slug>.png`, compared in the full run like the compact and light ones | Playwright project `dark`: `dark-mode.spec.ts` `dark-gallery` (`variant-gallery.ts`) |
| Breadth | every preview page outside the spec's `SKIP` set and the dark-mode use-case page loaded dark from the first paint, plus opened pop-ups: used `color-scheme`, dark document, no residual light surface, no text that fails only in dark, no console error | `dark-gallery.spec.ts` (projects `dark-gallery`, `dark-gallery-tablet`) |
| Light guard | a change to a dark value leaves the light pages as they are | projects `chromium`, `compact` screenshots |
| Browser floor | every `light-dark()` in the CE and EE stylesheets sits under a `[data-color-scheme]` rule, so a page without the attribute renders the light scheme in Chrome 122 | `zkthemelab/scripts/tests/light-dark-scope.test.mjs` (`npm run test:scripts` in `zkthemelab`) |
| Mutation | each dark mutation listed there is caught by a test | `area: "dark"` entries in `zkthemelab/doc/css-mutations.json` |
| Server and helper | property, cookie and `<?root-attributes?>` precedence, the attribute in the first response, runtime switch with open pop-ups, `getScheme` and `getResolvedScheme` under an emulated `prefers-color-scheme` | `MarbleThemeDefaultsTest`, `MarbleColorSchemeTest`, `F110_ZK_6361Test` (zktest) |
| WCAG | axe contrast on the zktest WCAG pages in dark | `DarkContrastTest` (`./gradlew testWCAGOnly`) |

`zkthemelab/scripts/select-tests.mjs` selects the dark projects plus the light guard for a change
that only touches the dark branch of a token (`DARK_TOKEN_PROJECTS`; `README-select-tests.md`, step 0b).

A contract in `doc/contracts/` names the token and, where dark takes another one, both. A colour word or a
literal beside a token ("white", "brightens") describes the light scheme.

**Try it:** `usecase/dark-mode.zul` (nav: *Use Cases → Dark Mode*, deep link
`usecase/index.zul#usecase/dark-mode`) switches light, dark and auto with the brand presets.
