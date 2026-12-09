import { defineConfig, devices } from '@playwright/test';

// iPad Air portrait + a mobile (iPad) User-Agent. The mobile UA is essential:
// ZK's TabletThemeURIHandler only injects zkmax/css/tablet.css.dsp when the
// request UA is mobile, so the desktop `chromium` project never loads tablet CSS.
const IPAD_USER_AGENT =
  'Mozilla/5.0 (iPad; CPU OS 16_0 like Mac OS X) ' +
  'AppleWebKit/605.1.15 (KHTML, like Gecko) ' +
  'Version/16.0 Mobile/15E148 Safari/604.1';

// iPad Air portrait viewport with the mobile UA and touch, shared by every tablet project.
const TABLET_USE = {
  ...devices['Desktop Chrome'],
  viewport: { width: 834, height: 1112 },
  userAgent: IPAD_USER_AGENT,
  // ZK sets zk.mobile from the UA server-side and enables the (otherwise
  // disabled) tablet stylesheet client-side on DOMContentLoaded. hasTouch
  // makes the emulation a faithful tablet so touch code paths run too.
  hasTouch: true,
  isMobile: true,
};

export default defineConfig({
  testDir: '.',
  snapshotDir: '../../../doc/screenshots',
  // FLAT layout: one file per (page, scenario) directly under doc/screenshots,
  // named `<page>-<scenario>.png` — no per-page subfolders. Each spec passes its
  // snapshot name as a single hyphenated STRING, e.g.
  // toHaveScreenshot(`${DIR}-gallery.png`), so `{arg}` resolves to a flat
  // filename: doc/screenshots/button-gallery.png, button-default-hover.png,
  // button-tablet.png. Desktop vs tablet are disambiguated by the filename
  // suffix (`-gallery.png` vs `-tablet.png`). The flat layout lets every shot be
  // browsed in one directory listing (see doc/forced-colors-review.html and
  // scripts/build-forced-colors-review.js).
  snapshotPathTemplate: '{snapshotDir}/{arg}{ext}',
  use: {
    // The ONE machine-side definition of the preview server address. Every doc,
    // contract and agent instruction refers to it by name as ${PREVIEW_URL}
    // (defined in the Ports section of .claude/skills/marble-theme/reference/verification.md) rather than restating the address — a port move
    // used to mean editing 118 files. Override for a non-default port with
    // `PREVIEW_URL=http://127.0.0.1:9090 npx playwright test`.
    // The port itself is bound in build.gradle (gretty httpPort).
    baseURL: process.env.PREVIEW_URL ?? 'http://localhost:8085',
    ...devices['Desktop Chrome'],
  },
  projects: [
    {
      name: 'chromium',
      testMatch: /screenshot\.spec\.ts/,
      // Per-pixel YIQ colour distance for toHaveScreenshot, tightened from the 0.2 default.
      // The listbox selected row moved from rgb(213,230,255) to
      // rgb(200,213,234): YIQ 0.0625, so 41,628 changed pixels were invisible at 0.2.
      // Colour changes below 0.05 still pass. See doc/spec/screenshot-tolerance.md.
      expect: { toHaveScreenshot: { threshold: 0.05 } },
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Scan-driven breadth layer: one gallery screenshot per visual preview page,
      // auto-discovered from src/test/resources/web/*.zul. See gallery-scan.spec.ts.
      name: 'gallery',
      testMatch: /gallery-scan\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Brand-colour override: with <html data-brand="copper"> no pixel may keep a stock primary-family
      // colour, the derived tokens must follow the seed, and the representative pages have sectioned
      // screenshots in copper. See brand-override.spec.ts.
      name: 'brand',
      testMatch: /brand-override\.spec\.ts/,
      // A per-pixel colour distance of 0.02 (the 0.2 default let a container tone moved from 0.92 to 0.88 pass).
      // The residual scan does not use toHaveScreenshot.
      expect: { toHaveScreenshot: { threshold: 0.02 } },
      use: { ...devices['Desktop Chrome'] },
    },
    {
      name: 'dark',
      testMatch: /(?:dark-(?:mode|md3|ee)|codeeditor-dark)\.spec\.ts/,
      expect: { toHaveScreenshot: { threshold: 0.02 } },
      use: { ...devices['Desktop Chrome'] },
    },
    {
      name: 'dark-gallery',
      testMatch: /dark-gallery\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // dark-gallery.spec.ts under the mobile UA of TABLET_USE, which loads zkmax tablet.css.
      name: 'dark-gallery-tablet',
      testMatch: /dark-gallery\.spec\.ts/,
      use: TABLET_USE,
    },
    {
      // Compact density (<html data-density="compact">): sectioned screenshots of the representative pages and the
      // height of every ladder-tier control against its alias. See compact-density.spec.ts.
      name: 'compact',
      testMatch: /compact-density\.spec\.ts/,
      expect: { toHaveScreenshot: { threshold: 0.02 } },
      use: { ...devices['Desktop Chrome'] },
    },
    {
      name: 'smoke',
      testMatch: /render-smoke\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      name: 'framework',
      testMatch: /framework-classes\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Component Theme Variables knob-contract regression (--zk-<comp>-* overrides),
      // asserted on each component's own preview page.
      name: 'component-theme-variables',
      testMatch: /component-theme-variables\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      name: 'reset',
      testMatch: /reset-scoping\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // IceBlue on ZK 11 (zktheme=iceblue cookie): no 404 from Marble's reset.css, z-icon-* glyphs drawn.
      // See iceblue-theme.spec.ts.
      name: 'iceblue',
      testMatch: /iceblue-theme\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Interaction guard: an interactive knob must be reachable at its own
      // centre (elementFromPoint), not merely rendered. Catches a sibling
      // overlay swallowing the pointer — invisible to every style-based check.
      // Also: the buttons of a read-only timebox, spinner and doublespinner, the popup of an empty combobox and the
      // state-layer ring of a checkbox, radio and switch take a real click.
      // See hit-target.spec.ts.
      name: 'hit-target',
      testMatch: /hit-target\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Responsive display utilities: viewport @media (.z-d-{bp}-*) + container
      // queries (.z-container / .z-cq-*). See responsive-utilities.spec.ts.
      name: 'responsive',
      testMatch: /responsive-utilities\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Font-size equivalence: the computed font-size distribution of every preview page must
      // not move. The oracle for the z-text-* renumber, which is a shift within a closed set
      // and so invisible to the orphan-based guards. See font-size-equivalence.spec.ts and
      // doc/spec/utility-naming.md section 3.2.
      name: 'font-size',
      testMatch: /font-size-equivalence\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Print stylesheet: opt-in .z-d-print-* visibility + standard reset
      // (elevation→border). page.emulateMedia({ media:'print' }) is applied in
      // the spec. See print-utilities.spec.ts and doc/spec/print-styles.md.
      name: 'print',
      testMatch: /print-utilities\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Utilities added (the Bootstrap / Lumo subset), each checked on a ZK widget:
      // computed value plus the intended effect. See utility-additions.spec.ts.
      name: 'utility-additions',
      testMatch: /utility-additions\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Skeleton placeholder (ZK-6099, PE): shapes, masking, replaced-root overlay, reduced
      // motion, --zk-skeleton-* overrides and the runtime toggle. See skeleton.spec.ts.
      name: 'skeleton',
      testMatch: /skeleton\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Grid, Listbox and Tree header arrow size, label-to-arrow room and footer column x
      // (grid.css, listbox.css, tree.css). See mesh-header-footer.spec.ts.
      name: 'mesh-header-footer',
      testMatch: /mesh-header-footer\.spec\.ts/,
      grepInvert: /@tablet/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // The @tablet tests of mesh-header-footer.spec.ts: zkmax tablet/_mesh.css only loads under the
      // mobile UA of TABLET_USE.
      name: 'mesh-header-footer-tablet',
      testMatch: /mesh-header-footer\.spec\.ts/,
      grep: /@tablet/,
      use: TABLET_USE,
    },
    {
      // Multiline messagebox keeps single line breaks (messagebox.css). See messagebox-multiline.spec.ts.
      name: 'messagebox-multiline',
      testMatch: /messagebox-multiline\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // A month's 1st inside a daterangebox range band paints like the band (daterangebox.css). See daterangebox-anchor.spec.ts.
      name: 'daterangebox-anchor',
      testMatch: /daterangebox-anchor\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Icon avatar glyph is 60% of the avatar (avatar.css). See avatar-icon-size.spec.ts.
      name: 'avatar-icon',
      testMatch: /avatar-icon-size\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Signature tool buttons show undoLabel/saveLabel/clearLabel (zkmax signature.css). See signature-label.spec.ts.
      name: 'signature-label',
      testMatch: /signature-label\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // An icon-only A has no trailing gap; a labelled one keeps it (a.css). See a-icon-only.spec.ts.
      name: 'a-icon-only',
      testMatch: /a-icon-only\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // The state of a window, groupbox or panel (header-less, no border, overlapped, modal, highlighted, 3d) does not restyle the header or content of a container nested in it (window.css, groupbox.css, panel.css). See nested-header.spec.ts.
      name: 'nested-header',
      testMatch: /nested-header\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Every Panel border value uses --zk-panel-radius (panel.css). See panel-radius.spec.ts.
      name: 'panel-radius',
      testMatch: /panel-radius\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // The picked-file rows of the Fileupload.get dialog follow MD3 (fud/css/fileupload.css). See fileupload-dialog.spec.ts.
      name: 'fileupload-dialog',
      testMatch: /fileupload-dialog\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Fields draw their top and bottom border alike at a sub-pixel offset. See field-border-subpixel.spec.ts.
      name: 'field-border-subpixel',
      testMatch: /field-border-subpixel\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // An idle inplace Chosenbox shows no field outline (zkmax chosenbox.css). See chosenbox-inplace.spec.ts.
      name: 'chosenbox-inplace',
      testMatch: /chosenbox-inplace\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // The popup title of a collapsed Navbar joins the list as one surface (zkmax nav.css). See navbar-popup-title.spec.ts.
      name: 'navbar-popup-title',
      testMatch: /navbar-popup-title\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // A stacking listbox card keeps the table-row checkbox geometry (zkmax sel/css/listbox.css). See listbox-stacking-checkmark.spec.ts.
      name: 'listbox-stacking-checkmark',
      testMatch: /listbox-stacking-checkmark\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // The default-mold pagings on paging.zul show First / Last and the detailed one its detail. See paging-preview.spec.ts.
      name: 'paging-preview',
      testMatch: /paging-preview\.spec\.ts/,
      grepInvert: /@tablet/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // The @tablet test of paging-preview.spec.ts: the tablet paging buttons are larger.
      name: 'paging-preview-tablet',
      testMatch: /paging-preview\.spec\.ts/,
      grep: /@tablet/,
      use: TABLET_USE,
    },
    {
      // A real constraint failure styles the combobox and bandbox (combobox.css, bandbox.css). See input-invalid.spec.ts.
      name: 'input-invalid',
      testMatch: /input-invalid\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Hover, keyboard focus, open pickers, highlighted items and collapsed containers that no other spec drives
      // through real input. See interaction-states.spec.ts.
      name: 'interaction-states',
      testMatch: /interaction-states\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Stacking scale: --zk-index-* tokens + .z-index-* utilities resolve to
      // their values, and the token ladder's three hard constraints hold. See
      // zindex-scale.spec.ts and doc/spec/zindex-scale.md. Also the zk.log box (_log.css).
      name: 'zindex',
      testMatch: /zindex-scale\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Keyboard focus rings: scans every preview page, forces :focus-visible
      // through CDP and checks the ring's GEOMETRY against its clipping
      // ancestors. Breadth guard for the navbar clip.
      // See focus-ring-scan.spec.ts.
      name: 'focus-scan',
      testMatch: /focus-ring-scan\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Windows High-Contrast a11y regression for tokens/_forced-colors.css.
      // NOTE: the emulation is applied IN the spec via page.emulateMedia(
      // { forcedColors:'active' }) — the context-option form below does not take
      // effect for the page fixture in this runner, so the spec's beforeEach is
      // the source of truth. See forced-colors.spec.ts and doc/spec/forced-colors.md.
      name: 'forced-colors',
      testMatch: /forced-colors\.spec\.ts/,
      grepInvert: /@tablet/,
      use: {
        ...devices['Desktop Chrome'],
        forcedColors: 'active',
      },
    },
    {
      // The @tablet tests of forced-colors.spec.ts: zkmax tablet/_inputs.css only loads under the mobile UA of TABLET_USE.
      name: 'forced-colors-tablet',
      testMatch: /forced-colors\.spec\.ts/,
      grep: /@tablet/,
      use: TABLET_USE,
    },
    {
      // Forced-colors VISUAL review pass — one screenshot per page under WHCM
      // emulation, written directly (not toHaveScreenshot baselines). Feeds
      // doc/forced-colors-review.html. Like the `forced-colors` project, the
      // emulation is really applied in the spec's beforeEach via
      // page.emulateMedia() — the use option below does not take effect for the
      // page fixture in this runner. See forced-colors-gallery.spec.ts.
      name: 'forced-colors-gallery',
      testMatch: /forced-colors-gallery\.spec\.ts/,
      use: {
        ...devices['Desktop Chrome'],
        forcedColors: 'active',
      },
    },
    {
      // Pixel baselines of pop-up layers and API-created elements (dropdowns, menus, toast, messagebox, ...)
      // that only exist after a user opens them. See popup-gallery.spec.ts.
      name: 'popup',
      testMatch: /popup-gallery\.spec\.ts/,
      expect: { toHaveScreenshot: { threshold: 0.05 } },
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // A paging Listbox's bar fills its footer so First, Last and the detail show (listbox.css). See listbox-paging.spec.ts.
      name: 'listbox-paging',
      testMatch: /listbox-paging\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Overflowing content can be scrolled into view, e.g. an empty Listbox or Grid whose columns are wider than it. See scroll.spec.ts.
      name: 'scroll',
      testMatch: /[\\/]scroll\.spec\.ts$/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // rangeslider and multislider share Sliderbuttons: shared base rules, own accents. See sliderbuttons.spec.ts.
      name: 'sliderbuttons',
      testMatch: /sliderbuttons\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // The width attribute on popup and menupopup, and Bandbox popupWidth, are not overridden by a theme min-width. See popup-width.spec.ts.
      name: 'popup-width',
      testMatch: /popup-width\.spec\.ts/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Text in footer and header cells lines up with its column's data cells (grid groupfoot,
      // html table); an empty inline-flex field lines up with the text and button beside it. See alignment.spec.ts.
      name: 'alignment',
      testMatch: /[\\/]alignment\.spec\.ts$/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // A label takes its container's colour; the warning and error notification containers keep
      // distinct hues. See color.spec.ts.
      name: 'color',
      testMatch: /[\\/]color\.spec\.ts$/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // Video, camera and barcodescanner size their media to the component box. Chrome's fake
      // camera and microphone stand in for real devices. See media.spec.ts.
      name: 'media',
      testMatch: /[\\/]media\.spec\.ts$/,
      use: {
        ...devices['Desktop Chrome'],
        permissions: ['camera', 'microphone'],
        launchOptions: { args: ['--use-fake-device-for-media-stream', '--use-fake-ui-for-media-stream'] },
      },
    },
    {
      // A disabled part that does nothing when clicked looks disabled, with no hover highlight (treeitem
      // checkmark). See disabled-state.spec.ts.
      name: 'disabled-state',
      testMatch: /[\\/]disabled-state\.spec\.ts$/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      // A size the page sets (an attribute, vflex, an anchor) wins over the theme's default size or spacing
      // (toolbarbutton, portallayout, anchorlayout), and the theme adds no height to an empty grid or listbox body.
      // See explicit-size.spec.ts.
      name: 'explicit-size',
      testMatch: /[\\/]explicit-size\.spec\.ts$/,
      use: { ...devices['Desktop Chrome'] },
    },
    {
      name: 'tablet',
      testMatch: /tablet\.spec\.ts/,
      use: TABLET_USE,
    },
  ],
});
