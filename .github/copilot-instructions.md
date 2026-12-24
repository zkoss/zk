# ZK Framework — AI Development Guide

## Project Overview
ZK is an open-source Java web framework. The sibling directory `../zkcml/` contains enterprise extensions that depend on this project.

**Modules:**
- `zk/`, `zul/`, `zkbind/`, `zhtml/` — core framework (TypeScript + Java)
- `zcommon/`, `zel/`, `zweb/`, `zweb-dsp/`, `zkplus/` — shared utilities
- `zktest/` — Selenium integration tests
- `eslint-plugin-zk/` — custom ESLint rules

## Version

**Always read the current version dynamically** from `gradle.properties` — never hardcode.
- `zk/gradle.properties` (CE)
- `zkcml/gradle.properties` (EE — at `../zkcml/`)

The active development version ends in `-SNAPSHOT`. Both files must always stay in sync.

Version code mapping (used in file naming): `10.0.0` → `100`, `10.4.0` → `104`, `11.0.0` → `110`.

To update version:
```bash
./gradlew upVer -PchangeVersionTo=X.Y.Z
./gradlew versionCheck -Pcheck.version=X.Y.Z
```

## Tech Stack
- **Frontend:** TypeScript 5.3.3 + JavaScript, Gulp 5 + Webpack 5
- **Backend:** Java 17, Gradle
- **Java level:** `jdkVersion` in `gradle.properties` is read by the root `build.gradle`, `javadoc.gradle` and `release.gradle`; zkcml keeps its own in `../zkcml/gradle.properties`, read by `../zkcml/build.gradle`. Everything else carries a literal 17: the standalone Gradle builds (`options.release = 17`), the Maven poms (`<release>17</release>`) and the workflows (`java-version: 17`). A level change updates all of them, in both repos, and the Backend line above and its copy in `../zkcml/.github/copilot-instructions.md`.
- **CI:** GitHub Actions (`.github/workflows/`)

## Build Commands

### TypeScript / JavaScript
```bash
npm run build        # build all TS/JS (gulp)
npm run dev          # watch mode
npm run type-check   # type check only, no output
npm run check:tsc    # zk and ../zkcml: tsc, then each module's noImplicitAny count against config/tsc-baseline.json (-- --root . --update records zk's counts; a bare --update rewrites both repos' baselines)
npm run lint -- <module>/src/main/resources/web/js   # ESLint per module, reporting warnings (./gradlew :<module>:jscheck runs it with the module's warning cap); the repo-wide form cannot pass and rewrites files
```

### CSS (Marble)
```bash
./gradlew checkMarbleCss   # build the Marble CSS; fails on an orphaned component CSS or a css-uri with no built .css.dsp
./gradlew csscheck         # Stylelint through npm run lint:css; part of ./gradlew check
```

### Java
```bash
./gradlew clean build         # full build
./gradlew checkstyleMain      # Java style check only
./gradlew checkJavaLint       # javac lint, Error Prone and Checkstyle warnings per module against config/java-lint-baseline.json; -PjavaLintUpdate records the counts
./gradlew :zk:build           # single module build
./gradlew publishToMavenLocal # publish to local Maven so zktest picks up latest changes
```

