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
- **CI:** GitHub Actions (`.github/workflows/`)

## Build Commands

### TypeScript / JavaScript
```bash
npm run build        # build all TS/JS (gulp)
npm run dev          # watch mode
npm run type-check   # type check only, no output
npm run lint -- <module>/src/main/resources/web/js   # ESLint per module (what CI's jscheck runs); the repo-wide form cannot pass and rewrites files
```

### CSS (Marble)
```bash
./gradlew checkMarbleCss   # build the Marble CSS; fails on an orphaned component CSS or a css-uri with no built .css.dsp
```

### Java
```bash
./gradlew clean build         # full build
./gradlew checkstyleMain      # Java style check only
./gradlew :zk:build           # single module build
./gradlew publishToMavenLocal # publish to local Maven so zktest picks up latest changes
```

## Code Style

### TypeScript / JavaScript
- ESLint config: `eslint.config.js` (root, flat config — ESLint 9). It loads the legacy
  `.eslintrc.js` through `FlatCompat`, so rule changes usually belong in `.eslintrc.js`.
- Custom rules: `eslint-plugin-zk/` — do not disable without review
- Microsoft SDL plugin is enabled for `**/*.ts` only, declared natively in `eslint.config.js`
  (`FlatCompat` cannot load SDL v1.1.0, so the legacy config's SDL entries are filtered out) —
  security patterns are enforced
- **ESLint errors block CI** — fix all errors before committing

### Java
- Checkstyle config: `config/checkstyle/`
- Violations block CI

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

# Full test suite (excludes WCAG and ForkJVMTestOnly)
cd zktest && ./gradlew test

# WCAG / accessibility tests (requires Lighthouse)
cd zktest && ./gradlew testWCAGOnly
```

**Important:** Check the test file for `@ForkJVMTestOnly` or `@Tag("ForkJVMTestOnly")` annotation to decide whether to use `test` or `testGroupForkJVMTestOnly`. Tests tagged `@Tag("IceBlueOnly")` assert IceBlue-specific behaviour and are skipped by `test` while the default theme is Marble — never delete or rewrite them (see `.claude/rules/iceblue-tests.md`).

### Location & Naming Convention
- Path: `zktest/src/test/java/org/zkoss/zktest/zats/test2/`
- Pattern: `B{majorVersion}_{IssueId}Test.java`
- Example: `B100_ZK_5529Test.java` → ZK 10.x, issue ZK-5529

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
2. Write the test first in `zktest/` using the issue ID in the filename
3. Add the corresponding ZUL test page in `zktest/src/main/webapp/test2/`
4. Register the ZUL page in `zktest/src/main/webapp/test2/config.properties`
5. Implement the fix
6. If ZUL component API changed (attribute/element added or removed), update `zul/src/main/resources/metainfo/xml/zul.xsd`
7. Run `npm run lint -- <module>/src/main/resources/web/js && npm run type-check && ./gradlew checkstyleMain` (per module — the repo-wide lint cannot pass on any checkout and rewrites files through zk/preferNativeClass)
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
