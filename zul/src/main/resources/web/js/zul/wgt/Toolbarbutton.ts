/* Toolbarbutton.ts

	Purpose:

	Description:

	History:
		Sat Dec 22 12:58:43	 2008, Created by Flyworld

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
function _initUpld(wgt: zul.wgt.Toolbarbutton): void {
	zWatch.listen({ onSize: wgt });
	const v = wgt._upload;
	if (v)
		wgt._uplder = new zul.Upload(wgt, undefined, v);
}

function _cleanUpld(wgt: zul.wgt.Toolbarbutton): void {
	const v = wgt._uplder;
	if (v) {
		zWatch.unlisten({ onSize: wgt });
		wgt._uplder = undefined;
		v.destroy();
	}
}

/**
 * A toolbar button.
 *
 * Non-xul extension: Toolbarbutton supports {@link getHref}. If {@link getHref}
 * is not null, the browser jumps to it when the user clicks the button.
 *
 * @defaultValue {@link getZclass}: z-toolbarbutton.
 */
@zk.WrapClass('zul.wgt.Toolbarbutton')
export class Toolbarbutton extends zul.LabelImageWidget implements zul.LabelImageWidgetWithAutodisable {
	/** @internal */
	_adbs?: boolean;
	/** @internal */
	_adbsBlurOff?: boolean;
	/** @internal */
	_disabled?: boolean;
	/** @internal */
	_autodisable?: string;

	/** @internal */
	_orient = 'horizontal';
	/** @internal */
	_dir = 'normal';
	/** @internal */
	_mode = 'default';
	/** @internal */
	_checked = false;
	/** @internal */
	override _tabindex = 0;
	/** @internal */
	_type?: string;
	/** @internal */
	_href?: string;
	/** @internal */
	_target?: string;
	/** @internal */
	_upload?: string;

	/**
	 * Returns the mode.
	 * @returns the mode, either `"default"` or `"toggle"`
	 * @defaultValue `"default"`.
	 */
	getMode(): string | undefined {
		return this._mode;
	}

