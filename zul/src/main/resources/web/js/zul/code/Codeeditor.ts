/* Codeeditor.ts

	Purpose:

	Description:

	History:
		Wed Jun 17 22:25:01 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
import { EditorState, Compartment, type Extension } from '@codemirror/state';
import { EditorView, lineNumbers, keymap } from '@codemirror/view';
import { defaultKeymap, history, historyKeymap } from '@codemirror/commands';
import { syntaxHighlighting, HighlightStyle, indentUnit } from '@codemirror/language';
import { tags } from '@lezer/highlight'; // CodeMirror's highlight-tag vocabulary; a hard peer of @codemirror/language
import { xml } from '@codemirror/lang-xml';
import { java } from '@codemirror/lang-java';
import { javascript } from '@codemirror/lang-javascript';
import { css } from '@codemirror/lang-css';
import { json } from '@codemirror/lang-json';
import { html } from '@codemirror/lang-html';
import { sql } from '@codemirror/lang-sql';
import { markdown } from '@codemirror/lang-markdown';

/**
 * Dark-surface syntax palette, used when the editor renders dark. Colors are VS Code Dark+ inspired
 * to read well on the `#1e1e1e` surface, and each is themeable through a
 * `--zk-codeeditor-token-*` custom property (see the theme profiles), with the
 * literal as the fallback when no theme overrides it.
 */
const darkHighlightStyle = HighlightStyle.define([
	{ tag: tags.keyword, color: 'var(--zk-codeeditor-token-keyword, #569cd6)' },
	{ tag: [tags.string, tags.special(tags.string)], color: 'var(--zk-codeeditor-token-string, #ce9178)' },
	{ tag: [tags.comment, tags.lineComment, tags.blockComment], color: 'var(--zk-codeeditor-token-comment, #6a9955)', fontStyle: 'italic' },
	{ tag: [tags.number, tags.bool, tags.null, tags.atom], color: 'var(--zk-codeeditor-token-number, #b5cea8)' },
	{ tag: [tags.function(tags.variableName), tags.function(tags.propertyName)], color: 'var(--zk-codeeditor-token-function, #dcdcaa)' },
	{ tag: [tags.typeName, tags.className, tags.namespace], color: 'var(--zk-codeeditor-token-type, #4ec9b0)' },
	{ tag: [tags.variableName, tags.propertyName], color: 'var(--zk-codeeditor-token-variable, #9cdcfe)' },
	{ tag: tags.tagName, color: 'var(--zk-codeeditor-token-tag, #569cd6)' },
	{ tag: tags.attributeName, color: 'var(--zk-codeeditor-token-attribute, #9cdcfe)' },
	{ tag: [tags.meta, tags.regexp, tags.escape], color: 'var(--zk-codeeditor-token-meta, #d16969)' },
]);

// Chrome 122 has no light-dark(), and its light scheme must keep the light color.
function lightDark(light: string, dark: string): string {
	return CSS.supports('color', 'light-dark(#000, #fff)') ? `light-dark(${light}, ${dark})` : light;
}

