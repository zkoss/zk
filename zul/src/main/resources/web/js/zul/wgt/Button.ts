/* Button.ts

	Purpose:

	Description:

	History:
		Sat Nov  8 22:58:16     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/

function _initUpld(wgt: zul.wgt.Button): void {
	var v: string | undefined;
	if (v = wgt._upload)
		wgt._uplder = new zul.Upload(wgt, undefined, v);
}

function _cleanUpld(wgt: zul.wgt.Button): void {
	var v: zul.Upload | undefined;
	if (v = wgt._uplder) {
		wgt._uplder = undefined;
		v.destroy();
	}
}

// a Checkbox (and Radio) listens to blur on its input, not on $n()
function _blurNode(wgt: zul.LabelImageWidgetWithDisable): HTMLElement | undefined {
	return wgt instanceof zul.wgt.Checkbox ? wgt.$n('real') : wgt.$n();
}

/**
 * A button.
 *
 * It may also act as a link ({@link getHref}), a file upload button
 * ({@link getUpload}) and disable itself or others when clicked
 * ({@link getAutodisable}).
 * @defaultValue {@link getZclass}: z-button.
 */
@zk.WrapClass('zul.wgt.Button')
export class Button extends zul.LabelImageWidget<HTMLButtonElement> implements zul.LabelImageWidgetWithAutodisable {
	/** @internal */
	_orient = 'horizontal';
	/** @internal */
	_dir = 'normal';
	/** @internal */
	_type = 'button';
	/** @internal */
	_href?: string;
	/** @internal */
	_target?: string;
	/** @internal */
	_upload?: string;
	/** @internal */
	_delayFocus?: boolean;
	/** @internal */
	_disabled?: boolean;
	/** @internal */
	_adbs?: boolean;
	/** @internal */
	_autodisable?: string;

	/**
	 * Returns the href that the browser shall jump to, if an user clicks
	 * this button.
	 *
	 * If it is not set, the button has no function unless you
	 * specify the onClick event listener.
	 * If it is set, the browser navigates (to {@link getTarget}, or a new window with
	 * the Ctrl key) once the client-side listeners did not stop the event.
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
	 * Returns the button type, the `type` attribute of the HTML button.
	 * @returns the button type
	 * @defaultValue `"button"`.
	 */
	getType(): string {
		return this._type;
	}

	/**
	 * Sets the button type. The content of the button is redrawn at once.
	 * @param type - either `"button"`, `"submit"` or `"reset"`
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getType
	 */
	setType(type: string, opts?: Record<string, boolean>): this {
		const o = this._type;
		this._type = type;

		if (o !== type || opts?.force) {
			this.updateDomContent_();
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
	 * button), and the upload is closed or reopened accordingly.
	 * @param disabled - whether to disable the button
	 * @param opts - `force` updates the DOM even if the value is unchanged; `adbs` is
	 * passed by the autodisable mechanism ({@link zul.wgt.ADBS}), so that it does not
	 * re-enable a button that the application disabled meanwhile
	 * @returns this widget
	 * @see isDisabled
	 */
	setDisabled(disabled: boolean, opts?: Record<string, boolean>): this {
		const oldDisabled = this._disabled,
			value = zul.wgt.ADBS._resolveDisabled(this, disabled, opts);
		this._disabled = value;

		if (oldDisabled !== value || opts?.force) {
			var doDisable = (): void => {
					if (this.desktop) {
						jq(this.$n()).attr('disabled', value ? 'disabled' : null); // use jQuery's attr() instead of dom.disabled for non-button element. Bug ZK-2146
						// B70-ZK-2059: Initialize or clear upload when disabled attribute changes.
						if (this._upload) {
							if (value)
								_cleanUpld(this);
							else
								_initUpld(this);
						}
					}
				};

			// ZK-2042: delay the setting when the button's type is submit
			if (this._type == 'submit')
				setTimeout(doDisable, 50);
			else
				doDisable();
		}

		return this;
	}

	/*     B70-ZK-2031: Use LabelImageWidget's define instead
	 image: function (v) {
	 if (v && this._preloadImage) zUtl.loadImage(v);
	 var n = this.getImageNode();
	 if (n)
	 n.src = v || '';
	 },*/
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
	 * Returns the upload setting of this button.
	 * @returns non-null if this button is used for file upload, or `undefined` otherwise.
	 * Refer to {@link setUpload} for more details.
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
			if (n && !this._disabled) {
				_cleanUpld(this);
				if (upload && upload != 'false') _initUpld(this);
			}
		}

