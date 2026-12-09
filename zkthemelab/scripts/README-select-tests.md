# select-tests: which Playwright tests do my changes need?

`select-tests.mjs` takes changed files and answers `full`, `partial` (with exact commands) or `none`.
The rules it implements are described below ("How a path is resolved").
Run everything from `zkthemelab/`. Node only, no extra npm dependencies, no preview server needed
(the test inventory comes from `playwright test --list`).

## Usage

```bash
# explicit paths
node scripts/select-tests.mjs zul/src/main/resources/web/js/zul/wgt/css/button.css

# everything changed since a revision, uncommitted and untracked files included
node scripts/select-tests.mjs --base HEAD --zkcml-base HEAD

# only these paths, each diffed against the base (changed rules only, not the whole file)
node scripts/select-tests.mjs --base <rev> --only zul/src/main/resources/web/js/zul/wgt/css/button.css

# machine-readable
node scripts/select-tests.mjs --json <paths>
```

Accepted path forms:

| form | meaning |
|---|---|
| `zul/src/...`, `zkthemelab/src/...`, `doc/...` | relative to the zk repo root |
| `zkcml:zkmax/src/...` | relative to the sibling `zkcml` repo (`../zkcml` of the zk repo) |
| `/abs/path/...` | absolute, under either repo |

`--threshold F` overrides, for one run, the share of all tests above which the answer is `full`
(a fraction, `0 < F <= 1`; default `2/3`, e.g. `--threshold 0.5`).

Output: `mode`, `reasons`, `pages`, `uncovered`, `commands`, and the selected/total test counts. With `--json`
the object carries `selectedTests`, `totalTests`, `reviewCaptureTests` and `tests` (selected test count per Playwright project). Commands are meant to be run from `zkthemelab/`;
set `PREVIEW_URL` when the preview server is not on 8085.

A partial run is ONE command, `npx playwright test -c src/test/playwright/playwright.config.ts --update-snapshots=none
[--fully-parallel] --project=<p> ... -g '<regex>'`: every needed project is repeated as `--project`, and a single `-g` regex is the
alternation of anchored title paths (`^(?:<project> <file> <describe...> <title>|...)$`; a whole project or file is
`<project> .*` / `<project> <file> .*`). Before printing it the selector runs `playwright test --list` with exactly those
arguments and fails (non-zero exit, the stderr says which tests differ) unless Playwright lists exactly the intended tests; this takes one extra `--list` per partial answer.
The inventory comes from `--list` through `grep-titles-reporter.mjs`, because the JSON reporter drops the `@` of tags that `-g` is matched against. A full run is the bare `npx playwright test -c ... --update-snapshots=none`; the output says not to run
it bare, because it includes `forced-colors-gallery`, which writes its review screenshots into `doc/screenshots` whatever
`--update-snapshots` says. Run the full suite with `scripts/verify-playwright.mjs`. The flag keeps a run as printed from writing a missing PNG into `doc/screenshots`; `visual-baseline.sh` drops it and sets its own.

The `forced-colors-gallery` project is never in the command, and neither are its tests in `selectedTests` or `tests`.
`reviewCaptureTests` counts the forced-colors review captures of the selected pages that were left out, and the text output
then adds one line saying so; run that project on purpose when the pictures should be refreshed. A selection made only of
those tests answers `none`.

`--fully-parallel` is added when no selected spec file is in `UNSAFE_PARALLEL_SPECS` (top of `select-tests.mjs`);
`reasons` says which case applied. The constant is empty: an audit found no spec that depends on test order or shared state in the way the printed command runs it. Two specs are
order-dependent only in update mode, which the command never enables: `font-size-equivalence.spec.ts`
(`UPDATE_FONT_BASELINE=1`, serial) and `focus-ring-scan.spec.ts` (`FOCUS_SCAN_UPDATE=1`, read-modify-write of one
JSON). Never add either variable to a command that carries `--fully-parallel`. Add a spec to the constant when it
gains `describe.serial`, a `beforeAll` its tests rely on, or a module-level object its tests write.