// Light colors from @codemirror/language 6.12.4's defaultHighlightStyle, MIT,
// Copyright (C) 2018-2021 by Marijn Haverbeke <marijn@haverbeke.berlin> and others.
const lightHighlightStyle = HighlightStyle.define([
	{ tag: tags.meta, color: lightDark('#404740', 'var(--zk-codeeditor-token-meta, #d16969)') },
	{ tag: tags.link, textDecoration: 'underline' },
	{ tag: tags.heading, textDecoration: 'underline', fontWeight: 'bold' },
	{ tag: tags.emphasis, fontStyle: 'italic' },
	{ tag: tags.strong, fontWeight: 'bold' },
	{ tag: tags.strikethrough, textDecoration: 'line-through' },
	{ tag: tags.keyword, color: lightDark('#708', 'var(--zk-codeeditor-token-keyword, #569cd6)') },
	{ tag: [tags.atom, tags.bool, tags.url, tags.contentSeparator, tags.labelName], color: lightDark('#219', 'var(--zk-codeeditor-token-number, #b5cea8)') },
	{ tag: [tags.literal, tags.inserted], color: lightDark('#164', 'var(--zk-codeeditor-token-number, #b5cea8)') },
	{ tag: [tags.string, tags.deleted], color: lightDark('#a11', 'var(--zk-codeeditor-token-string, #ce9178)') },
	{ tag: [tags.regexp, tags.escape, tags.special(tags.string)], color: lightDark('#e40', 'var(--zk-codeeditor-token-meta, #d16969)') },
	{ tag: tags.definition(tags.variableName), color: lightDark('#00f', 'var(--zk-codeeditor-token-variable, #9cdcfe)') },
	{ tag: tags.local(tags.variableName), color: lightDark('#30a', 'var(--zk-codeeditor-token-variable, #9cdcfe)') },
	{ tag: [tags.typeName, tags.namespace], color: lightDark('#085', 'var(--zk-codeeditor-token-type, #4ec9b0)') },
	{ tag: tags.className, color: lightDark('#167', 'var(--zk-codeeditor-token-type, #4ec9b0)') },
	{ tag: [tags.special(tags.variableName), tags.macroName], color: lightDark('#256', 'var(--zk-codeeditor-token-variable, #9cdcfe)') },
	{ tag: tags.definition(tags.propertyName), color: lightDark('#00c', 'var(--zk-codeeditor-token-variable, #9cdcfe)') },
	{ tag: tags.comment, color: lightDark('#940', 'var(--zk-codeeditor-token-comment, #6a9955)') },
	{ tag: tags.invalid, color: '#f00' },
]);

/**
 * A code editor that loads and edits source code with syntax highlighting,
 * the client half of the server-side `org.zkoss.zul.Codeeditor` component.
 *
 * The Community Edition build wraps a self-assembled CodeMirror 6 editor
 * (line numbers, history, syntax highlighting, editable toggle) and reports
 * edits to the server as `onChanging` (while typing) and `onChange` (on blur).
 * The grammars for all supported languages are bundled into this package, so
 * only pages that actually use `<codeeditor>` pay for the editor weight.
 *
 * @author peakerlee
 * @since 11.0.0
 */
@zk.WrapClass('zul.code.Codeeditor')
export class Codeeditor extends zul.Widget {
	/** @internal */
	_value = '';
	/** @internal */
	_language = 'plain';
	/** @internal */
	_readonly = false;
	/** @internal */
	_disabled = false;
	/** @internal */
	_lineNumbers = true;
	/** @internal defaults to `'light'`; only `'dark'` renders the dark surface. */
	_colorScheme = 'light';
	/** @internal */
	_cm?: EditorView;
	/** @internal value last synchronized with the server (initial, after a commit, or after a programmatic set); the onChange/blur commit baseline. */
	_committed = '';
	/** @internal true while `_setDoc` pushes a server/programmatic value, so the doc-change listener does not echo it back to the server as `onChanging`. */
	_settingDoc = false;
	/** @internal page CSP nonce, captured once in `bind_` before the bootstrap scripts are pruned, then reused across rerenders. */
	_nonce?: string;
	/** @internal */
	_langComp = new Compartment();
	/** @internal */
	_roComp = new Compartment();
	/** @internal */
	_lnComp = new Compartment();
	/** @internal */
	_themeComp = new Compartment();
	/** @internal */
	_tabSizeComp = new Compartment();
	/** @internal */
	_tabSize = 4;

	/**
	 * Returns the editor content.
	 * @returns the source code; the live editor's text is kept here while the user types
	 * (CRLF and CR are normalized to LF once mounted).
	 * @defaultValue `""`
	 * @see {@link setValue}
	 */
	getValue(): string {
		return this._value;
	}

