---
paths: "zktest/src/test/java/**/*Test.java"
description: ZK WebDriver test conventions and API reference
---

# Test API Quick Reference (WebDriverTestCase)

## Lifecycle
- `connect()` — load the ZUL page; returns the `WebDriver`, also held in the protected `driver` field (there is no `getDriver()`)
- `connect(path)` — load specific path
- `waitResponse()` — wait for AU round-trip (call after EVERY interaction)

## Selectors & Assertions
- `jq(".z-button")` — jQuery selector, returns JQuery wrapper
- `.exists()`, `.text()`, `.css("prop")`, `.toWidget()`, `.find(sel)`
- `widget(jq)` — get ZK widget reference from JQuery
- `jq("$foo")` selects the widget whose id is `foo`, so `jq("$w-title")` is a widget id, not the `-title` sub-node: reach a sub-node with `jq("$w").find(".z-west-collapsed")` (the class is `<zclass>-<part>`, from the mold's `this.$s('<part>')`)
- `eval(js)` — execute JavaScript on client; it returns nothing, read a value with `getEval(js)`

## Interactions
- `click(widget)`, `type(widget, text)` — convenience methods
- `getActions()` — get Selenium Actions (NOT `new Actions(driver)`)
- Drag: `clickAndHold` -> `moveByOffset` -> `release` (NOT `dragAndDropBy`)

## Pitfalls
- Check for `@ForkJVMTestOnly` annotation -> use `testGroupForkJVMTestOnly` task
- Always `waitResponse()` between interaction and assertion
- A locator that matches nothing makes `click()` throw `NullPointerException`, not "element not found"
- `eval` and `getEval` wrap the script in `( … )` as one expression: run several statements as an IIFE, `function () { …; … }()`
- `getEval` returns `String.valueOf(result)`, so JS `null`/`undefined` arrive as the strings `"null"`/`"undefined"`, never Java `null`; `jq(…).attr()` and `.val()` go through it too, so `assertNotNull(jq(…).attr("x"))` always passes
- In a ZUL zscript, turn a value that may be null into a string with `"" + x`: BeanShell resolves `String.valueOf(null)` to the `char[]` overload and throws, the handler stops, and the label keeps its old value. When a value "does not change", look for `UiEngineImpl handleError` in the test XML's system-err before blaming the component
- `sendKeys` of a letter to a readonly `<input>` sometimes arrives with `keyCode` 0, and a readonly Combobox picks its item by `String.fromCharCode(keyCode)`: drive readonly keyboard selection with a special key (`Keys.ARROW_RIGHT`). Rerun a suspected flake with `cleanTest test`; a repeated `test` is UP-TO-DATE and runs nothing
- zktest puts `za11y` on the classpath (`zktestWithoutA11y=false` in `zktest/gradle.properties`), and its augments change CE widget behaviour (Spinner, Doublespinner and Timebox step on release, not while held): before a test relies on a CE default interaction, grep `../zkcml/za11y/src/main/resources/web/js/za11y` for an override of the method