## How a path is resolved

0. A changed `.css` file whose content differs from its `--base` version only in `/* … */` comments or whitespace
   (the amount of whitespace, or spaces around `{ } ; ,` and after `:`; adding or removing a space that separates
   tokens, such as `.a .b` → `.a.b` or `0 8px` → `08px`, still counts as a change) is treated as "no tests needed" (reported as "comment/whitespace-only change, rendered CSS is unaffected"). This
   check runs before the full-run triggers in step 1, and applies to every `.css` file, including token/base/utility
   CSS and `_layer-order.css`. Without `--base` (bare paths) there is nothing to compare, so the usual path rules
   still apply. Non-CSS triggers (`.wcs`, `lang.xml`, gradle, fonts) are unchanged. Implementation:
   `isCommentOnlyCssChange` in `select-tests.mjs`.
   0b. A changed token file (`zul/.../css/tokens/*.css`, with `--base`) that differs from its base only in the second
   (dark) argument of `light-dark()` declarations of a top-level `[data-color-scheme=dark]` rule selects
   `DARK_TOKEN_PROJECTS`: every project whose specs read a dark value, plus the light screenshot projects as the guard
   that the light palette did not move. A change to a light value (the first argument), `color-scheme`, `@media print`, forced colors
   or any rule outside the dark blocks stays a full run (step 1). Implementation: `isDarkBranchOnlyChange` and
   `DARK_TOKEN_PROJECTS` in `select-tests.mjs`. A component CSS change needs no rule of its own: `dark-gallery` names
   its tests after the page, so step 3 selects the page's dark-gallery tests with its other tests.
1. Full-run triggers: token/base/utility CSS (except comment/whitespace-only changes, see step 0), `_layer-order.css`
   (same exception), any `.wcs`, `lang.xml`/`lang-addon.xml`, CSS build scripts, `*.gradle`, font files,
   `playwright.config.ts`, `package.json`/lockfiles.
2. No-test paths: `doc/**`, `*.md`, `.claude/**`, `tasks/**`, `logs/**`, `node_modules`, `zkthemelab/scripts/**`,
   `*-forced-colors.png` (review artifacts).
