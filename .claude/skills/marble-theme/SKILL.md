---
name: marble-theme
description: >-
  Everything needed to maintain Marble, the Material Design theme for ZK Framework that becomes
  the default look-and-feel in ZK 11.0. Use this whenever the work touches Marble's CSS, tokens
  or theme architecture: implementing or refining a component's styles; adding, renaming or
  auditing a `--zk-*` token; wiring a new `.css.dsp` output; a component rendering unstyled or
  a stylesheet 404-ing; brand-colour or seed overrides; the dark colour scheme; compact/data-dense
  density; z-index and stacking questions; running the preview app or the Playwright
  visual-regression suite; filing a ZK bug found while theming; or asking how Marble's vocabulary relates to the older IceBlue
  theme. Also use it when someone asks "how does this theme get built", "where does this CSS
  end up", "which port is the preview app on", or "why is there an `!important` here" — even if
  they never say "Marble". Also covers auditing CSS hygiene — orphan tokens, hardcoded colours,
  duplicate shadows, or redundant `display` declarations — and removing, reducing or justifying
  an `!important`. Also use it to settle an appearance question — which style or token, whether
  sibling components should match, whether Marble, a ZK Jira or the preview page owns a defect —
  and to decide whether the question needs the Marble maintainer at all.
---

# Maintaining Marble

Marble is a pure-CSS Material Design theme for ZK Framework, visually aligned with MUI v7 while
its tokens follow MD3 naming. No LESS, no preprocessor. It is slated to become the default
look-and-feel for **ZK 11.0** and has had no public release yet, so there is no backward
compatibility to preserve — but there *is* an installed base on the older IceBlue theme whose
vocabulary Marble does not share (see `reference/iceblue-parity.md`).

## The five rules that are never negotiable

1. **Every custom property is `--zk-*`.** `--md-sys-*` is banned, even though the token *values*
   follow MD3. Never invent a token family that does not already exist. Font weight comes from the
   typescale weight tokens (`tokens/_typography.css`) or the `.z-fw-*` utilities.
2. **No hardcoded colour.** Every colour comes through `var(--zk-color-*)`. A literal hex in
   component CSS is a defect.
3. **Cascade layers are declared in each source file**, in the order
   `zk-base < zk-components < zk-utilities`. Reset rules **must** land in `zk-base`.
   `assertLayer()` in `build-css.js` fails the build if a file's layer wrapper is missing.
4. **Source is `.css`; the shipped artifact is `.css.dsp`.** ZK does not discover component CSS
   by convention — every file is named individually by a `<css-uri>` entry in `lang.xml`. See
   `reference/css-dsp.md` before adding, renaming or removing any file.
5. **Surgical changes.** Touch only what the task requires; match the surrounding style. When a
   theme-global invention collides with a ZK JS assumption, the first option to evaluate is
   *deleting the invention*, not engineering exceptions around it.

## Decide, don't ask

Before putting an appearance question to the Marble maintainer — which colour or token, whether siblings
should match, who fixes a defect — read `reference/decision-principles.md`. Settle what it
settles, cite the principle IDs in the report, and ask only for the cases in its §4. After the
Marble maintainer rules, fold the ruling back into that file (its §5).

## Fixing a theme bug

