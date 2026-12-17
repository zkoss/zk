---
paths: "zktest/**"
description: IceBlue-only tests are tagged and skipped while the default theme is Marble
---

# IceBlue-only tests

- ZK 11's default theme is Marble. IceBlue is still a supported theme, shipped separately, but the zktest suite runs on Marble.
- A test whose assertions hold only under IceBlue (pixel sizes, colours, fonts, `~./iceblue*` paths, Font Awesome glyphs) carries `@Tag("IceBlueOnly")` — on the class when every method depends on IceBlue, on the single method otherwise.
- `./gradlew test` and `testGroupForkJVMTestOnly` exclude that tag. `./gradlew testIceBlueOnly` runs only those tests, on IceBlue: zktest already depends on `org.zkoss.theme:iceblue` and the task sets `zktest.theme=iceblue`.
- zktest takes `org.zkoss.theme:iceblue` and `iceblue_c` only from mavensync (`mavenLocal` excludes them, so `publishToMavenLocal` does not reach them). To test an unreleased zkThemeTemplate change, build the jar with `../zkcml/zkthemebuilder/build.sh`, run for that theme (its `template` submodule is zkThemeTemplate), and pass it as `-PiceblueJar=<jar>` or `-Piceblue_cJar=<jar>`.
- To see IceBlue elsewhere: add `-Dzktest.theme=iceblue` to another test task, or open a page under `appRun` with `?zktheme=iceblue` (gretty runs its own JVM, so `-D` does not reach it).
- Never delete, rewrite or "fix" an IceBlue-only test to make it pass on Marble — tag it. A test that merely mentions IceBlue in a label, a comment or an unused theme switcher is NOT IceBlue-only and stays untagged so it can catch Marble regressions.
- Every `@Tag("IceBlueOnly")` has a one-line `// IceBlue-only: <reason>` right above it (above `@Test` when the tag is on a method). The reason names the IceBlue-specific value the test asserts (size, colour, token, glyph) and what Marble does instead, so a later reader can tell when the tag can come off. A new test that depends on IceBlue is tagged the same way.
- A zkThemeTemplate fix is tested in zk: its zktest class, ZUL page and `config.properties` line ride in the zk PR of the same `ZK-XXXX`, because the template's `src/test` holds only a preview app. A template PR with no such zk PR is a convention gap. Tag the test `IceBlueOnly` only when its assertions hold only under IceBlue.
