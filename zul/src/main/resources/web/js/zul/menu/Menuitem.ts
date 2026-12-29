/* Menuitem.ts

	Purpose:

	Description:

	History:
		Thu Jan 15 09:02:33     2009, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
function _initUpld(wgt: zul.menu.Menuitem): void {
	zWatch.listen({ onShow: wgt });
	var v = wgt._upload;
	if (v)
		wgt._uplder = new zul.Upload(wgt, wgt._getUploadRef(), v);
}

function _cleanUpld(wgt: zul.menu.Menuitem): void {
	var v = wgt._uplder;
	if (v) {
		zWatch.unlisten({ onShow: wgt });
		wgt._uplder = undefined;
		v.destroy();
	}
}

/**
 * A single choice in a {@link Menupopup} element.
 * It acts much like a button but it is rendered on a menu.
 *
 * The corresponding Java class is `org.zkoss.zul.Menuitem`.
 * The default ZCSS class is `z-menuitem`.
 */
@zk.WrapClass('zul.menu.Menuitem')
export class Menuitem extends zul.LabelImageWidget implements zul.LabelImageWidgetWithAutodisable {
	// Parent could be null as asserted in _doMouseEnter
	override parent!: zul.menu.Menupopup | undefined;
	override nextSibling!: zul.menu.Menuitem | undefined;
	override previousSibling!: zul.menu.Menuitem | undefined;
	/** @internal */
	_value = '';
	/** @internal */
	_upload?: string;
	/** @internal */
	_checkmark?: boolean;
	/** @internal */
	_checked?: boolean;
	/** @internal */
	_autocheck?: boolean;
	/** @internal */
	_target?: string;
	/** @internal */
	_topmost = false;
	/** @internal */
	_col?: string;
	/** @internal */
	_href?: string;
	/** @internal */
	_disabled?: boolean;
	/** @internal */
	_adbs?: boolean;
	/** @internal */
	_autodisable?: string;

	/**
	 * Returns whether the check mark shall be displayed in front of each item.
	 * @returns `true` if the check mark is displayed.
	 * @defaultValue `false`
	 * @see {@link setCheckmark}
	 */
	isCheckmark(): boolean {
		return !!this._checkmark;
	}