### Pitfalls
- Never verify a change with `-PgradleFrontendSkip=true`: `compileTypeScript`, `jscheck`, `compileMarbleCss`, `checkMarbleCss`, `csscheck` and `tscheck` are each `setOnlyIf { gradleFrontendSkip == 'false' }`, so the flag skips them and the build still ends `BUILD SUCCESSFUL` having checked nothing.
- `./gradlew :<mod>:jscheck` lints that module's `src/main/resources/web/js` and exits 0 for a module without one (`lint` passes `--no-error-on-unmatched-pattern`); `./gradlew :<mod>:jsfix` applies the autofixes. A module's `check`, and so `build`, depends on `jscheck` only when a sibling `../zkcml` exists: the TS sources refer to EE types.
- Type-check EE against CE with `(cd ../zkcml && ./gradlew tscheck)`: it runs `scripts/check-tsc.js` over `../zk` and zkcml (zkcml's `tsconfig.json` extends `../zk/tsconfig`). A tsc error fails it, and so does a module whose noImplicitAny count rises above its entry in that repo's `config/tsc-baseline.json`, or above the merge-base's entry (a missing module counts 0). A drop must be recorded with `--update` (`npm run check:tsc -- --root . --update` in zk, `node ../zk/scripts/check-tsc.js --root . --update` in zkcml) whenever the change touches a tsc input (a script, `tsconfig*.json`, `package.json` or `package-lock.json`) in either checkout, and a drop the other repo causes needs the baseline commit in the repo that dropped. The root `./gradlew tscheck` fails while zkcml is an included build (Gradle 8: "Cannot use mustRunAfter to reference tasks from another build").
- `lint` reports warnings too. A warning fails `jscheck` only when it lifts its module above that module's entry in the `eslintMaxWarnings` map of the `jscheck` task in `build.gradle` (zkcml: its own `build.gradle`); CI's `lint` job never fails on one. Register a new rule as `'error'`, and lower a module's entry after fixing its warnings.
- The `*.js` and `*.ts` overrides in `.eslintrc.js` are configured separately: a rule or option set in one does not reach the other (`zk/noMixedHtml` carries its options in both).
- `checkJavaLint`, which `check` runs on JDK `jdkVersion` only, fails on a module's count of a lint category above its `config/java-lint-baseline.json` entry, and on one below it when the change touches the module, edits its entry or changes what decides the counts (`build.gradle`, `config/errorprone/checks-off.txt`, `config/checkstyle/`, `scripts/check-java-lint.js`); the change is measured from the nearest master or N.N branch on upstream, else origin, else a local master, or from `-PjavaLintBase=<rev>` (CI passes the PR base), and without either from `HEAD`, which it notes.
- zkcml's `lintJava` compiles against zk and reads zk's `config/errorprone/checks-off.txt`, its `checkstyleMain` reads zk's `config/checkstyle/` (`checkstyle.xml` and `suppressions.xml`), and its `checkJavaLint` runs zk's `scripts/check-java-lint.js`, so a zk change that moves zkcml's counts (deprecating an API zkcml uses, changing those files) updates zkcml's `config/java-lint-baseline.json` in the paired EE PR; zk's CI does not build zkcml.

## Code Style

### TypeScript / JavaScript
- ESLint config: `eslint.config.js` (root, flat config — ESLint 9). It loads the legacy
  `.eslintrc.js` through `FlatCompat`, so rule changes usually belong in `.eslintrc.js`.
- Custom rules: `eslint-plugin-zk/` — do not disable without review
- Microsoft SDL plugin is enabled for `**/*.ts` only, declared natively in `eslint.config.js`
  (`FlatCompat` cannot load SDL v1.1.0, so the legacy config's SDL entries are filtered out) —
  security patterns are enforced
- **ESLint errors block CI** — fix all errors before committing
- An `eslint-disable` directive names the rules it disables and ends with `-- <reason>`, as does
  an `/* eslint <rule>: off */` config comment (`off` or `warn`). `reportUnusedDisableDirectives`
  in `eslint.config.js` is `'error'`.
- A ratchet counts each file's suppressions (`eslint-disable` rules, the rules an `eslint` config
  comment sets to `off` or `warn`, Checkstyle `@SuppressWarnings` values,
  `config/checkstyle/suppressions.xml` entries) against `config/suppression-baseline.json`:
  `npm run check:suppressions`. A count above its entry fails, and one below it too unless the
  change leaves the file untouched and its entry as on the base, and leaves
  `config/checkstyle/checkstyle.xml`, `scripts/check-suppressions.js` and
  `scripts/check-comments.js` unchanged. So does a changed file that gains
  over its merge-base version an `eslint-disable` naming no rule or giving no reason, or such a
  config comment giving none (narrowing the rules of one it had is not gaining).
  `npm run check:suppressions -- --update` records an accepted count change and refuses while
  such a new directive exists.

### eslint-plugin-zk
- Lint loads the plugin's build output (`main: ./dist/src/index.js`; `dist/` is gitignored and there is no `prepare` script). `jscheck` depends only on `npm_install`; only the root `clean` and `classes` depend on `buildESLintPlugin`. Run `./gradlew buildESLintPlugin` on a fresh clone (the error reads `ESLint couldn't find the plugin "eslint-plugin-zk"`; do not follow its `npm install eslint-plugin-zk@latest` advice) and after every edit under `eslint-plugin-zk/src/`, or `jscheck` lints with the previous build and reports green.
- A new rule is live only after all four: `src/rules/<Name>.ts`; its re-export in `src/rules/index.ts`; a `'zk/<Name>': 'error'` line in the hand-maintained `configs.recommended.rules` in `src/index.ts` (both `.eslintrc.js` overrides extend `plugin:zk/recommended`); and `./gradlew buildESLintPlugin`. Miss the third and the rule runs on nothing while `npm test -w eslint-plugin-zk` (RuleTester imports the rule module directly) and `jscheck` stay green.
- A rule's `fix()` must stay pure: return fixer operations, never write a file or spawn a process. ESLint calls `fix()` for every report; `--fix` only decides whether the returned ranges are applied. `preferNativeClass` breaks this: its `fix()` runs a `jscodeshift` codemod on the linted file and returns `[]`, so any lint run that reaches the ES5 `zk.$extends` fixtures under `zktest/src/main/webapp/` and `zksandbox/src/main/webapp/` rewrites them. No module `web/js` tree holds one; after any wider run, restore each rewritten file before committing.

### Java
- Checkstyle config: `config/checkstyle/`
- A Checkstyle module's `severity` sets how it is enforced: `error` (the default) fails `checkstyleMain`, `warning` is capped per module by `checkJavaLint` against `config/java-lint-baseline.json`, and `info` is reported but not enforced.
- `lintJava` also runs Error Prone, pinned at 2.42.0 because 2.43 and later run on Java 21 only; `checkJavaLint` caps each check per module (`errorprone:<Check>`; the checks in `config/errorprone/checks-off.txt` are off). The check does not tell ERROR-level checks from WARNING ones, so fix or suppress a new ERROR-level finding rather than record it; cap an ERROR-level check above 0 only for a known defect that has its own ticket. Suppress a deliberate finding at the narrowest element with `@SuppressWarnings("<Check>")` and a `// <reason>` on the same line.
- Violations block CI

### Comments

Write a comment only for what the code cannot show (a decision, a trap, a unit, a reason);
a comment that cites a ticket is one line, `// ZK-XXXX: reason`.

A new inline comment in Java, TS, JS or CSS is at most two lines: three or more consecutive
comment lines (`//` lines and `/* */` comments on adjacent lines count together; a `/**`
doc comment on a module-level declaration or a class member is not counted) is not written,
commented-out code included. The file header, lint and tool directives and third-party files
are exempt; an existing longer comment is not rewritten for this alone, but rewording most of
one counts as writing it anew.
CI enforces these rules with a ratchet (`npm run check:comments`; baseline counts and
whole-file third-party/generated exemptions live in `config/comment-baseline.json`); after
removing existing violations, run `npm run check:comments -- --update` to record the new
counts, which the check requires to match.

These rules cover code comments, not API docs: a new `public` / `protected` member gets its
JavaDoc / TSDoc as usual (what it does, `Default`, `@since`), as many lines as it needs.
A getter / setter pair is documented once: the getter states the value, its `Default` and what
the property means; the setter states the accepted values, their normalisation (`""` to null),
side effects and `@throws`, and links back with `@see #getXxx`.

Do not write (and delete one you meet):
- a comment the code already explains: it restates the name, the type, the next line or an
  obvious step, as a `// super` label above a single override does;
- a section marker: a line heading a run of members (`//-- Object --//`, `//super//`), or a
  rule line of dashes or `=` wherever it stands; a heading that says more than a name (a
  design reference, a sentence) keeps those words as a plain `//` comment;
- a `/*package*/` note;
- a leftover from local development: commented-out code or debug output, `// test`,
  `// temp`, a note to self;
- an empty comment (`/** */`, a bare `//`);
- a comment in a LESS file, headings included, except a palette's first line naming it
  (`// Amber`);
- in a test2 test, a description the test or its ZUL page already shows (the header's
  Purpose / Description included), or a JavaDoc holding only `@author`.

Never delete (this list wins over the one above):
- the file header (the comment at the top of a file that carries the copyright notice,
  before `package` in Java), except a test2 header's Purpose / Description above;
- a ticket comment, in any past form (`//ZK-1234`, `Bug ZK-1234`, `B65-ZK-1234`,
  `Bug 1801028`);
- a WCAG note; a new one opens with the ticket that adds it
  (`// ZK-6084: WCAG 1.4.12 Text Spacing: …`);
- anything in a third-party file (one carrying a third-party licence notice, a ZK file with
  copied code included); a change there is marked `// ZK-XXXX: reason`, and an upgrade
  re-applies every ZK marker;
- lint and tool directives (`eslint-disable`, `@ts-expect-error`, `@internal`, `/*safe*/`),
  and a comment that is a block's only content;
- `public` / `protected` JavaDoc and TSDoc with content outside a test2 test, and
  `// IceBlue-only: <reason>` in a test2 test;
- `TODO` / `FIXME`.

## Testing Requirements

**Do NOT use the VS Code IDE's built-in test runner (▶ play button).** It bypasses Gradle's resource processing, leaving `@version@` placeholders unresolved, causing `Language not found: xul/html` errors. Always use the CLI commands below.

**Every bug fix and new feature MUST include a test case.**

### How to Run Tests

```bash
# Run a single test class (from project root)
cd zktest && ./gradlew test --tests "org.zkoss.zktest.zats.test2.B110_ZK_6047Test" -PmaxParallelForks=1 --console=plain --no-daemon

# If the test has @ForkJVMTestOnly or @Tag("ForkJVMTestOnly") annotation (requires Docker)
cd zktest && ./gradlew testGroupForkJVMTestOnly --tests "org.zkoss.zktest.zats.test2.B101_ZK_5716Test" -PmaxParallelForks=1 --console=plain --no-daemon

# IceBlue-only tests (@Tag("IceBlueOnly")) are skipped by test; run them on purpose with
cd zktest && ./gradlew testIceBlueOnly -PmaxParallelForks=1 --console=plain --no-daemon

# Schema checks (@Tag("SchemaOnly")): zk.xsd, zul.xsd, the metainfo XML and the Javadoc `Default:` literals against the code; excluded from test; a run of test without --tests ends with it
cd zktest && ./gradlew testSchemaOnly

# Full test suite (excludes WCAG, ForkJVMTestOnly, IceBlueOnly and SchemaOnly; ends with testSchemaOnly)
cd zktest && ./gradlew test

# WCAG / accessibility tests (axe-core)
cd zktest && ./gradlew testWCAGOnly
```

**Important:** Check the test file for `@ForkJVMTestOnly` or `@Tag("ForkJVMTestOnly")` annotation to decide whether to use `test` or `testGroupForkJVMTestOnly`; a class tagged `@Tag("SchemaOnly")` runs with `testSchemaOnly`. Tests tagged `@Tag("IceBlueOnly")` assert IceBlue-specific behaviour and are skipped by `test` while the default theme is Marble — never delete or rewrite them (see `.claude/rules/iceblue-tests.md`).

### Location & Naming Convention
- Path: `zktest/src/test/java/org/zkoss/zktest/zats/test2/`
- Pattern: `B{verCode}_{IssueId}Test.java` for a bug, `F{verCode}_{IssueId}Test.java` for a feature; `verCode` is the target branch's `gradle.properties` version (`11.0.0-SNAPSHOT` → `110`)
- Example: `B100_ZK_5529Test.java` → ZK 10.0.0, issue ZK-5529

### Test Template
```java
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.zkoss.test.webdriver.WebDriverTestCase;

public class B100_ZK_5529Test extends WebDriverTestCase {
    @Test
    public void test() {
        connect();
        waitResponse();
        // jq() for jQuery-style selectors
        assertTrue(jq(".z-component").exists());
    }
}
```

- Extends `org.zkoss.test.webdriver.WebDriverTestCase`
- For Selenium actions, use `Actions action = getActions();` instead of instantiating `new Actions(...)` directly
- For drag interactions, do not use `dragAndDropBy`; write the sequence explicitly with `action.clickAndHold(...)` and the follow-up move/release calls
- A corresponding ZUL page must be added under `zktest/src/main/webapp/test2/`
  - ZUL naming uses dashes: `B100-ZK-5529.zul` (Java test uses underscores)
- After adding the ZUL page, register it in `zktest/src/main/webapp/test2/config.properties`:
  ```
  B100-ZK-5529.zul=A,M,ComponentName
  ```
  - Field 1 — Code Level: `A`=Important, `B`=Unknown, `C`=Unimportant
  - Field 2 — UX Level: `H`=Hard, `M`=Middle, `E`=Easy
  - Field 3+ — affected component names (e.g., `Tree`, `Listbox`, `Grid`)
- The zktest test sources are a separate compile target: after adding or renaming a test class, or a composer a page needs, run `cd zktest && ./gradlew compileTestJava`. The root build and CI never compile them, so a file name that does not match its `public class` surfaces only there.

## CI
- `zk-build.yml` and `codeql.yml` run on `pull_request`: a PR's check builds and scans the PR itself, CE only. A fork PR gets no secrets, so neither checks out zkcml, and without `../zkcml` no module's `check` depends on `jscheck`. `zk-build.yml` then lints the CE modules' `web/js` through `eslint.ci.config.js`, which turns off the four `@typescript-eslint/no-unsafe-*` rules the unresolved EE types would trip and, for `.ts` files, the unused-directive report (their directives would look unused), runs `npm run lint:css`, the suppression ratchet (`npm run check:suppressions`) and its tests, the `eslint-plugin-zk` tests, the `check-tsc` tests (`scripts/check-tsc.test.mjs`) and the `check-java-lint` tests (`scripts/check-java-lint.test.mjs`), and runs the comment ratchet (`npm run check:comments`) and its tests in a separate `comment-ratchet` job. Jenkins and the local gate verify the CE+EE pair, those four rules, unused directives and `tsc` included. GitHub Actions does not run the tsc ratchet itself: zk's `tsconfig.json` loads the EE types from `../zkcml`. The joint Jenkins build runs it through zkcml's `check`, which depends on `tscheck`.
- `check-pr-files.yml` stays on `pull_request_target` (it reads the PR through the API and writes labels, never checking out PR code), so a PR runs the base branch's copy: a change to it takes effect only once it merges. GitHub blocks `pull_request_target` on a public repository unless an Actions event policy allows it; a blocked run ends as `startup_failure`.
- `zk-build.yml` and `codeql.yml` run `./gradlew clean build` after a `sed` comments out every `includeBuild` in `settings.gradle`, so CI never builds zkcml, zktest, zksandbox or zkthemelab.
- `codeql.yml` analyses Java and TypeScript with `build-mode: none` (nothing is compiled), and its `init` step runs before that `sed`. Take its code-scanning results, or their absence, as no proof either way; verify locally.
- `org.seasar.container:s2-framework` resolves only from the jar in `dist/lib/ext/`: `exclusiveContent { … flatDir … }` in `zkplus/build.gradle` excludes every network repository for that group. A `:zkplus:compileJava` resolution failure means that jar or the filter was disturbed; check the diff.

## Source Layout
- TS source: `{module}/src/main/resources/web/js/`
- Java source: `{module}/src/main/java/org/zkoss/`

## Critical Constraints
- Do NOT change public Java APIs in `zk/`, `zul/`, or `zkbind/` without checking impact on `../zkcml/`
- If any ZUL component attribute or element is added/removed/changed, update `zul/src/main/resources/metainfo/xml/zul.xsd` accordingly
- When adding, upgrading or removing a third-party library (a vendored file, or a Maven/npm dependency), confirm its version and licence and update `sbom.gradle` to match, and `zkdoc/THIRD-PARTY-LICENSES` for a jar under `dist/lib/`; the build flags an unknown creator or licence and checks the files under `web/js/**/ext/` and the npm packages `scripts/build-css.js` copies, but other copied files (a font, CSS or image elsewhere, or code pasted into a `.ts`/`.java` source) are checked only in review
- When you upgrade a jar under `dist/lib/ext/`, upgrade the jars it needs at runtime in the same change, to the versions its POM declares: `jackson-databind` needs `jackson-core` of the same version and `jackson-annotations` of the same major.minor (2.22.4 → 2.22). `prepareBin` compares each jar only with its own `zkdoc/THIRD-PARTY-LICENSES` entry, so it does not catch a mismatch between them
- Issue tracker: https://tracker.zkoss.org/projects/ZK

## Workflow for Each Issue
1. Find or create the issue in tracker
2. Write the test first in `zktest/` using the issue ID in the filename, starting from the `java` snippet in `.vscode/potix.code-snippets` (the Potix header)
3. Add the corresponding ZUL test page in `zktest/src/main/webapp/test2/`, from the `zul` snippet there
4. Register the ZUL page in `zktest/src/main/webapp/test2/config.properties`
5. Implement the fix
6. If ZUL component API changed (attribute/element added or removed), update `zul/src/main/resources/metainfo/xml/zul.xsd`
7. Run `./gradlew :<module>:jscheck && npm run check:tsc && ./gradlew checkJavaLint` (jscheck lints per module and fails when the module's warnings rise above its cap — the repo-wide lint cannot pass on any checkout and rewrites files through zk/preferNativeClass)
8. Verify the test passes
9. Add the issue to `zkdoc/release-note` (see Release Note below)
10. PR title must reference the issue ID

## Release Note
Each issue adds one line to `zkdoc/release-note`, in the same commit as the fix, under the top (unreleased) version. The Jira issue type picks the section, and the text after `ZK-XXXX: ` is the Jira summary:
- **New Feature** → `* Features`, as `  ZK-XXXX: <summary>`
- **Bug** → `* Bugs`, as `  ZK-XXXX: <summary>`
- **Improvement** → `  * Other Changes`, the last item of `* Upgrade Notes` (add the heading if the version has none yet), with each issue listed below it as `    + ZK-XXXX: <summary>`:

```
* Upgrade Notes
  + <upgrade note>
  * Other Changes
    + ZK-XXXX: <summary>
    + ZK-YYYY: <summary>
```