	/**
	 * Sets the mode: `default` or `toggle`, in which a click toggles
	 * {@link isChecked} and sends `onCheck`. The button is rerendered.
	 * @param mode - either `"default"` or `"toggle"`
	 * @param opts - set `force` to `true` to rerender even if the value is unchanged
	 * @returns this widget
	 * @see getMode
	 */
	setMode(mode: string, opts?: Record<string, boolean>): this {
		const o = this._mode;
		this._mode = mode;

		if (o !== mode || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns whether it is checked. (Note: It's only available in toggle mode.)
	 * @returns whether it is checked
	 * @defaultValue `false`.
	 */
	isChecked(): boolean {
		return this._checked;
	}

	/**
	 * Sets whether it is checked. (Note: It's only available in toggle mode.)
	 * @param checked - whether it is checked
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see isChecked
	 */
	setChecked(checked: boolean, opts?: Record<string, boolean>): this {
		const o = this._checked;
		this._checked = checked;

		if (o !== checked || opts?.force) {
			if (this.desktop && this._mode == 'toggle')
				jq(this.$n_())[checked ? 'addClass' : 'removeClass'](this.$s('checked'));
		}

		return this;
	}

	/**
	 * Returns whether it is disabled.
	 * @returns whether it is disabled
	 * @defaultValue `false`.
	 */
	isDisabled(): boolean {
		return !!this._disabled;
	}

	/**
	 * Sets whether it is disabled.
	 *
	 * The `disabled` attribute is updated at once (after a short delay for a `submit`
	 * type), and the upload is closed or reopened accordingly.
	 * @param disabled - whether to disable the button
	 * @param opts - `force` updates the DOM even if the value is unchanged; `adbs` is
	 * passed by the autodisable mechanism ({@link zul.wgt.ADBS}), so that it does not
	 * re-enable a button that the application disabled meanwhile
	 * @returns this widget
	 * @see isDisabled
	 */
	setDisabled(disabled: boolean, opts?: Record<string, boolean>): this {
		const o = this._disabled;

		// eslint-disable-next-line zk/preferStrictBooleanType
		let value: boolean | undefined = disabled;

		//B60-ZK-1176
		// Autodisable should not re-enable when setDisabled(true) is called during onClick
		if (opts?.adbs)
			// called from zul.wgt.ADBS.autodisable
			this._adbs = true;
		else if (!opts || opts.adbs === undefined)
			// called somewhere else (including server-side)
			this._adbs = false;
		if (!value) {
			if (this._adbs)
				// autodisable is still active, enable allowed
				this._adbs = false;
			else if (opts && opts.adbs === false)
				// ignore re-enable by autodisable mechanism
				value = this._disabled;
		}

		this._disabled = value;

		if (o !== value || opts?.force) {
			const doDisable = (): void => {
				if (this.desktop) {
					jq(this.$n_()).attr('disabled', value ? 'disabled' : null); // use jQuery's attr() instead of dom.disabled for non-button element. Bug ZK-2146
					if (!value && this._adbsBlurOff) zul.wgt.ADBS._listenBlur(this);
					if (this._upload) {
						if (value)
							_cleanUpld(this);
						else
							_initUpld(this);
					}
				}
			};

			if (this._type == 'submit')
				setTimeout(doDisable, 50);
			else
				doDisable();
		}

		return this;
	}

	/**
	 * Returns the href that the browser shall jump to, if an user clicks
	 * this button.
	 *
	 * If it is not set, the button has no function unless you
	 * specify the onClick event listener.
	 * @returns the href, or `undefined` if it is not set
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getHref(): string | undefined {
		return this._href;
	}

	/**
	 * Sets the href.
	 * @param href - the URL to jump to when the button is clicked
	 * @returns this widget
	 * @see getHref
	 */
	setHref(href: string): this {
		this._href = href;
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
	 * @returns this widget
	 * @see getTarget
	 */
	setTarget(target: string): this {
		this._target = target;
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
	 * Sets the direction to lay out the label with the image. The content of the
	 * button is redrawn at once.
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
			this.updateDomContent_();
		}

		return this;
	}

	/**
	 * Returns the orientation of the image and the label.
	 * @returns the orient, either `"horizontal"` or `"vertical"` (image above or below
	 * the label)
	 * @defaultValue `"horizontal"`.
	 */
	getOrient(): string {
		return this._orient;
	}

	/**
	 * Sets the orientation of the image and the label. The content of the button is
	 * redrawn at once.
	 * @param orient - either `"horizontal"` or `"vertical"`
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getOrient
	 */
	setOrient(orient: string, opts?: Record<string, boolean>): this {
		const o = this._orient;
		this._orient = orient;

		if (o !== orient || opts?.force) {
			this.updateDomContent_();
		}

		return this;
	}

	/**
	 * Returns a list of component IDs that shall be disabled when the user
	 * clicks this button.
	 *
	 * To represent the button itself, the developer can specify `self`.
	 * For example, `self,cancel` on the button `ok` is the same as `ok,cancel`:
	 * it disables both the ok and cancel buttons when an user clicks it.
	 *
	 * The button being disabled will be enabled automatically
	 * once the client receives a response from the server.
	 * In other words, the server doesn't notice if a button is disabled
	 * with this method.
	 *
	 * However, if you prefer to enable them later manually, you can
	 * prefix with '+'.
	 * @example
	 * Disable the button itself and `cancel`, and enable them manually later.
	 * ```ts
	 * button.setId('ok');
	 * button.setAutodisable('+self,+cancel');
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
	 * clicks this button.
	 * @param autodisable - the IDs separated by comma; see {@link getAutodisable}
	 * @returns this widget
	 * @see getAutodisable
	 */
	setAutodisable(autodisable: string): this {
		this._autodisable = autodisable;
		return this;
	}

	/**
	 * Returns the upload setting of this button.
	 * @returns non-null if this button is used for file upload, or `undefined`
	 * otherwise. Refer to {@link setUpload} for more details.
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getUpload(): string | undefined {
		return this._upload;
	}

	/**
	 * Sets the JavaScript class at the client to handle the upload if this
	 * button is used for file upload.
	 *
	 * If you want to customize the handling of the file upload at
	 * the client, you can specify a JavaScript class, such as `foo.Upload`.
	 *
	 * Other options for the upload can be specified after the class, separated by
	 * comma:
	 * - `maxsize`: the maximal allowed upload size of the component, in kilobytes, or
	 *   a negative value if no limit
	 * - `native`: treating the uploaded file(s) as binary, i.e., not to convert it to
	 *   image, audio or text files
	 * @example
	 * Declare a button for file upload.
	 * ```ts
	 * button.setLabel('Upload');
	 * button.setUpload('true');
	 * ```
	 * @example
	 * Declare the options of the upload.
	 * ```ts
	 * button.setUpload('true,maxsize=-1,native');
	 * ```
	 * @param upload - a JavaScript class to handle the file upload
	 * at the client, or "true" if the default class is used,
	 * or null or "false" to disable the file upload (and then
	 * this button behaves like a normal button)
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getUpload
	 */
	setUpload(upload: string, opts?: Record<string, boolean>): this {
		const o = this._upload;
		this._upload = upload;

		if (o !== upload || opts?.force) {
			var n = this.$n();
			if (n) {
				_cleanUpld(this);
				if (upload && upload != 'false' && !this._disabled)
					_initUpld(this);
			}
		}

		return this;
	}

	/**
	 * Returns the node holding the label (the `cnt` sub-element).
	 * @returns the element, or `undefined` if it is not rendered
	 */
	override getTextNode(): HTMLElement | undefined {
		return this.$n('cnt');
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		if (!this._disabled) {
			var n = this.$n_();
			this.domListen_(n, 'onFocus', 'doFocus_')
				.domListen_(n, 'onBlur', 'doBlur_');
		}
		if (!this._disabled && this._upload) _initUpld(this);
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		_cleanUpld(this);
		var n = this.$n_();
		this.domUnlisten_(n, 'onFocus', 'doFocus_')
			.domUnlisten_(n, 'onBlur', 'doBlur_');

		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Returns the HTML inside the button: the encoded label and the image/icon,
	 * ordered by {@link getDir}.
	 * @protected
	 */
	override domContent_(): string {
		let labelHTML = zUtl.encodeXML(this.getLabel()), imgHTML = this.domImage_(),
			iconSclassHTML = this.domIcon_();
		if (!imgHTML && !iconSclassHTML)
			return labelHTML;

		if (!imgHTML) imgHTML = iconSclassHTML;
		else imgHTML += (iconSclassHTML ? ' ' + iconSclassHTML : '');
		// B50-ZK-640: toolbarbutton with no label will display larger width blur box
		const spaceHTML = labelHTML ? 'vertical' == this.getOrient() ? '<br/>' : '&nbsp;' : '';
		return this.getDir() == 'reverse' ? labelHTML + spaceHTML + imgHTML : imgHTML + spaceHTML + labelHTML;
	}

	/**
	 * Adds the `checked` style class in the toggle mode if it is checked.
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		var sclsHTML = super.domClass_(no),
			zclsHTML = this.getZclass(),
			nozcls = (!no || !no.zclass);

		if (this._mode == 'toggle' && this._checked && nozcls && zclsHTML) {
			sclsHTML += ' ' + this.$s('checked');
		}

		return sclsHTML;
	}

	/**
	 * Appends `disabled` if it is disabled.
	 * @protected
	 */
	override domAttrs_(no?: zk.DomAttrsOptions): string {
		var attrHTML = super.domAttrs_(no);
		if (this._disabled)
			attrHTML += ' disabled="disabled"';
		return attrHTML;
	}

	/**
	 * Re-synchronizes the position of the upload overlay; it is called when the size
	 * changes.
	 */
	override onSize(): void {
		if (this._uplder)
			this._uplder.sync();
	}

	/**
	 * Does nothing if disabled. Otherwise fires `onClick` (client listeners first, then
	 * to the server if it listens), then applies {@link getAutodisable} or opens the
	 * upload dialog. Unless a listener stopped the event, it follows {@link getHref},
	 * lets the base class open the `popup`, and in the toggle mode toggles
	 * {@link isChecked} and sends `onCheck`.
	 * @protected
	 */
	override doClick_(evt: zk.Event<zk.EventMetaData>, popupOnly?: boolean): void {
		if (!this._disabled) {
			this.fireX(evt);
			if (!this._upload)
				zul.wgt.ADBS.autodisable(this);
			else
				this._uplder!.openFileDialog();

			if (!evt.stopped) {
				var href = this._href,
					isMailTo = href ? href.toLowerCase().startsWith('mailto:') : false;

				if (href) {
					// ZK-2506: use iframe to open a 'mailto' href
					if (isMailTo) {
						jq('#mailtoFrame').remove(); // of a click less than 100 ms ago: only one at a time
						var ifrm = jq.newFrame('mailtoFrame', href, undefined);
						if (zk.chrome) // ZK-3646: Chrome needs the frame to exist a little longer
							setTimeout(() => { jq(ifrm).remove(); }, 100);
						else
							jq(ifrm).remove();
					} else {
						zUtl.go(href, { target: this._target || (evt.data!.ctrlKey ? '_blank' : '') });
					}
				}

				super.doClick_(evt, true);

				if (this._mode == 'toggle') {
					this.setChecked(!this.isChecked());
					this.fire('onCheck', this.isChecked());
				}
			}
		}
	}

	override focus_(timeout: number): boolean {
		if (this._tabindex != undefined || this._href || this._upload) {
			const n = this.$n_();
			zk.afterAnimate(() => {
				try {
					n.focus();
					zk.currentFocus = this;
					zjq.fixInput(n);
				} catch (e) {
					zk.debugLog((e as Error).message || e as string);
				}
			}, timeout);
			return true;
		}
		return false;
	}
}