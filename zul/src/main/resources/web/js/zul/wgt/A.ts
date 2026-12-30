/* A.ts

	Purpose:

	Description:

	History:
		Thu Aug  6 14:31:48     2009, Created by jumperchen

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/** The basic widgets, such as button and div.
 */
/**
 * The same as HTML A tag.
 *
 * Initially, without {@link getHref} the anchor renders `href="javascript:;"` and
 * acts only through its `onClick` listener.
 * @defaultValue {@link getZclass}: z-a.
 */
@zk.WrapClass('zul.wgt.A')
export class A extends zul.LabelImageWidget<HTMLAnchorElement> implements zul.LabelImageWidgetWithAutodisable {
	/** @internal */
	_dir = 'normal';
	/** @internal */
	_href?: string;
	/** @internal */
	_target?: string;
	/** @internal */
	_disabled?: boolean;
	/** @internal */
	_adbs?: boolean;
	/** @internal */
	_adbsBlurOff?: boolean;
	/** @internal */
	_autodisable?: string;

	/**
	 * Returns whether it is disabled.
	 *
	 * A disabled anchor does not fire `onClick` or follow its href, but a `mailto:`
	 * href still opens the mail client. An anchor disabled when it is bound does not
	 * listen to focus and blur.
	 * @returns whether it is disabled
	 * @defaultValue `false`.
	 */
	isDisabled(): boolean {
		return !!this._disabled;
	}

	/**
	 * Sets whether it is disabled.
	 *
	 * The `disabled` attribute is updated on the rendered element at once.
	 * @param disabled - whether to disable the anchor
	 * @param opts - `force` updates the DOM even if the value is unchanged;
	 * `adbs` is passed by the autodisable mechanism ({@link zul.wgt.ADBS}), so that
	 * it does not re-enable an anchor that the application disabled meanwhile
	 * @returns this widget
	 * @see isDisabled
	 */
	setDisabled(disabled: boolean, opts?: Record<string, boolean>): this {
		const o = this._disabled;

		// eslint-disable-next-line zk/preferStrictBooleanType
		let value: boolean | undefined = disabled;

		// Refer from Button.js for the following changes
		// B60-ZK-1176
		// Autodisable should not re-enable when setDisabled(true) is called during onClick
		if (opts?.adbs)
			// called from zul.wgt.ADBS.autodisable
			this._adbs = true;
		else if (!opts || opts.adbs === undefined)
			// called somewhere else (including server-side)
			this._adbs = false;
		if (!value) {
			if (this._adbs) {
				// autodisable is still active, allow enabling
				this._adbs = false;
			// eslint-disable-next-line @typescript-eslint/no-unnecessary-boolean-literal-compare
			} else if (opts && opts.adbs === false)
				// ignore re-enable by autodisable mechanism
				value = this._disabled;
		}
		this._disabled = value;

		if (o !== value || opts?.force) {
			var doDisable = (): void => {
					if (this.desktop) {
						jq(this.$n()).attr('disabled', value ? 'disabled' : null); // use jQuery's attr() instead of dom.disabled for non-button element. Bug ZK-2146
						if (!value && this._adbsBlurOff) zul.wgt.ADBS._listenBlur(this);
					}
				};
			doDisable();
		}

		return this;
	}

	/**
	 * Returns the direction to lay out the label with the image.
	 * @returns the direction, either `"normal"` (image before label) or `"reverse"`
	 * @defaultValue `"normal"`.
	 */
	getDir(): string {
		return this._dir;
	}

	/**
	 * Sets the direction to lay out the label with the image.
	 *
	 * The content of the anchor is redrawn at once.
	 * @param dir - either `"normal"` or `"reverse"`
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getDir
	 */
	setDir(dir: string, opts?: Record<string, boolean>): this {
		const o = this._dir;
		this._dir = dir;

		if (o !== dir || opts?.force) {
			var n = this.$n();
			if (n) {
				// eslint-disable-next-line @microsoft/sdl/no-inner-html
				n.innerHTML = DOMPurify.sanitize(this.domContent_());
				jq(n).toggleClass(this.$s('reverse'), dir == 'reverse');
			}
		}

		return this;
	}

	/**
	 * Returns the href that the browser shall jump to, if an user clicks
	 * this anchor.
	 *
	 * If it is not set, the anchor has no function unless you
	 * specify the onClick event listener.
	 * If it is set, the browser follows it when the anchor is clicked.
	 * @returns the href, or `undefined` if it is not set
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getHref(): string | undefined {
		return this._href;
	}

	/**
	 * Sets the href.
	 *
	 * A `null` or empty value renders an empty `href` on the rendered element.
	 * @param href - the URL to jump to
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getHref
	 */
	setHref(href: string, opts?: Record<string, boolean>): this {
		const o = this._href;
		this._href = href;

		if (o !== href || opts?.force) {
			var n = this.$n();
			if (n) n.href = href || '';
		}

		return this;
	}