		return this;
	}

	/**
	 * Returns the file(s) that belong to this button.
	 *
	 * It throws if this button is not (or is no longer) an upload button, i.e. no
	 * uploader exists.
	 * @returns the files the user chose, or `undefined` if there is none
	 * @since 10.0.0
	 */
	getFile(): FileList | undefined {
		return this._uplder!.getFile();
	}

	/**
	 * Focuses the button. A disabled button cannot take focus: the focus is deferred
	 * to the next tick and applied only if the button is then enabled, still in the
	 * desktop and still `zk.currentFocus` (and, with `zk.focusBackFix`, not an upload
	 * button); the method returns `false` in that case.
	 * @protected
	 */
	override focus_(timeout?: number): boolean {
		// Bug ZK-1295 and ZK-2935: Disabled buttons cannot regain focus by re-enabling and then setting focus
		const btn = this.$n();
		if (btn && btn.disabled) {
			if (!this._delayFocus) {
				this._delayFocus = true;
				zk.currentFocus = this;
				setTimeout(() => {
					// ZK-4865: do not focus if currentFocus has been changed during delay
					if (this.desktop && !this.isDisabled() && zk.currentFocus == this) {
						if (!zk.focusBackFix || !this._upload) {
							zk(this.$n()).focus(timeout);
						}
					}
					this._delayFocus = undefined;
				}, 0);
			}
			return false;
		}

		// Bug ZK-354: refer to _docMouseDown in mount.js for details
		if (!zk.focusBackFix || !this._upload) {
			zk(btn).focus(timeout);
		}
		return true;
	}

	/**
	 * Returns the HTML inside the button: the encoded label and the image/icon,
	 * ordered by {@link getDir} and separated by a line break if {@link getOrient} is
	 * `vertical`.
	 * @protected
	 */
	override domContent_(): string {
		var label = zUtl.encodeXML(this.getLabel()),
			img = this.getImage(),
			/*safe*/ iconSclass = this.domIcon_();
		if (!img && !iconSclass) return label;

		if (!img) img = iconSclass;
		else
			img = `<img class="${this.$s('image')}" src="${zUtl.encodeXMLAttribute(img)}" alt="" aria-hidden="true" />${iconSclass ? ' ' + iconSclass : ''}`;
		var space = 'vertical' == this.getOrient() ? '<br/>' : ' ';
		return this.getDir() == 'reverse' ?
			label + space + img : img + space + label;
	}

	/**
	 * Re-synchronizes the position of the upload overlay when the button is shown.
	 */
	onShow(): void {
		// ZK-2233: should sync upload position when button showed
		if (this.$n() && !this._disabled && this._uplder) {
			this._uplder.sync();
		}
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);

		var n = this.$n()!;
		this.domListen_(n, 'onFocus', 'doFocus_')
			.domListen_(n, 'onBlur', 'doBlur_');
		zWatch.listen({onShow: this});

		if (!this._disabled && this._upload) _initUpld(this);
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		_cleanUpld(this);

		var n = this.$n()!;
		this.domUnlisten_(n, 'onFocus', 'doFocus_')
			.domUnlisten_(n, 'onBlur', 'doBlur_');
		zWatch.unlisten({onShow: this});

		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Handles a click: a disabled button ignores it. Otherwise it fires `onClick`
	 * (client listeners first, then the server if it listens), then applies
	 * {@link getAutodisable} or opens the upload dialog; unless a listener stopped the
	 * event, it then follows {@link getHref} and opens the `popup`.
	 * @protected
	 */
	override doClick_(evt: zk.Event): void {
		if (!evt.domEvent) // mobile will trigger doClick twice
			return;

		if (!this._disabled) {
			this.fireX(evt);
			if (zul.wgt.Button._openUploadOrHref(this, evt)) {
				super.doClick_(evt, true);
			}
		}
		//Unlike DOM, we don't proprogate to parent (otherwise, onClick
		//will fired)
	}

	/**
	 * The upload and `href` part of a click: applies `autodisable` or opens the upload
	 * dialog, then follows `href` unless the event is stopped.
	 * @returns whether the event is not stopped, so the caller goes on handling it
	 * @internal
	 */
	static _openUploadOrHref(wgt: zul.wgt.Button | zul.wgt.Toolbarbutton, evt: zk.Event): boolean {
		if (!wgt._upload)
			zul.wgt.ADBS.autodisable(wgt);
		else
			wgt._uplder!.openFileDialog();

		if (evt.stopped)
			return false;

		const href = wgt._href;
		if (href) {
			// ZK-2506: use iframe to open a 'mailto' href
			if (href.toLowerCase().startsWith('mailto:')) {
				jq('#mailtoFrame').remove(); // of a click less than 100 ms ago: only one at a time
				const ifrm = jq.newFrame('mailtoFrame', href, undefined);
				if (zk.chrome) // ZK-3646: Chrome needs the frame to exist a little longer
					setTimeout(() => { jq(ifrm).remove(); }, 100);
				else
					jq(ifrm).remove();
			} else {
				zUtl.go(href, {target: wgt._target || ((evt.data as zk.EventMetaData).ctrlKey ? '_blank' : '')});
			}
		}
		return true;
	}

	override setFlexSize_(flexSize: zk.FlexSize): void { //Bug #2870652
		var n = this.$n()!;
		if (flexSize.height !== undefined) {
			if (flexSize.height == 'auto')
				n.style.height = '';
			else if (flexSize.height != '')
				n.style.height = jq.px0(parseInt(flexSize.height as string));
			else
				n.style.height = this._height ? this._height : '';
		}
		if (flexSize.width !== undefined) {
			if (flexSize.width == 'auto')
				n.style.width = '';
			else if (flexSize.width != '')
				n.style.width = jq.px0(parseInt(flexSize.width as string));
			else
				n.style.width = this._width ? this._width : '';
		}
	}

	/**
	 * Returns whether to ignore a click: a disabled button does, unless it was disabled
	 * by autodisable.
	 * @protected
	 */
	override shallIgnoreClick_(_evt: zk.Event): boolean {
		// ZK-5806, if disabled by autodisable, shouldn't ignore click
		return this.isDisabled() ? !this._adbs : false;
	}
}