	/**
	 * Sets the editor content.
	 *
	 * A `null` or `undefined` value is treated as an empty string. It is pushed to the
	 * live editor, if mounted, without echoing it back as `onChanging`.
	 * @param value - the source code.
	 * @param opts - pass `{force: true}` to push the value even when unchanged.
	 * @see {@link getValue}
	 */
	setValue(value: string, opts?: Record<string, boolean>): this {
		const o = this._value;
		this._value = value ?? '';
		if (this._cm && (o !== this._value || opts?.force))
			this._setDoc(this._value);
		return this;
	}

	/**
	 * Returns the syntax-highlight language.
	 * @returns the language token
	 * @defaultValue `"plain"`
	 * @see {@link setLanguage}
	 */
	getLanguage(): string {
		return this._language;
	}

	/**
	 * Sets the syntax-highlight language and reconfigures the live editor.
	 * @param language - one of `plain`, `html`, `xml`, `java`, `javascript`, `css`,
	 * `json`, `sql` and `markdown`; an empty value means `plain`. The server rejects an
	 * unknown token with `WrongValueException`; the client does not validate and shows
	 * no highlighting for it.
	 * @param opts - pass `{force: true}` to reconfigure even when unchanged.
	 * @see {@link getLanguage}
	 */
	setLanguage(language: string, opts?: Record<string, boolean>): this {
		const o = this._language;
		this._language = language || 'plain';
		if (this._cm && (o !== this._language || opts?.force))
			this._cm.dispatch({ effects: this._langComp.reconfigure(this._langExtension()) });
		return this;
	}

	/**
	 * Returns whether the editor is read-only.
	 * @returns `true` if editing is forbidden
	 * @defaultValue `false`
	 * @see {@link setReadonly}
	 */
	isReadonly(): boolean {
		return this._readonly;
	}

	/**
	 * Sets whether the editor is read-only and reconfigures the live editor.
	 * @param readonly - whether to forbid editing.
	 * @param opts - pass `{force: true}` to reconfigure even when unchanged.
	 * @see {@link isReadonly}
	 */
	setReadonly(readonly: boolean, opts?: Record<string, boolean>): this {
		const o = this._readonly;
		this._readonly = readonly;
		if (this._cm && (o !== readonly || opts?.force))
			this._applyEditable();
		return this;
	}

	/**
	 * Returns whether the editor is disabled.
	 * @returns `true` if it is disabled
	 * @defaultValue `false`
	 * @see {@link setDisabled}
	 */
	isDisabled(): boolean {
		return this._disabled;
	}

	/**
	 * Sets whether the editor is disabled: not editable, not focusable, dimmed.
	 * @param disabled - whether to disable the editor.
	 * @param opts - pass `{force: true}` to reconfigure even when unchanged.
	 * @see {@link isDisabled}
	 */
	setDisabled(disabled: boolean, opts?: Record<string, boolean>): this {
		const o = this._disabled;
		this._disabled = disabled;
		if (this._cm && (o !== disabled || opts?.force)) {
			this._applyEditable();
			this._applyDisabledClass();
		}
		return this;
	}

	/** @internal reconfigures the live editor's editable/read-only state from `_readonly || _disabled`. */
	_applyEditable(): void {
		this._cm!.dispatch({ effects: this._roComp.reconfigure(this._editableExtension()) });
	}

	/**
	 * Returns whether the gutter line numbers are shown.
	 * @returns `true` if the line numbers are shown
	 * @defaultValue `true`
	 * @see {@link setLineNumbers}
	 */
	isLineNumbers(): boolean {
		return this._lineNumbers;
	}