A bug fix — from this skill, a fix batch or any other workflow — is not done until `zkthemelab`
has a Playwright test for it: a fixture under `zkthemelab/src/main/webapp/web/pv/`, a spec under
`zkthemelab/src/test/playwright/`, and a project in `playwright.config.ts` only when a new spec file
is added (a test added to an existing spec runs in that spec's project). The test must pass with the
fix and be shown to fail under a mutation. The minimal repro page used while debugging is temporary
and does not count as this test. Before writing a test or choosing which tests to run, read
`zkthemelab/doc/test-matrix.html`: how the suite is built (files = features, components = data) and which
spec a new test belongs in.

0. **Show a visual bug as an Artifact.** When the bug is something seen on screen, publish an
   Artifact before editing anything: the problem (a screenshot of the current Marble rendering, plus
   IceBlue when it helps as a reference), the proposed fix, and the expected result (a screenshot or
   mock-up after the fix; one per option when there are several). Wait for the go-ahead before
   step 1. A bug with nothing to see — a build, registration or token-naming error — skips this step.
1. **Test first.** Add the case to the existing spec for the feature the bug breaks (files = features;
   title starts with the widget name and ` — `; issue in a tag), reusing an existing `pv/` fixture when
   one fits. Add a new fixture, spec or project only when none fits. Show that it fails before the fix.
   See `reference/verification.md`, "Spec files and test titles".
2. **Fix, then mutate.** Fix until the test passes, then show it fails again under a mutation (the fix
   reverted or overridden).
3. **Run the affected tests.** Run what `select-tests.mjs` picks (`reference/verification.md`, "Which
   tests to run after a change"). Capture screenshot baselines before editing CSS. A failure caused by
   another change in the working tree is reported, not fixed.
4. **Update stale docs.** Check the comment next to the edited rule, `reference/component-design-notes.md`,
   `.claude/skills/zk-component-rules/components/<comp>.md`, and, for a token change, the section
   "A token change updates its docs" below.

## A token change updates its docs

When you remove or rename a token, or change what it is for, search `doc/`, `.claude/` and the
comments in `tokens/*.css` for its full `--zk-*` name and fix every mention, then run
`scripts/check-doc-tokens.sh`. A doc names tokens by full name and describes a set of tokens by
its rule, not by a list (`.claude/rules/doc-conventions.md`); that is what makes the search and
the script find every mention.

## A removed class updates every mention

When you remove or rename a class, a selector or a widget name, including a cleanup that is not
a bug fix, search every tracked file of both repositories with `git grep -i`, once for the class
(`z-<name>`) and once for the bare name (`<name>`). Files outside the component's own
docs also name classes, and the class search misses the bare name:

- `zk-component-rules/reference/*.md` and `doc/spec/**`, which list widget names
- the `siblings:` line of `doc/contracts/*.md`
- comments in other CSS files, such as `tokens/_component-theme.css`
- `zkthemelab/doc/css-mutations.json`, whose `find` strings quote served selectors; a `find` that
  no longer matches makes the mutation `invalid`, so rerun it with `scripts/css-mutation.mjs`

Fix every hit in the same change. A hit you leave must have a stated reason that you checked,
for example an element id, or an alias that maps the name to a real class. Never leave a hit
because of a reason you did not check.

## Where things live

CE (this checkout):

```
zul/src/main/resources/web/zul/css/
├── _layer-order.css   the one @layer order statement (first entry of norm.css.dsp)
├── tokens/  design tokens (colour, type, spacing, sizing, shape, elevation, motion, z-index, …)
├── base/    reset, icons, framework flex and drag classes
└── utility/ the `z-*` utility classes
         (file lists: `ls zul/src/main/resources/web/zul/css/{tokens,base,utility}`)

zul/src/main/resources/web/js/zul/<pkg>/css/   → per-component CSS, 1:1 with a .css.dsp output
```

EE/PE (sibling checkout `../zkcml`):

```
../zkcml/zkmax/src/main/resources/web/js/zkmax/<pkg>/css/   → zkmax (EE)
../zkcml/zkex/src/main/resources/web/js/zkex/<pkg>/css/     → zkex (PE)
../zkcml/zkmax/src/main/resources/web/zkmax/css/tablet/     → concatenated into one tablet.css.dsp (EE-injected)
```

Build output lands in `zul/codegen/resources/web/` (CE) and `../zkcml/zkmax/codegen/resources/web/`
/ `../zkcml/zkex/codegen/resources/web/` (EE/PE). `_`-prefixed files are **partials** — they are
bundled by `build-css.js`, never shipped individually.

### The za11y sheet (WCAG-only overrides)

Marble rules that exist only for accessibility (WCAG) live in the `za11y` module, not in the component CSS:

- Partials: `../zkcml/za11y/src/main/resources/web/js/za11y/{zul,zkmax,zkex}/css/_*-a11y.css`. Building the za11y module with `scripts/build-css.js` merges them into `za11y/css/marble.css.dsp`.
- `A11yThemeURIHandler` inserts that sheet after the framework sheets (`afterFrameworkSheets`). It shares the layer `zk-components`, so at equal specificity the za11y rule wins. It is loaded only when za11y is active.
- Only WCAG rules go in these partials. Every other fix, including the accordion close button and the biglistbox frozen-column tick, goes in the component CSS.
- Without za11y the WCAG-only rules are absent: anchornav links stay 17px, the chosenbox remove button is 20×20, and the strip close icon is 18×20. Check that the sheet was built with `scripts/check-css-dsp.js`, run for za11y.

## Commands

Each script's arguments are in its header comment; `…` below stands for them.

```bash
node scripts/build-css.js …                                       # build one module's theme CSS: zul (CE), zkmax or zkex (EE/PE), za11y; run from the zk repo root
npm run build:icon-catalog                                        # regenerates the two committed icon catalogs; not run by the normal build
./gradlew :zul:compileMarbleCss                                    # the Gradle task the builder is wired into
                                                                    # (../zkcml: :zkmax:compileMarbleCss / :zkex:compileMarbleCss);
                                                                    # also runs inside every ./gradlew build
node scripts/check-css-dsp.js …                                   # coverage check, one module per run
npm run lint:css                                                  # stylelint hygiene pass (CE; EE/PE from ../zkcml)
bash .claude/skills/marble-theme/scripts/audit-css.sh …                           # hardcoded px / orphan tokens
node .claude/skills/marble-theme/scripts/check-default-display.js …               # check 5 of the audit
node .claude/skills/marble-theme/scripts/count-important.js …                     # !important inventory
bash .claude/skills/marble-theme/scripts/check-doc-tokens.sh …                  # every --zk-* a doc names still exists
node .claude/skills/marble-theme/scripts/probe.js …                              # needs the preview module up
cd zkthemelab && ./gradlew appRun -PhttpPort=8085 --console=plain   # preview app — keep stdin open, see below
```

**The preview app is on `http://127.0.0.1:8085`.** Use `127.0.0.1`, never `localhost`. `appRun`
waits for a key on stdin and treats EOF as that key, so keep stdin open (interactive terminal, or a
FIFO held open in scripts); **never `appStart`** — under gretty 3.1.1 on Gradle 8.10 its client
never returns. `npm run lint:css` runs stylelint over the CE theme CSS (`.stylelintrc.json`;
EE/PE has its own in `../zkcml`). Build each module's CSS with `scripts/build-css.js`, and regenerate the two committed
icon catalogs with `npm run build:icon-catalog` (on demand only; the normal build does not write them);
audit it and inventory `!important` with the four skill scripts above. Details and the Playwright
projects: `reference/verification.md`.

**Capture screenshot baselines before you edit CSS.** They are not in the repository (screenshots
differ between machines): run `npm run baseline:capture -- <playwright args>` in `zkthemelab/`
on the unedited CSS, edit, rebuild, then `npm run baseline:compare -- <same args>`.

## Reference

| File | Read it when |
|---|---|
| `reference/tokens.md` | Adding, renaming or auditing a token; component-level theming variables; the z-index scale; what counts as a consumer |
| `reference/layers.md` | Anything touching `@layer`, the reset, the icon rules, or a surviving `!important` |
| `reference/zul-authoring.md` | Writing or fixing a preview page; a page that 404s or 500s; text that will not take a font; a flex row that stacks |
| `reference/brand-override.md` | A customer wants to rebrand by overriding one seed colour |
| `doc/spec/dark-mode.md` | The dark scheme: a knob that needs a dark value, a floating surface, an adopter's override in dark |
| `reference/density.md` | Compact / data-dense mode; anything about control heights |
| `reference/css-dsp.md` | Adding or renaming a CSS file; a component renders unstyled; a stylesheet 404s |
| `reference/verification.md` | Running the preview app, the Playwright suite, or screenshot baselines; the tablet gate; A/B against another theme |
| `reference/decision-principles.md` | **Before asking the Marble maintainer any appearance question.** Who fixes it, which source wins (MD3, MUI, ZK API, IceBlue), same-family baselines, and the only cases that still need the Marble maintainer |
| `reference/pitfalls.md` | **Read this before any non-trivial change.** Mistakes already made once |
| `reference/bug-filing.md` | The defect is ZK's, not the theme's, and needs a Jira ticket |
| `reference/iceblue-parity.md` | Questions about IceBlue, the `--zk-*` public API break, or Theme Pack palettes |
| `reference/css-audit.md` | Auditing CSS hygiene — orphan tokens, hardcoded colours, repeated shadows, `display` declarations that restate a default; what `scripts/audit-css.sh` reports and how to triage it |
| `reference/important-reduction.md` | Removing, reducing or justifying an `!important`; the count and probe scripts; the render-neutral proof bar |
| `reference/harness-playbook.md` | Driving the per-component verification loop (Evaluator, Generator, Design-Verifier) as the orchestrator |
| `reference/contract-tiers.md` | Writing or checking a theme contract: tiers, what a contract may hold, how to read the IceBlue sheet |
| `reference/harness-decisions.md` | Why the harness is built the way it is (architecture decision records) |
| `reference/batch-workflow.md` | Running a batch of Marble fixes that edits a shared selector: impact list before editing, separate engineer and verifier |
| `reference/component-design-notes.md` | Marble-specific design reasons and values for one component (biglistbox, button, coachmark, tabbox, toast, …), moved out of the theme-independent component rules |
| `reference/selected-state-families.md` | Choosing the selected-state colour for a list row, chip, picker or navigation item |
| `reference/popup-tokens.md` | Choosing the surface of a floating popup (`--zk-{comp}-popup-bg`) |
| `reference/color-variant-disabled-pattern.md` | Disabled styling of a colour variant (contained, outlined, text) and the specificity trap |
| `reference/focus-affordance-no-layout-shift.md` | A focus ring that changes border width and resizes the control; reading a token's real value before comparing |

## ZK version coordinates

`zkthemelab` builds against the `zk` and `zkcml` working trees through `includeBuild` +
`dependencySubstitution` (`zkthemelab/settings.gradle`), which points every `org.zkoss.*` module at
`../../zk` and `../../zkcml`, so what you preview is the source you just edited. The version comes
from `gradle.properties`. The two checkouts must be sibling directories named exactly `zk` and `zkcml`; otherwise the preview build cannot substitute them.

The rest of this section applies only to a **separate** app that consumes published FL/Eval jars, not
to anything in this repository.

ZK's FL/Eval builds publish **two servlet flavours under distinct version strings** in the eval
repository, and `dependency:resolve` succeeding does **not** tell you which one you got:

- javax (legacy): `11.0.0.FL.<date>-Eval`
- jakarta: `11.0.0-jakarta.FL.<date>-Eval` — `-jakarta` sits **before** `.FL`, not at the end

A Spring Boot 3 app needs the **jakarta** flavour; the wrong one fails at startup with
`Failed to introspect … ZkAutoConfiguration: javax/servlet/…`. `zkthemelab` is the opposite case:
it compiles against `javax.servlet:servlet-api:2.4` and runs on gretty/Jetty. List candidates with
`curl -s https://mavensync.zkoss.org/eval/org/zkoss/zk/zk/maven-metadata.xml | grep '<version>11'`;
check a resolved jar's flavour with
`unzip -p <zk.jar> 'org/zkoss/zk/ui/http/*.class' | strings | grep -c javax/servlet`.

## External reference: MUI

Marble's visual values were originally aligned with MUI 7.3.1's CSS. The component mapping used for that alignment (ZK → MUI): Button → MUI Button, Grid/Listbox → MUI Table, Window → MUI Dialog, Tabbox → MUI Tabs.

This skill's scripts live in `scripts/` and are listed under Commands. `doc/spec/index.md` remains the normative index for the specifications this skill summarises.