/**
 * The autodisable helper of {@link zul.wgt.Button} and {@link zul.wgt.A}: it disables
 * the widgets listed by `autodisable` when the user clicks, and re-enables them once
 * the server responds.
 */
@zk.WrapClass('zul.wgt.ADBS')
export class ADBS extends zk.Object {
	/** @internal */
	_ads: zul.LabelImageWidgetWithAutodisable[];
	/**
	 * @param ads - the widgets to re-enable on the next server response
	 */
	constructor(ads: zul.LabelImageWidgetWithAutodisable[]) {
		super();
		this._ads = ads;
	}

	/**
	 * Re-enables the pending widgets; it is called once when the server responds.
	 */
	onResponse(): void {
		for (var ads = this._ads, ad: zul.LabelImageWidgetWithAutodisable | undefined; ad = ads.shift();) {
			// B60-ZK-1176: distinguish from other usages
			ad.setDisabled(false, {adbs: false, skip: true});
		}
		zWatch.unlisten({onResponse: this});
	}

	/** @internal */
	static _listenBlur(ad: zul.LabelImageWidgetWithDisable): void {
		const n = _blurNode(ad);
		ad._adbsBlurOff = false;
		// domListen_ does not de-duplicate, and a redrawn widget listens already
		if (n) ad.domUnlisten_(n, 'onBlur', 'doBlur_').domListen_(n, 'onBlur', 'doBlur_');
	}