	/**
	 * Sets whether the gutter line numbers are shown and reconfigures the editor.
	 * @param lineNumbers - whether to show the line-number gutter.
	 * @param opts - pass `{force: true}` to reconfigure even when unchanged.
	 * @see {@link isLineNumbers}
	 */
	setLineNumbers(lineNumbers: boolean, opts?: Record<string, boolean>): this {
		const o = this._lineNumbers;
		this._lineNumbers = lineNumbers;
		if (this._cm && (o !== lineNumbers || opts?.force))
			this._cm.dispatch({ effects: this._lnComp.reconfigure(this._lineNumbersExtension()) });
		return this;
	}

	/**
	 * Returns the number of columns a tab character is rendered as.
	 * @returns the column count
	 * @defaultValue `4`
	 * @see {@link setTabSize}
	 */
	getTabSize(): number {
		return this._tabSize;
	}

	/**
	 * Sets how many columns a tab character is rendered as and reconfigures the editor.
	 * @param tabSize - a positive column count; the indent character itself stays a tab.
	 * The server throws `WrongValueException` for a value less than 1; the client does
	 * not validate it.
	 * @param opts - pass `{force: true}` to reconfigure even when unchanged.
	 * @see {@link getTabSize}
	 */
	setTabSize(tabSize: number, opts?: Record<string, boolean>): this {
		const o = this._tabSize;
		this._tabSize = tabSize;
		if (this._cm && (o !== tabSize || opts?.force))
			this._cm.dispatch({ effects: this._tabSizeComp.reconfigure(this._tabSizeExtension()) });
		return this;
	}

	/**
	 * Returns the editor color scheme.
	 * @returns `light` or `dark`
	 * @defaultValue `"light"`
	 * @see {@link setColorScheme}
	 */
	getColorScheme(): string {
		return this._colorScheme;
	}

	/**
	 * Sets the editor color scheme. The default `light` editor takes the page's surface
	 * and follows its color scheme, so it renders dark on a page in Marble's dark color
	 * scheme; `dark` renders the dark editor whatever the page's color scheme.
	 * @param colorScheme - `light` (the default) or `dark`; the client treats any value
	 * other than `dark` as `light`, while the server rejects it.
	 * @param opts - pass `{force: true}` to reconfigure even when unchanged.
	 * @see {@link getColorScheme}
	 */
	setColorScheme(colorScheme: string, opts?: Record<string, boolean>): this {
		const o = this._colorScheme;
		this._colorScheme = colorScheme;
		if (this._cm && (o !== colorScheme || opts?.force)) {
			this._cm.dispatch({ effects: this._themeComp.reconfigure(this._themeExtension()) });
			this._applyDarkClass();
		}
		return this;
	}

