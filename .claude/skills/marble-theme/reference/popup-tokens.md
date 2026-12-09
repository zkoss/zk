# Popup surface tokens — all floating popups share one bg

ZK ships several floating-popup widgets (combobox, bandbox, datebox, selectbox, searchbox, chosenbox, cascader, colorbox, menupopup, notification). When their CSS is written file-by-file, popups easily drift apart and you end up with two or three different `background-color` tokens across the theme — the user sees the surface tones jumping when they move from one popup to the next.

## Rule

All floating popups take their surface from `--zk-{comp}-popup-bg`, which defaults to `--zk-color-surface` in light (see `doc/spec/component-theme-variables.md`). In dark the pop-ups that are on `--zk-color-surface` in light, and confirmpopup and coachmark, sit on `--zk-color-surface-container`, and dialogs on `--zk-color-surface-container-high` (`doc/spec/dark-mode.md`, "Floating surfaces"). This is **not** the MD3 spec default — MD3 Menu Container is `surface-container`. Marble picks `surface` deliberately so the popup blends with the trigger/input surface beneath it (same color as `.z-combobox` / `.z-bandbox` / `.z-datebox` wrappers). Keep the default of every `--zk-{comp}-popup-bg` the same. The selectbox uses the Customizable Select pseudo-element `.z-selectbox::picker(select)` instead of a `.z-{component}-popup` class; it has no knob and writes `var(--zk-color-surface)` literally (`selectbox.css`).

Some floating components deliberately do not take `--zk-color-surface` in light:

- **Severity messages** (notification, toast, errorbox) take the container tint of their severity, in both schemes: `--zk-notification-bg` and `--zk-toast-bg` are `--zk-color-status-info-container`; the errorbox has no knob and uses `--zk-color-error-container`.
- **Anchored cards** (confirmpopup, coachmark) take `--zk-color-surface-container-low`.
- **Navbar pop-ups and the loading box** use a surface container and **tooltips** a dark fill, without a popup knob.

A severity message takes a container tint because an MD3 alert carries its severity with the leading icon plus a tinted container. Confirmpopup and coachmark use a neutral card, so all anchored floating cards read as one family (reason in `doc/contracts/confirmpopup.md`, "Design Contract"). Keep each exception in step with its knob comment when you change it.

If you ever change the rule, change **all** popup components at once. List them with:

```bash
grep -rnE "(popup|notification|toast|coachmark)(-warning|-error)?-bg:" zul/src/main/resources/web/zul/css/tokens/_component-theme.css
```

## Why this trap is easy to fall into

Each component's CSS file is independent — there is no shared mixin or token alias for "popup surface". When a Generator/Evaluator only inspects one component at a time, a single off-token slipping through (e.g. `surface-container` left over from an earlier MD3-spec-strict pass) is invisible to the audit.

The bundle check for any popup component must read its `background-color` and compare it against the knob `--zk-{comp}-popup-bg`, not a fixed token (its default depends on the scheme) — and not just "is it a valid surface token".