	/**
	 * Returns the target frame or window.
	 *
	 * Note: it is useful only if href ({@link setHref}) is specified.
	 * @returns the target, or `undefined` if it is not set
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getTarget(): string | undefined {
		return this._target;
	}

	/**
	 * Sets the target frame or window.
	 * @param target - the name of the frame or window to hyperlink
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getTarget
	 */
	setTarget(target: string, opts?: Record<string, boolean>): this {
		const o = this._target;
		this._target = target;

		if (o !== target || opts?.force) {
			var n = this.$n();
			if (n) n.target = target || '';
		}

		return this;
	}

	/**
	 * Returns a list of component IDs that shall be disabled when the user
	 * clicks this anchor.
	 *
	 * To represent the anchor itself, the developer can specify `self`.
	 * For example, `self,cancel` on the anchor `ok` is the same as `ok,cancel`:
	 * it disables both the ok and cancel anchors when an user clicks it.
	 *
	 * The anchor being disabled will be enabled automatically
	 * once the client receives a response from the server.
	 * In other words, the server doesn't notice if a anchor is disabled
	 * with this method.
	 *
	 * However, if you prefer to enable them later manually, you can
	 * prefix with '+'.
	 * @example
	 * Disable the anchor itself and `cancel`, and enable them manually later.
	 * ```ts
	 * anchor.setId('ok');
	 * anchor.setAutodisable('+self,+cancel');
	 * // later, when something happened:
	 * ok.setDisabled(false);
	 * cancel.setDisabled(false);
	 * ```
	 * @returns the list of component IDs, separated by comma, or `undefined` if it is
	 * not set
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getAutodisable(): string | undefined {
		return this._autodisable;
	}

	/**
	 * Sets a list of component IDs that shall be disabled when the user
	 * clicks this anchor.
	 * @param autodisable - the IDs separated by comma; see {@link getAutodisable}
	 * @returns this widget
	 * @see getAutodisable
	 */
	setAutodisable(autodisable: string): this {
		this._autodisable = autodisable;
		return this;
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		if (!this._disabled) {
			var n = this.$n()!;
			this.domListen_(n, 'onFocus', 'doFocus_')
				.domListen_(n, 'onBlur', 'doBlur_');
		}
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		var n = this.$n()!;
		this.domUnlisten_(n, 'onFocus', 'doFocus_')
			.domUnlisten_(n, 'onBlur', 'doBlur_');

		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Returns the HTML inside the anchor: the encoded label and the image/icon, in
	 * the order of {@link getDir}.
	 * @protected
	 */
	override domContent_(): string {
		var label = zUtl.encodeXML(this.getLabel()),
			/*safe*/ img = this.domImage_(),
			/*safe*/ iconSclass = this.domIcon_();
		if (!img && !iconSclass)
			return label;

		if (!img) {
			img = iconSclass;
		} else
			img += `${iconSclass ? ' ' + iconSclass : ''}`;
		return this.getDir() == 'reverse' ? label + img : img + label;
	}

	override domClass_(no?: zk.DomClassOptions): string {
		let /*safe*/ sc = super.domClass_(no);
		if (!no?.zclass && this.getDir() == 'reverse')
			sc += ' ' + this.$s('reverse');
		return sc;
	}

	/**
	 * Appends `target`, `href` (`javascript:;` if none) and `disabled`.
	 * @protected
	 */
	override domAttrs_(no?: zk.DomAttrsOptions): string {
		var /*safe*/ attr = super.domAttrs_(no),
			v: string | undefined;
		if (v = this.getTarget())
			attr += ` target="${zUtl.encodeXMLAttribute(v)}"`;
		if (v = this.getHref())
			attr += ` href="${zUtl.encodeXMLAttribute(v)}"`;
		else
			attr += ' href="javascript:;"';
		if (this._disabled)
			attr += ' disabled="disabled"';
		return attr;
	}

	/**
	 * Handles a click: a disabled anchor stops the event; otherwise it fires
	 * `onClick` (client listeners first, then the server if it listens; a listener
	 * that stops the event ends it) and applies {@link getAutodisable}. The base class
	 * then only opens the `popup` of this widget.
	 * A `mailto:` href is opened through a temporary frame and the event is stopped
	 * from propagating.
	 * @protected
	 */
	override doClick_(evt: zk.Event): void {
		var href = this.getHref();
		// ZK-2506: use iframe to open a 'mailto' href
		if (href && href.toLowerCase().startsWith('mailto:')) {
			var ifrm = jq.newFrame('mailtoFrame', href, undefined);
			if (zk.chrome) // ZK-3646: for chrome, it need to let iframe exist for a longer time.
				setTimeout(() => { jq(ifrm).remove(); }, 100);
			else
				jq(ifrm).remove();
			evt.stop({propagation: true}); // ZK-5785: mailto link doesn't work
		}
		if (this._disabled)
			evt.stop();
		else {
			this.fireX(evt);
			zul.wgt.ADBS.autodisable(this);

			if (!evt.stopped)
				super.doClick_(evt, true);
		}
			// Unlike DOM, we don't propagate to parent (so do not call $supers)
	}
}