	/**
	 * Binds the widget; the CodeMirror editor is created after the page is mounted.
	 * @see {@link zk.Widget.bind_}
	 */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		// Read once and keep it: the page nonce is constant, and the bootstrap
		// scripts (where it is read from) are pruned during afterMount, so a later
		// rerender's bind_ can no longer find it — reuse the first good read.
		if (this._nonce === undefined)
			this._nonce = this._cspNonce();
		zk.afterMount(() => this._mount()); // CM needs a stable DOM node
	}

	/**
	 * Unbinds the widget; it also destroys the CodeMirror editor.
	 * @see {@link zk.Widget.unbind_}
	 */
	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		if (this._cm) {
			// null _cm BEFORE destroy: CM's destroy() blurs a focused contentDOM,
			// firing a synchronous focusout — the handler's `if (!this._cm)` guard
			// must already see undefined so it doesn't commit/fire onBlur mid-unbind.
			const cm = this._cm;
			this._cm = undefined;
			cm.destroy();
		}
		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Focuses the editor.
	 * @param timeout - the delay, in milliseconds, before focusing
	 * @returns `true` if the editor is focused; `false` if it is disabled or not mounted
	 * yet.
	 */
	override focus_(timeout?: number): boolean {
		// disabled editors are not focusable; CM mounts async so _cm may be absent
		if (this._disabled || !this._cm)
			return false;
		zk(this._cm.contentDOM).focus(timeout);
		return true;
	}

	/** @internal builds the fixed CE editor set; EE layers more via `_extraExtensions`. */
	_baseExtensions(): Extension[] {
		return [
			history(),
			indentUnit.of('\t'), // indent unit = a tab character (used by Ctrl-]/Ctrl-[)
			keymap.of([...defaultKeymap, ...historyKeymap]),
			EditorView.updateListener.of((u) => {
				if (u.docChanged)
					this._onDocChanged(u.state.doc.toString());
			}),
			this._lnComp.of(this._lineNumbersExtension()),
			this._roComp.of(this._editableExtension()),
			this._langComp.of(this._langExtension()),
			this._themeComp.of(this._themeExtension()),
			this._tabSizeComp.of(this._tabSizeExtension()),
			...this._extraExtensions(),
		];
	}

	/**
	 * @internal Sanctioned extension point for CodeMirror extensions contributed
	 * by subclasses (e.g. a markdown editor's bold/italic keymap) and by the EE
	 * build (autocomplete/lint/fold/…). CE itself contributes none.
	 *
	 * Contract: an override MUST chain — `return super._extraExtensions().concat(...)` —
	 * and never replace without calling super, so that a subclass's extensions and
	 * the EE augmentation compose instead of shadowing one another.
	 */
	_extraExtensions(): Extension[] {
		return [];
	}

	/** @internal */
	_mount(): void {
		if (this._cm || !this.desktop)
			return;
		const cave = this.$n('cave');
		if (!cave)
			return;
		const exts = this._baseExtensions();
		if (this._nonce)
			exts.push(EditorView.cspNonce.of(this._nonce)); // CSP strict-dynamic: tag CM's injected <style>
		// forward an app-supplied accessible name (ca:aria-label / ca:aria-labelledby on
		// the root) onto CM's editable textbox, where screen readers actually need it.
		const root = this.$n(),
			aria: Record<string, string> = {},
			label = root?.getAttribute('aria-label'),
			labelledby = root?.getAttribute('aria-labelledby');
		if (label) aria['aria-label'] = label;
		if (labelledby) aria['aria-labelledby'] = labelledby;
		if (label || labelledby) exts.push(EditorView.contentAttributes.of(aria));
		this._cm = new EditorView({
			state: EditorState.create({ doc: this._value, extensions: exts }),
			parent: cave,
		});
		// CodeMirror normalizes line endings (CRLF/CR → LF) in its doc. Baseline
		// _committed/_value from the actual doc, not the raw server string, so a
		// CRLF value doesn't look "changed" on the first blur and fire a spurious
		// onChange that rewrites the server value to LF.
		this._committed = this._value = this._cm.state.doc.toString();
		this._applyDarkClass();
		this._applyDisabledClass();
		const dom = this._cm.contentDOM;
		// CM6 has no native blur-commit: commit onChange when the editor loses focus.
		// Compare against _committed, not _value — _value tracks every onChanging
		// keystroke, so guarding on it would suppress the commit entirely.
		dom.addEventListener('focusout', () => {
			if (!this._cm)
				return; // editor was destroyed (detach/unbind) while focused
			const v = this._cm.state.doc.toString();
			if (v !== this._committed) {
				this._committed = this._value = v;
				this.fire('onChange', { value: v });
			}
			this.fire('onBlur');
		});
		dom.addEventListener('focusin', () => this.fire('onFocus'));
		this._onMounted();
	}

	/**
	 * @internal Called at the end of `_mount`, only after the CodeMirror instance
	 * has been created and bound. Subclasses override this — not `_mount` — to wire
	 * post-mount behavior (a toolbar, an initial preview, …) without having to guard
	 * against `_mount`'s early returns.
	 */
	_onMounted(): void {
		// no-op in CE; a sanctioned post-mount extension point for subclasses.
	}

	/** @internal pushes a new document into the live editor, replacing its content. */
	_setDoc(value: string): void {
		const cm = this._cm!,
			cur = cm.state.doc.toString();
		if (cur !== value) {
			this._settingDoc = true; // this is a server/programmatic write, not a user edit
			try {
				cm.dispatch({ changes: { from: 0, to: cur.length, insert: value } });
			} finally {
				this._settingDoc = false;
			}
		}
		this._committed = value; // a programmatic set is authoritative — no blur commit needed
	}

	/** @internal high-frequency keystroke notification; AU queue may drop stale ones. */
	_onDocChanged(value: string): void {
		this._value = value;
		// A server/programmatic `_setDoc` also fires CodeMirror's doc-change listener;
		// never echo that back as if the user typed it. And, like InputWidget, only
		// notify the server when something listens (the binder saves on onChange).
		if (this._settingDoc || !this.isListen('onChanging'))
			return;
		this.fire('onChanging', { value: value }, { ignorable: true, rtags: { onChanging: 1 } });
	}

	/** @internal */
	_langExtension(): Extension {
		switch (this._language) {
            case 'xml': return xml();
            case 'java': return java();
            case 'javascript': return javascript();
            case 'css': return css();
            case 'json': return json();
            case 'html': return html();
            case 'sql': return sql();
            case 'markdown': return markdown();
            default: return []; // plain
		}
	}

	/** @internal editing is blocked when either read-only or disabled. */
	_editableExtension(): Extension {
		const locked = this._readonly || this._disabled;
		return [EditorView.editable.of(!locked), EditorState.readOnly.of(locked)];
	}

	/** @internal */
	_lineNumbersExtension(): Extension {
		return this._lineNumbers ? lineNumbers() : [];
	}

	/** @internal renders a tab character as `_tabSize` columns wide. */
	_tabSizeExtension(): Extension {
		return EditorState.tabSize.of(this._tabSize);
	}

	/** @internal whether the editor uses its dark surface: only when `colorScheme="dark"` is explicitly set. */
	_isDark(): boolean {
		return this._colorScheme === 'dark';
	}

	/**
	 * @internal Selects the syntax-highlight palette for the current surface, and
	 * in dark mode also tells CodeMirror it is dark so its built-in extensions
	 * (selection, matching-bracket…) pick their dark variants. `theme` here is
	 * CodeMirror's own `EditorView.theme`, not ZK's page theme; it lives in a
	 * compartment so a live `setColorScheme` recolors tokens, not just the
	 * chrome. The surface chrome (background/gutter/cursor) stays in the
	 * component LESS (`.z-codeeditor-dark`); only the token palette is chosen here.
	 */
	_themeExtension(): Extension {
		return this._isDark()
			? [EditorView.theme({}, { dark: true }), syntaxHighlighting(darkHighlightStyle)]
			: syntaxHighlighting(lightHighlightStyle);
	}

	/** @internal toggles the `z-codeeditor-dark` modifier so the LESS surface rules apply. */
	_applyDarkClass(): void {
		this._toggleClass('dark', this._isDark());
	}

	/** @internal toggles a `z-codeeditor-<name>` modifier class on the root, when bound. */
	_toggleClass(name: string, on: boolean): void {
		this.$n()?.classList.toggle(this.$s(name), on);
	}

	/** @internal disabled: dim + drop out of the keyboard tab order (Tab skips); readonly stays focusable. */
	_applyDisabledClass(): void {
		this._toggleClass('disabled', this._disabled);
		if (this._cm)
			this._cm.contentDOM.tabIndex = this._disabled ? -1 : 0;
	}

	/** @internal reads the page nonce from a still-present nonced node for CM's StyleModule. */
	_cspNonce(): string | undefined {
		const n = document.querySelector('script[nonce]') ?? document.querySelector('style[nonce]');
		return (n as unknown as { nonce?: string })?.nonce || undefined;
	}
}