3. Component CSS (`js/<module>/<pkg>/css/*.css` in zul, zkmax, zkex; `zkmax/css/tablet/*.css`): the `.z-*` classes
   to look at (see "Which rules are read" below), then per class:
   present on a page at rest -> those pages; else the longest present name prefix (`z-datebox-popup` -> `z-datebox`);
   else the pages of the file's own component (`combobox.css` -> `z-combobox`); else it is reported in `uncovered`
   and the result is `full`. `misc.css` is shared and always `full`. Two rules apply on top of that, for every class:
   * **Own page.** `<name>.css` always selects the top-level page `<name>.zul` when it exists, and every
     `pv/<name>-*.zul` fixture, and with them every test that opens one (including the `popup` project). A fixture
     whose classes appear only after a click (a popup, the fileupload dialog rows) is absent from the class index,
     so its name is what ties it to the CSS. The same holds for the widget `<Name>.ts`.
   * **Owner pages.** The owner of a class (its longest present name prefix, else the CSS file's component) always
     contributes the pages where the owner's root class is present, even when the class itself is also on a page
     at rest.
4. Preview `.zul` -> that page; a `pv/` template -> every page that applies it, transitively. Aggregate pages are the
   exception, see "Aggregate pages".
5. Spec file -> that spec only. Baseline PNG -> the page named by its file name; a gallery baseline
   (`<page>-gallery.png`, the sectioned `<page>-<NN>-<slug>.png`, or the slug-less
   `<page>-<name>-<NN>.png` such as `window-overlapped-00.png`) -> only that page's desktop gallery tests. `<page>-compact-<NN>-<slug>.png`, `<page>-brand-<NN>-<slug>.png` and `<page>-dark-<NN>-<slug>.png` -> only that page's `compact-gallery` / `brand-gallery` / `dark-gallery` test (`variantGalleryOfBaseline`). `zkthemelab/doc/*.json` -> the specs reading it.
6. Widget source (`<Name>.ts`) -> pages containing `z-<name>`.
7. Anything else -> `full`.

More than 2/3 of all tests selected (rounded up) also gives `full`. The total is the
`playwright test --list` inventory.

## Aggregate pages

`aggregate-pages.json` lists the pages that combine many components (`inputs`, `overview`, `preview`;
each component also has its own page). Their tests are selected only when that page's own
file changes: its `.zul` or its baseline PNG. A CSS rule, a class, a widget, or a `pv/*-content.zul` template change
never selects them (`reasons` lists the aggregate pages left out). They are left out of the class -> pages map, so a
class that appears only on an aggregate page falls through to the name-prefix and own-component steps. A full run is
unchanged. `gallery-scan.spec.ts` and `select-tests.mjs` both read the aggregate pages from
`aggregate-pages.json` (through `aggregate-pages.ts`).

## Which rules are read

With `--base` / `--zkcml-base` the selector reads only the rules a diff touches (`git diff -U0 <base>`):
the selectors of every rule whose block overlaps a changed line, in the base version and in the working copy,
so removed and edited rules both count (nested rules add their parents' selectors). The CSS is parsed with
`postcss` (already in `node_modules`). `reasons` says `parsed changed rules (N selector(s))` or
`parsed whole file (<why>)` for each CSS file. The whole file is read when:

* the input is a bare path (no diff);
* the file is new or deleted;
* the CSS does not parse;
* a changed line is an at-rule header or closing line, or inside an at-rule whose body is not a list of rules
  (`@keyframes`, `@font-face`, `@import`, `@layer a, b;`, ...). Rules inside `@media`/`@layer`/`@supports`/
  `@container`/`@scope` are attributed to the inner rule.

Changes that touch only blank lines or comments select nothing. Changed rules without any `.z-*` selector
(`:root`, element selectors) give `full`.

## Keeping it current

* **Build the index with `node scripts/build-class-index.mjs [--port <port>]`.** The script starts its own preview
  server with the JVM flags it needs, indexes, and stops that server. See its header comment for what each flag does
  and why. Run the Playwright tests against a normal (default) server.
* `zkthemelab/doc/class-index.json` is the page -> classes index, keyed by URL path (`a.zul`, `pv/input-invalid-guard.zul`,
  `utility/print.zul`). It covers every top-level page plus every `.zul` a spec names as a string literal URL
  (`'/pv/...zul'`; paths in comments and titles do not count). It fails (and writes nothing) if any page errors.
  Rebuild it whenever a spec starts navigating to a new fixture page.
* `component-theme-variables.spec.ts` opens its page from the test title (`/${PAGES[comp] ?? comp}.zul`). `computedUrlPage`
  in `select-tests.mjs` parses its `PAGES*` maps and applies them to the title; it is the only place that knows this.
  Comments in a spec are ignored when looking for the pages a test opens.
* The page -> test mapping is one function, `buildTestsForPage` (and `titleNamesPage` beside it) in `select-tests.mjs`.
  Gallery baselines are recognised by `galleryPageOfBaseline` and `isGalleryTest`; if the gallery test titles change, adjust those.
* Each generated `-g` pattern is checked against the inventory before it is printed; the script throws if it would
  select any test other than the intended ones.

## Tests

`npm run test:scripts` (from `zkthemelab/`) tests this script, `grep-titles-reporter.mjs`, `verify-playwright.mjs` and
`visual-baseline.sh` (`scripts/tests/`). The tests of this script compare its answer with what `playwright test --list` lists.
