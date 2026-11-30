# Review checklist

The issues reviewers found most often in zk, zkcml and zkThemeTemplate pull
requests, most frequent first. A tag such as `zk#3683` is pull request 3683 of
zkoss/zk. Most examples were posted as inline comments, which
`gh pr view --comments` does not print: read them in the PR's Files changed
tab, or with `gh api repos/zkoss/zk/pulls/3683/comments --paginate`.

## 1. Docs, comments and agent config still describe the old code

A PR removes, renames or changes something (a file, token, script, npm task,
CSS rule or workflow step). Comments, `doc/`, `.claude/` skills and rules,
`CLAUDE.md`, release notes or build entries still point at the old state.
Most of them sit in files the PR never touched.

- Check: for every name the diff removes or renames, search its full name in
  zk and `../zkcml`: `doc/`, `.claude/`, CSS comments, `package.json`, Gradle
  and Maven files.
- Seen: `CLAUDE.md` still named an MCP server after `.mcp.json` was deleted
  (zk#3661).

## 2. A fix reaches some siblings but not all

The same mechanism lives in parallel places, and the PR fixes only some of
them. Typical groups are sibling components (Combobox, Bandbox, Datebox,
Timebox, Spinner; Timepicker and Daterangebox in zkcml), Listbox and Tree,
sibling XSD types, keyboard and mouse paths, the zkmax tablet sheets, and
master and the 9.6 branch.

- Check: list the places that share the mechanism, not only the symptom or
  the name, and search for the same selector or pattern. Include the zkcml
  counterparts and the other maintenance branch.
- Seen: the open-invalid border fix went to Combobox and Datebox but not
  Bandbox (zk#3738).

## 3. Dead code left behind

After the change, a guard, field, CSS rule, override or file no longer does
anything.

- Check: for each removed rule or branch, look for code that existed only to
  counter it or feed it.
- Seen: `.z-groupfoot .z-label { color: inherit }` stayed after `.z-label`
  stopped setting a colour (zk#3687).

## 4. A CSS rule reaches too far or loses the cascade

A selector hits other molds or a nested instance of the same component, or a
new rule beats or loses to a state rule.

- Check: list the molds that share the root class, and picture the same
  component nested inside itself. Compare specificity and order against the
  disabled, invalid, readonly and focus rules, against inline styles and
  against forced colours. Unlayered rules beat every `@layer`.
- Seen: `.z-slider:focus-visible { outline: none }` removed the knob mold's
  focus ring (zk#3687).

## 5. Tests missing, not reproducing the issue, or off-convention

- Check: a bug fix has a zktest case. A zkthemelab Playwright spec does not
  count, because CI does not run it. The test follows the issue's steps.
  Moving the only check to `@Tag("IceBlueOnly")` leaves Marble untested. Each
  `IceBlueOnly` tag has the one-line `// IceBlue-only: <reason>` comment
  (`.claude/rules/iceblue-tests.md`). A change to a test task must not let the
  tests run against the wrong theme or without a jar they need.
- Seen: the issue was about a badge in an RTL container, but neither the test
  nor its page put one there (zk#3654).

## 6. Build, SBOM or release output silently wrong

- Check: run the whole task chain in one invocation. Compare the script with
  its sibling on the other branch. When a PR removes a build step, find every
  other consumer of what that step produced.
- Seen: removing `compileLess` left IceBlue-family themes without their za11y
  sheet (zkcml#1415).

## 7. Duplicated logic instead of a shared helper

- Check: when the diff adds a block that repeats code elsewhere, the two
  belong in one shared helper, constant or style rule. For CSS, share the
  rule or its tokens; do not make one component render another's zclass,
  such as `z-button`.
- Seen: the keyboard and click paths repeated the movable-panel predicate,
  and the two copies had already drifted apart (zkcml#1406).

## 8. The initial render is fixed, the runtime path is not

The fix works on the first render but not after a setter, a re-render, or
focus and blur, or not on zhtml and included pages.

- Check: for each class, style or state the fix sets in `domClass_`, `bind_`
  or a renderer, find the setter and the other entry points. Watch for cached
  sizes such as `_hflexsz`.
- Seen: `A.setDir` left a stale `z-a-reverse` class (zk#3661).

## 9. Tokens and component knobs misused (Marble)

- Check: no literal where a `--zk-*` token exists. A component follows its
  own public knobs (`--zk-<component>-*`) rather than system tokens. New knobs
  are registered in `doc/spec/component-theme-variables.md` and its
  Playwright spec.
- Seen: the fileupload size line used `on-surface-variant` and ignored
  `--zk-fileupload-color` (zk#3714).

## 10. The fix does not reach the root cause

The fix patches the symptom where it shows, and the same cause still breaks
other paths.

- Check: name the cause, then list every path that reaches it.
- Seen: a Calendar fix kept the browser-time-zone `_moment.toDate()`, which
  also feeds `getYDelta` and `getEraName` in `datefmt.ts`, so a
  Japanese-calendar Datebox at an era boundary formats the wrong era or year
  (zk#3684).

## Do not report

- A missing test for a fix that only changes `zul.xsd`.