	/**
	 * Sets whether the check mark shall be displayed in front of each item, and
	 * re-renders the menuitem if it is changed.
	 * @param checkmark - whether to display the check mark
	 * @param opts - `force` to re-render even if the value is unchanged.
	 * @see {@link isCheckmark}
	 */
	setCheckmark(checkmark: boolean, opts?: Record<string, boolean>): this {
		const o = this._checkmark;
		this._checkmark = checkmark;

		if (o !== checkmark || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns whether it is disabled.
	 * @returns `true` if it is disabled.
	 * @defaultValue `false`
	 * @see {@link setDisabled}
	 */
	isDisabled(): boolean {
		return !!this._disabled;
	}

	/**
	 * Sets whether it is disabled, and re-renders the menuitem if it is changed.
	 * @param disabled - whether it is disabled
	 * @param opts - `adbs` is `true` when called by the autodisable mechanism (and
	 * `false` when it re-enables the menuitem, which is ignored unless the menuitem was
	 * disabled by it); `force` to re-render even if the value is unchanged; `skip` to
	 * re-render immediately rather than with the shared rerender timer.
	 * @see {@link isDisabled}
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
			// eslint-disable-next-line @typescript-eslint/no-unnecessary-boolean-literal-compare
			else if (opts && opts.adbs === false)
				// ignore re-enable by autodisable mechanism
				value = this._disabled;
		}
		this._disabled = value;

		if (o !== value || opts?.force) {
			this.rerender(opts?.skip ? -1 : 0); //bind and unbind
		}

		return this;
	}

	/**
	 * Returns the href, the URI to go to when the menuitem is clicked.
	 * @returns the href; `undefined` if not set, in which case the menuitem has no
	 * function unless you specify the `onClick` handler.
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setHref}
	 */
	getHref(): string | undefined {
		return this._href;
	}

	/**
	 * Sets the href, and re-renders the menuitem if it is changed.
	 * @param href - the URI to go to when the menuitem is clicked
	 * @param opts - `force` to re-render even if the value is unchanged.
	 * @see {@link getHref}
	 */
	setHref(href: string, opts?: Record<string, boolean>): this {
		const o = this._href;
		this._href = href;

		if (o !== href || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns the value, a piece of data that the application associates with the
	 * menuitem.
	 * @returns the value
	 * @defaultValue `""`
	 * @see {@link setValue}
	 */
	getValue(): string {
		return this._value;
	}

	/**
	 * Sets the value.
	 * @param value - the value
	 * @see {@link getValue}
	 */
	setValue(value: string): this {
		this._value = value;
		return this;
	}

	/**
	 * Returns whether it is checked.
	 * @returns `true` if it is checked.
	 * @defaultValue `false`
	 * @see {@link setChecked}
	 */
	isChecked(): boolean {
		return !!this._checked;
	}

	/**
	 * Sets whether it is checked.
	 *
	 * Setting it to `true` also turns on the check mark; the check mark is shown only
	 * when {@link isCheckmark} is `true`. The CSS classes are updated in place if the
	 * menuitem is bound, is not topmost and has no image.
	 * @param checked - whether it is checked
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link isChecked}
	 */
	setChecked(checked: boolean, opts?: Record<string, boolean>): this {
		const o = this._checked;
		this._checked = checked;

		if (o !== checked || opts?.force) {
			if (checked)
				this._checkmark = checked;
			var n = this.$n();
			if (n && !this.isTopmost() && !this.getImage()) {
				var $n = jq(n);
				$n[checked ? 'addClass' : 'removeClass'](this.$s('checked'));
				if (this._checkmark)
					$n.addClass(this.$s('checkable'));
			}
		}

		return this;
	}

	/**
	 * Returns whether the menuitem check mark will update each time the menu item is
	 * selected.
	 * @returns `true` if the check mark toggles when the menuitem is clicked.
	 * @defaultValue `false`
	 * @see {@link setAutocheck}
	 */
	isAutocheck(): boolean {
		return !!this._autocheck;
	}

	/**
	 * Sets whether the menuitem check mark will update each time the menu item is
	 * selected. Clicking toggles {@link isChecked} and fires `onCheck`; the check mark
	 * is shown only when {@link isCheckmark} is `true`.
	 * @param autocheck - whether the check mark toggles when clicked
	 * @see {@link isAutocheck}
	 */
	setAutocheck(autocheck: boolean): this {
		this._autocheck = autocheck;
		return this;
	}

	/**
	 * Returns the target frame or window.
	 *
	 * It is useful only if href ({@link setHref}) is specified.
	 * @returns the name of the frame or window; `undefined` if not set.
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setTarget}
	 */
	getTarget(): string | undefined {
		return this._target;
	}

	/**
	 * Sets the target frame or window; the anchor is updated in place if the menuitem
	 * is bound.
	 * @param target - the name of the frame or window to hyperlink.
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getTarget}
	 */
	setTarget(target: string, opts?: Record<string, boolean>): this {
		const o = this._target;
		this._target = target;

		if (o !== target || opts?.force) {
			var anc = this.$n<HTMLAnchorElement>('a');
			if (anc) {
				if (this.isTopmost())
					anc = anc.parentNode as HTMLAnchorElement;
				anc.target = this._target;
			}
		}

		return this;
	}

	/**
	 * Returns a list of component IDs that shall be disabled when the user
	 * clicks this menuitem.
	 *
	 * To represent the menuitem itself, the developer can specify `self`.
	 * For example, `<menuitem id="ok" autodisable="self,cancel"/>`
	 * is the same as `<menuitem id="ok" autodisable="ok,cancel"/>`
	 * that will disable both the ok and cancel menuitem when an user clicks it.
	 *
	 * The menuitem being disabled will be enabled automatically
	 * once the client receives a response from the server.
	 * In other words, the server doesn't notice if a menuitem is disabled
	 * with this method.
	 *
	 * However, if you prefer to enable them later manually, you can
	 * prefix with `+`. For example, `<menuitem id="ok" autodisable="+self,+cancel"/>`.
	 * Then, you have to enable them manually such as
	 * ```ts
	 * if (something_happened) {
	 *  ok.setDisabled(false);
	 *  cancel.setDisabled(false);
	 * }
	 * ```
	 * @returns the list of component IDs; `undefined` if not set.
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setAutodisable}
	 * @since 5.0.7
	 */
	getAutodisable(): string | undefined {
		return this._autodisable;
	}

	/**
	 * Sets the component IDs to disable after the user clicks this menuitem.
	 * @param autodisable - the list of component IDs, see {@link getAutodisable}
	 * @see {@link getAutodisable}
	 * @since 5.0.7
	 */
	setAutodisable(autodisable: string): this {
		this._autodisable = autodisable;
		return this;
	}

	/**
	 * Returns the upload setting, if this menuitem is used for file upload.
	 * @returns the setting; `undefined` or `false` if not used for upload. Refer to
	 * {@link setUpload} for more details.
	 * @defaultValue `undefined` (the server's `null`)
	 */
	getUpload(): string | undefined {
		return this._upload;
	}

	/**
	 * Sets the JavaScript class at the client to handle the upload if this
	 * menuitem is used for file upload. The file upload is prepared or removed at once if
	 * the menuitem is bound.
	 * @param upload - a JavaScript class to handle the file upload
	 * at the client, or `true` if the default class is used,
	 * or `undefined` or `false` to disable the file upload (and then
	 * this menuitem behaves like a normal menuitem).
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getUpload}
	 */
	setUpload(upload: string, opts?: Record<string, boolean>): this {
		const o = this._upload;
		this._upload = upload;

		if (o !== upload || opts?.force) {
			var n = this.$n();
			if (n) {
				_cleanUpld(this);
				if (upload && upload != 'false') _initUpld(this);
			}
		}

		return this;
	}

	/**
	 * Returns the file(s) being uploaded by this menuitem.
	 * @returns the files; `undefined` if there is none.
	 * @since 10.0.0
	 */
	getFile(): FileList | undefined {
		return this._uplder?.getFile();
	}

	/**
	 * Returns whether this is a top-level menuitem, i.e., not owned by a
	 * {@link Menupopup}.
	 * @returns `true` if the parent is not a menupopup.
	 */
	isTopmost(): boolean {
		return this._topmost;
	}

	/**
	 * Records whether it is a top-level menuitem: the new parent is not a
	 * {@link Menupopup}.
	 */
	override beforeParentChanged_(newParent?: zk.Widget): void {
		this._topmost = !!newParent && !(newParent instanceof zul.menu.Menupopup);
		super.beforeParentChanged_(newParent);
	}

	/**
	 * Returns the CSS class names; it also adds the ones of the disabled state and of the
	 * check mark (`checkable`, `checked`) unless `no.zclass` is set.
	 * @param no - the parts to exclude
	 * @returns the CSS class names
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		var /*safe*/ scls = super.domClass_(no);
		if (!no || !no.zclass) {
			var added = this.isDisabled() ? this.$s('disabled') : '';
			if (added) scls += (scls ? ' ' : '') + added;
			added = (!this.getImage() && this.isCheckmark()) ?
				this.$s('checkable') + (this.isChecked() ? ' ' + this.$s('checked') : '') : '';
			if (added) scls += (scls ? ' ' : '') + added;
		}
		return scls;
	}

	/**
	 * Returns the HTML content of the menuitem: the image (or an empty placeholder), the
	 * icon, the check icon (if {@link isCheckmark} or {@link isAutocheck}) and the label.
	 */
	override domContent_(): string {
		var label = '<span class="' + this.$s('text') + '">'
			+ (zUtl.encodeXML(this.getLabel())) + '</span>',
			icon = '<i class="' + this.$s('icon') + ' z-icon-check" aria-hidden="true"></i>',
			img = this.getImage(),
			/*safe*/ iconSclass = this.domIcon_();

		if (img)
			/*safe*/ img = '<img src="' + zUtl.encodeXMLAttribute(img) + '" class="' + this.$s('image') + '" align="absmiddle" alt="" aria-hidden="true" />'
				+ (iconSclass ? ' ' + /*safe*/ iconSclass : '');
		else {
			if (iconSclass) {
				img = iconSclass;
			} else {
				img = '<img ' + (this.isTopmost() ? 'style="display:none"' : '')
					+ ' src="data:image/png;base64,R0lGODlhAQABAIAAAAAAAAAAACH5BAEAAAAALAAAAAABAAEAAAICRAEAOw==" class="' + this.$s('image') + '" align="absmiddle" alt="" aria-hidden="true" />';
			}
		}
		return img + (this.isAutocheck() || this.isCheckmark() ? icon : '') + label;
	}

	/**
	 * Returns the {@link Menubar} that contains this menuitem.
	 * @returns the menubar; `undefined` if not available.
	 */
	getMenubar(): zul.menu.Menubar | undefined {
		for (var p: zk.Widget | undefined = this.parent; p; p = p.parent)
			if (p instanceof zul.menu.Menubar)
				return p;
		return undefined;
	}

	/**
	 * Returns the topmost menu that contains this menuitem.
	 * @internal
	 */
	_getRootMenu(): zul.menu.Menu | undefined {
		for (var p: zk.Widget | undefined = this.parent; p; p = p.parent)
			if (p instanceof zul.menu.Menu && p.isTopmost())
				return p;
		return undefined;
	}

	/**
	 * Binds the widget; unless disabled, it also listens to the mouse entering and
	 * leaving of the anchor, and prepares the file upload if {@link setUpload} is set.
	 * @see {@link zk.Widget.bind_}
	 */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);

		if (!this.isDisabled()) {
			var anc = this.$n_('a');
			if (this.isTopmost()) {
				this.domListen_(anc, 'onFocus', 'doFocus_')
					.domListen_(anc, 'onBlur', 'doBlur_');
			}
			this.domListen_(anc, 'onMouseEnter')
				.domListen_(anc, 'onMouseLeave');
			if (this._upload) _initUpld(this);
		}
	}

	/**
	 * Unbinds the widget; it also stops the upload and removes the listeners.
	 * @see {@link zk.Widget.unbind_}
	 */
	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		if (!this.isDisabled()) {
			if (this._upload) _cleanUpld(this);
			var anc = this.$n_('a');
			if (this.isTopmost()) {
				this.domUnlisten_(anc, 'onFocus', 'doFocus_')
					.domUnlisten_(anc, 'onBlur', 'doBlur_');
			}
			this.domUnlisten_(anc, 'onMouseEnter')
				.domUnlisten_(anc, 'onMouseLeave');
		}

		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Handles a click: nothing happens for a disabled menuitem (the event is stopped).
	 * Otherwise it autodisables the components, opens the file dialog for an upload,
	 * toggles the check mark if {@link isAutocheck} and fires `onClick`, then closes the
	 * ancestor menupopups and handles `mailto:` links.
	 * @param evt - the widget event
	 * @param popupOnly - not used by this implementation; it is passed to the super
	 * method as `true`, so only the popup of the menuitem is handled there.
	 */
	override doClick_(evt: zk.Event, popupOnly?: boolean /* For inheritance */): void {
		if (this._disabled)
			evt.stop();
		else {
			if (!this._canActivate(evt)) return;
			if (!this._upload)
				zul.wgt.ADBS.autodisable(this);
			else if (!zk.chrome || (evt.domTarget as HTMLInputElement).type != 'file') //ZK-3089
				this._uplder!.openFileDialog();

			var topmost = this.isTopmost(),
				anc = this.$n_<HTMLAnchorElement>('a');

			if (anc.href == 'javascript:void(0);') {
				if (this.isAutocheck()) {
					this.setChecked(!this.isChecked());
					this.fire('onCheck', this.isChecked());
				}
				this.fireX(evt);
				//ZK-2679: prevent default behavior when upload=false
				if (!this._upload) //if upload=true, it won't fire onbeforeunload in IE <= 10
					evt.stop(); //if we stop evt when upload=true, it won't open upload window in IE <= 10
			} else if (anc.href.toLowerCase().startsWith('mailto:')) { // ZK-2506
				jq('#mailtoFrame').remove(); // of a click less than 100 ms ago: only one at a time
				var ifrm = jq.newFrame('mailtoFrame', anc.href, undefined);
				if (zk.chrome) // ZK-3646: Chrome needs the frame to exist a little longer
					setTimeout(() => { jq(ifrm).remove(); }, 100);
				else
					jq(ifrm).remove();
				evt.stop();
			} else {
				if (zk.gecko && topmost && this.$n_().id != anc.id) {
					zUtl.go(anc.href, { target: anc.target });
					evt.stop();
					// Bug #2154611 we shall eat the onclick event, if it is FF3.
				}
			}
			if (!topmost) {
				var ref: zk.Widget | undefined;
				for (var p: zk.Widget | undefined = this.parent; p; p = p.parent) {
					if (p instanceof zul.menu.Menupopup) {
						// if close the popup before choosing a file, the file chooser can't be triggered.
						if (!p.isOpen() || this._uplder || p._keepOpen /*Bug #2911385 && !this._popup*/)
							break;
						this._updateHoverImage();
						ref = p._fakeParent;
						p.close({ sendOnOpen: true });
					} else if (!(p instanceof zul.menu.Menu)) //either menubar or non-menu*
						break;
					else
						p._updateHoverImage();
				}
				if (!this.isRealVisible()) {
					var rootMenu = this._getRootMenu();
					if (rootMenu) rootMenu.focus();
					else if (ref) {
						// https://bugzilla.mozilla.org/show_bug.cgi?id=1220143
						if (zk.ff)
							setTimeout(function () {
								var currentFocus = zk.currentFocus;
								if (!currentFocus || !currentFocus.isRealVisible())
									ref!.focus();
							}, 200);
						else
							ref.focus();
					}
				}
			}

			var menubar: zul.menu.Menubar | undefined;
			if (zk.webkit && (menubar = this.getMenubar()) && menubar._autodrop)
				menubar._noFloatUp = true;
			//_noFloatUp used in Menu.js to fix Bug 1852304
			super.doClick_(evt, true);
		}
	}

	/**
	 * Clicks a topmost menuitem with the space or enter key; then calls the super method.
	 * @param evt - the widget event
	 */
	override doKeyDown_(evt: zk.Event): void {
		if (this.isTopmost() && !this._disabled) {
			var key = evt.key;
			if (key == ' ' || key == 'Enter') {
				evt.stop();
				this.doClick_(new zk.Event(this, 'onClick', {}, {}, evt.domEvent)); // ZK-5895: domEvent is required
			}
		}
		super.doKeyDown_(evt);
	}

	/**
	 * Does not handle the arrow keys, so they reach the menupopup even if an ancestor
	 * handles control keys, and handles the other keys as the super method does.
	 * @param evt - the widget event
	 * @param simulated - see the super method
	 * @returns `false` for an arrow key; the result of the super method otherwise.
	 */
	override afterKeyDown_(evt: zk.Event, simulated?: boolean): boolean {
		// ZK-5805: Ancestor CtrlKeys takes priority over menupopup up/down navigation if menuitem holds onOK listener
		// super.afterKeyDown_() returns true means event has been stopped and stop propagate to its parent
		// if event keyCode is arrow keys, we should directly return false to propagate to menupopup
		return evt.keyCode >= 37 && evt.keyCode <= 40 ? false : super.afterKeyDown_(evt, simulated);
	}

	/** @internal */
	_canActivate(evt: zk.Event): boolean {
		return !this.isDisabled() && (!this.isTopmost() || !!this._uplder
			|| jq.isAncestor(this.$n('a'), evt.domTarget));
	}

	/** @internal */
	_getUploadRef(): HTMLAnchorElement | undefined {
		return this.$n('a');
	}

	/** @internal */
	_doMouseEnter(evt: MouseEvent): void {
		var isTopmost = this.isTopmost();
		if (zul.menu._nOpen || isTopmost)
			zWatch.fire('onFloatUp', this);
		if (!isTopmost && !this._disabled) {
			if (this.parent instanceof zul.menu.Menupopup)
				this.parent.removeAllChildrenActive_();
			(this.$class as typeof Menuitem)._addActive(this, 'hover');
			this.focus();
		}
	}

	/** @internal */
	_doMouseLeave(evt: MouseEvent): void {
		var isTopmost = this.isTopmost();
		if (!isTopmost && !this._disabled) {
			(this.$class as typeof Menuitem)._rmActive(this);
		}
	}

	/**
	 * Renders a placeholder, in the form of an empty `td` (topmost) or `li`, for the
	 * deferred rendering.
	 * @param out - the array to push the HTML into
	 */
	override deferRedrawHTML_(out: string[]): void {
		var tag = this.isTopmost() ? 'td' : 'li';
		out.push('<', tag, this.domAttrs_({ domClass: true }), ' class="z-renderdefer"></', tag, '>');
	}

	/**
	 * Returns the DOM node of the image: the first child of the anchor.
	 * @returns the image node; `undefined` if there is no image or hover image, or the
	 * widget is not bound.
	 */
	override getImageNode(): HTMLImageElement | undefined {
		if (!this._eimg && (this._image || this._hoverImage)) {
			var n = this.$n();
			if (n)
				this._eimg = this.$n_('a').firstChild as HTMLImageElement | undefined;
		}
		return this._eimg;
	}

	/**
	 * Returns the anchor element of the menuitem.
	 * @internal
	 */
	getAnchor_(): HTMLAnchorElement | undefined {
		return this.$n('a');
	}

	/**
	 * Focuses the anchor of the menuitem, or falls back to the default.
	 * @param timeout - the delay, in milliseconds, before focusing
	 * @returns `true` if the anchor is focused, or the result of the super method.
	 */
	override focus_(timeout?: number): boolean {
		if (zk(this.getAnchor_()).focus(timeout)) {
			return true;
		}
		return super.focus_(timeout);
	}

	/** @internal */
	static _isActive(wgt: zk.Widget): boolean {
		return jq(wgt.$n_()).hasClass(wgt.$s('hover'));
	}

	/** @internal */
	static _addActive(wgt: zul.menu.Menu | zul.menu.Menuitem, type: string): void {
		var top = wgt.isTopmost();
		jq(wgt.$n_()).addClass(wgt.$s(type));
		if (!top && wgt.parent instanceof zul.menu.Menupopup) {
			const parentMenupopup = wgt.parent;
			parentMenupopup.addActive_(wgt);
			if (parentMenupopup.parent instanceof zul.menu.Menu)
				this._addActive(parentMenupopup.parent, type);
		}
	}

	/** @internal */
	static _rmActive(wgt: zk.Widget): JQuery {
		return jq(wgt.$n_()).removeClass(wgt.$s('hover')).removeClass(wgt.$s('focus'));
	}

	/**
	 * Synchronizes the file input with the menuitem, if it is used for upload. It is
	 * called by the `onShow` watch.
	 */
	onShow(): void {
		if (this._uplder)
			this._uplder.sync();
	}
}