	/**
	 * The autodisable step of `setDisabled`: records whether autodisable disabled `wgt`.
	 * @returns the value that `setDisabled` shall store: `wgt._disabled` when a re-enable by
	 * autodisable is ignored, else `disabled`
	 * @internal
	 */
	static _resolveDisabled(wgt: zul.LabelImageWidgetWithDisable,
		disabled: boolean, opts?: Record<string, boolean>): zul.LabelImageWidgetWithDisable['_disabled'] {
		// B60-ZK-1176
		// Autodisable should not re-enable when setDisabled(true) is called during onClick
		if (opts?.adbs)
			// called from zul.wgt.ADBS.autodisable
			wgt._adbs = true;
		else if (!opts || opts.adbs === undefined)
			// called somewhere else (including server-side)
			wgt._adbs = false;
		if (!disabled) {
			if (wgt._adbs)
				// autodisable is still active, allow enabling
				wgt._adbs = false;
			else if (opts && opts.adbs === false)
				// ignore re-enable by autodisable mechanism
				return wgt._disabled;
			if (wgt._adbsBlurOff) ADBS._listenBlur(wgt);
		}
		return disabled;
	}

	/**
	 * Disables the widgets listed by the `autodisable` property of the clicked widget
	 * (`self` stands for the widget itself; a leading `+` keeps the widget disabled
	 * until the application enables it). The others (without `+`) are re-enabled when
	 * the server responds, or after 800 ms if the widget does not listen to `onClick`;
	 * an upload button is re-enabled once its upload finishes. If the clicked widget
	 * does not exist on the server, none of the listed widgets is re-enabled.
	 *
	 * When the clicked widget's own `autodisable` lists it, it does not report blur (no
	 * `doBlur_`, no `onBlur`) until it is enabled again, in every browser, so
	 * `zk.currentFocus` stays on it and a modal window can return the focus to it.
	 * @param wgt - the clicked button or anchor
	 */
	static autodisable(wgt: zul.LabelImageWidgetWithAutodisable): void {
		var ads: string[] | string | undefined = wgt._autodisable,
			aded: zul.LabelImageWidgetWithAutodisable[] | undefined,
			uplder: zul.Upload | undefined;
		if (ads) {
			ads = ads.split(',');
			for (var j = ads.length; j--;) {
				var ad: string | zul.LabelImageWidgetWithAutodisable | undefined = ads[j].trim();
				if (ad) {
					var perm = ad.startsWith('+');
					if (perm)
						ad = ad.substring(1);
					ad = 'self' == ad ? wgt : wgt.$f(ad) as zul.LabelImageWidgetWithAutodisable;
					//B50-3304877: autodisable and Upload
					if (ad == wgt) { //backup uploader before disable
						uplder = wgt._uplder;
						wgt._uplder = undefined;
						wgt._autodisable_self = true;
					}
					if (ad && !ad._disabled) {
						if (ad == wgt) { // ZK-2739, ZK-6421: disabling a focused widget fires a blur that would clear zk.currentFocus
							const n = _blurNode(ad);
							if (n) ad.domUnlisten_(n, 'onBlur', 'doBlur_');
							ad._adbsBlurOff = true; // until it is enabled again
						}
						// B60-ZK-1176: distinguish from other usages
						ad.setDisabled(true, {adbs: true, skip: true});
						if (wgt.inServer) {
							if (perm)
								ad.smartUpdate('disabled', true);
							else if (!aded) aded = [ad];
							else aded.push(ad);
						}
					}
				}
			}
		}
		if (aded) {
			const adbs = new zul.wgt.ADBS(aded);
			if (uplder) {
				uplder._aded = adbs;
				wgt._uplder = uplder;//zul.Upload.sendResult came on it.
			} else if (wgt.isListen('onClick', {asapOnly: true}))
				zWatch.listen({onResponse: adbs});
			else
				setTimeout(() => adbs.onResponse(), 800);
		}
	}
}