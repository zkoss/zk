/* Combobutton.ts

	Purpose:

	Description:

	History:
		Wed May 18 17:32:15     2011, Created by benbai

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
//called when user mouseout some element,
//for prevent duplicate state change
function _setCloseTimer(wgt: zul.wgt.Combobutton): void {
	if (!wgt._tidclose)
		wgt._tidclose = setTimeout(function () {
			if (!wgt._bover) {
				if (wgt._autodrop && wgt.isOpen())
					wgt.close({ sendOnOpen: true });
			}
			wgt._tidclose = undefined;
		}, 200);
}

function _fireOnOpen(wgt: zul.wgt.Combobutton, opts: zul.wgt.PopupOptions, o: boolean): void {
	jq(wgt.$n_()).toggleClass(wgt.$s('open'), o);
	if (opts && opts.sendOnOpen)
		wgt.fire('onOpen', { open: o, value: wgt.getLabel() }, { rtags: { onOpen: 1 } });
}
// called by open method
function _attachPopup(wgt: zul.wgt.Combobutton, bListen: boolean): void {
	const pp = wgt.firstChild;
	if (!wgt._oldppclose && pp) {
		const $pp = jq(pp),
			wd = jq(wgt).width()!;
		if ($pp.width()! < wd) {
			$pp.width(wd - zk(pp).padBorderWidth());

			zWatch.fireDown('onSize', pp);
			const openInfo = pp._openInfo;
			if (openInfo) {
				pp.position(...openInfo);
				// B50-ZK-391
				// should keep openInfo, maybe used in onResponse later.
			}
		}
		wgt._oldppclose = pp.close;
		if (bListen)
			wgt.domListen_(pp.$n_(), 'onMouseOver')
				.domListen_(pp.$n_(), 'onMouseOut');

		pp.close = function (opts: zul.wgt.PopupOptions) {
			wgt._oldppclose!.call(pp, opts);
			_fireOnOpen(wgt, opts, false);

			if (bListen)
				wgt.domUnlisten_(pp.$n_(), 'onMouseOver')
					.domUnlisten_(pp.$n_(), 'onMouseOut');
			pp.close = wgt._oldppclose!;
			delete wgt._oldppclose;
		};
	}
}

/**
 * A combo button. A combo button consists of a button ({@link zul.wgt.Combobutton}) and
 * a popup window ({@link zul.wgt.Popup}).
 * It is similar to {@link zul.inp.Bandbox} except the input box is substituted by a button.
 *
 * Its first child is the popup. `onOpen` is sent when the popup is opened or closed
 * by the user ({@link setOpen} sends it unless other options are given).
 * @since 6.0.0
 * @defaultValue {@link getZclass}: z-combobutton.
 */
@zk.WrapClass('zul.wgt.Combobutton')
export class Combobutton extends zul.wgt.Button {
	override firstChild!: zul.wgt.Popup | undefined;
	override lastChild!: zul.wgt.Popup | undefined;

	/** @internal */
	_autodrop?: boolean;
	/** @internal */
	_bover?: boolean;
	/** @internal */
	_tidclose?: number;
	/** @internal */
	_oldppclose?(opts?: zul.wgt.PopupOptions): void;

	/**
	 * Returns whether to automatically drop the list when the mouse moves over the
	 * button.
	 * @returns whether to automatically drop the list
	 * @defaultValue `false`.
	 */
	isAutodrop(): boolean {
		return !!this._autodrop;
	}

	/**
	 * Sets whether to automatically drop the list when the mouse moves over the
	 * button.
	 * @param autodrop - whether to automatically drop the list
	 * @returns this widget
	 * @see isAutodrop
	 */
	setAutodrop(autodrop: boolean): this {
		this._autodrop = autodrop;
		return this;
	}

	/**
	 * Returns whether it is disabled.
	 * @returns whether it is disabled
	 * @defaultValue `false`.
	 */
	override isDisabled(): boolean {
		return !!this._disabled;
	}

	/**
	 * Sets whether it is disabled.
	 * If disabled is true, user cannot tab into the element.
	 * @param disabled - whether to disable the button
	 * @param opts - `force` updates the DOM even if the value is unchanged; `adbs` is
	 * passed by the autodisable mechanism ({@link zul.wgt.ADBS}), so that it does not
	 * re-enable a button that the application disabled meanwhile
	 * @returns this widget
	 * @see isDisabled
	 */
	override setDisabled(disabled: boolean, opts?: Record<string, boolean>): this {
		const o = this._disabled;
		// Button decides the value: autodisable may not re-enable what the application disabled
		super.setDisabled(disabled, opts);
		const value = this._disabled;

		if (o !== value || opts?.force) {
			var n = this.$n();
			if (n) {
				jq(n).attr('disabled', value ? 'disabled' : null);
				jq(n).attr('tabindex', value ? null : this._tabindex! | 0);
			}
		}

		return this;
	}

	/**
	 * Returns the widget's CSS class; unlike {@link zul.wgt.Button}, it ignores a
	 * custom zclass.
	 * @returns `z-combobutton`
	 */
	override getZclass(): string {
		return 'z-combobutton';
	}

	/**
	 * Returns the HTML inside the button: the label in a `txt` span and the
	 * image/icon, ordered by {@link getDir}.
	 * @protected
	 */
	override domContent_(): string {
		var label = '<span id="' + this.uuid + '-txt" class="' + this.$s('text') + '">'
			+ zUtl.encodeXML(this.getLabel()) + '</span>',
			/*safe*/ img = this.domImage_(),
			/*safe*/ iconSclass = this.domIcon_();
		if (!img && !iconSclass) return label;

		if (!img) img = iconSclass;
		else
			img += (iconSclass ? ' ' + iconSclass : '');
		var space = 'vertical' == this.getOrient() ? '<br/>' : ' ';
		return this.getDir() == 'reverse' ?
			label + space + img : img + space + label;
	}

	override domImage_(): string {
		var img = this._image;
		return img ? '<img class="' + this.$s('image') + '" src="' + zUtl.encodeXMLAttribute(img) + '" alt="" aria-hidden="true">' : '';
	}

	/**
	 * Adds `z-combobutton-toolbar` unless the mold is `default`.
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		var /*safe*/ cls = super.domClass_(no);
		if (!this._isDefault())
			cls += ' z-combobutton-toolbar';
		return cls;
	}

	/** @internal */
	_isDefault(): boolean {
		return this._mold == 'default';
	}

	/**
	 * Returns whether the popup is open.
	 * @returns whether the list of combo items is open
	 */
	isOpen(): boolean {
		var pp = this.firstChild;
		return !!pp && pp.isOpen();
	}

	/**
	 * Drops down or closes the child popup ({@link zul.wgt.Popup})
	 * ({@link zul.menu.Menupopup}).
	 * It will fire the onOpen event if no opts are provided.
	 * Nothing happens if the button is disabled or an animation is running.
	 * @param open - `true` to drop down, `false` to close
	 * @param opts - the options passed to {@link open} or {@link close}; defaults to
	 * `{sendOnOpen: true}`
	 * @returns this widget
	 * @see {@link open}
	 * @see {@link close}
	 */
	setOpen(open: boolean, opts?: zul.wgt.PopupOptions): this {
		if (!this._disabled && !zk.animating())
			this[open ? 'open' : 'close'](opts || { sendOnOpen: true }); // ZK-5835: need to update its child popup's visible state by triggering the onOpen event
		return this;
	}

	/**
	 * Redraws the children (the popup) into the HTML of this button; it is called by
	 * the mold.
	 * @param out - the buffer to append the HTML to
	 * @protected
	 */
	renderInner_(out: string[]): void {
		for (var w: zk.Widget | undefined = this.firstChild; w; w = w.nextSibling)
			w.redraw(out);
	}

	/**
	 * Returns whether the children are laid out in a table.
	 * @returns always `true`
	 * @protected
	 */
	isTableLayout_(): boolean {
		return true;
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		// the hook put on the popup's close() needs the DOM of this widget: run it
		// now, not when a menupopup closes itself while unbinding
		if (this.isOpen())
			this.close();
		var pp = this.firstChild?.$n();
		// ZK-983
		if (pp)
			this.domUnlisten_(pp, 'onMouseOver')
				.domUnlisten_(pp, 'onMouseOut');
		super.unbind_(skipper, after, keepRod);
	}

	override doFocus_(evt: zk.Event): void {
		if (this == evt.target)
			// not change style if mouse down in popup node
			super.doFocus_(evt);
	}

	/**
	 * Open the dropdown widget of the Combobutton.
	 *
	 * Does nothing if there is no first child or it is already open; only a
	 * {@link zul.wgt.Popup} child is actually opened.
	 * @param opts - the options; set `sendOnOpen` to `true` to send `onOpen` to the
	 * server
	 */
	open(opts: zul.wgt.PopupOptions): void {
		var pp = this.firstChild;
		if (pp && !this.isOpen()) {
			if (pp instanceof zul.wgt.Popup) {
				pp.open(this.uuid, undefined, 'after_start', opts);
				_fireOnOpen(this, opts, true);
			}
			_attachPopup(this, !(zul.menu && pp instanceof zul.menu.Menupopup));
		}
	}

	/**
	 * Close the dropdown widget of the Combobutton.
	 *
	 * Nothing happens if it is not open.
	 * @param opts - the options; set `sendOnOpen` to `true` to send `onOpen` to the
	 * server
	 */
	close(opts?: zul.wgt.PopupOptions): void {
		if (this.isOpen())
			this.firstChild!.close(opts);
	}

	/**
	 * Toggles the popup when the right (icon) part is clicked or the popup is open;
	 * a click on the left part is handled as the base class does.
	 * @protected
	 */
	override doClick_(evt: zk.Event): void {
		var d = evt.domTarget;
		// click will fired twice, one with dom target, another with undefined,
		// see _fixClick in Button.js
		if (d) {
			// open it if click on right side,
			// close it if click on both left and right side
			var open = !this.isOpen();
			if (this == evt.target) {
				if (this.$n('btn') == d || this.$n('icon') == d || !open)
					this.setOpen(open, { sendOnOpen: true });
				else
					super.doClick_(evt);
			}
		}
	}

	override doMouseDown_(evt: zk.Event): void {
		if (this == evt.target)
			// not change style if mouse down in popup node
			super.doMouseDown_(evt);
	}

	/**
	 * Opens the popup if {@link isAutodrop} and the mouse is over the button part.
	 * @protected
	 */
	override doMouseOver_(evt: zk.Event): void {
		this._bover = true;
		if (this == evt.target) {
			var d = evt.domTarget;
			// not change style and call open method if mouse over popup node
			if (this._autodrop && (this.$n('btn') == d || this.$n('icon') == d) && !this.isOpen())
				this.open({ sendOnOpen: true });
			super.doMouseOver_(evt);
		}
	}

	override doMouseOut_(evt: zk.Event): void {
		this._bover = false;
		_setCloseTimer(this);
		super.doMouseOut_(evt);
	}

	/** @internal */
	_doMouseOver(evt: zk.Event): void { //not zk.Widget.doMouseOver_
		// should not close popup if mouse out combobutton but over popup
		this._bover = true;
	}

	/** @internal */
	_doMouseOut(evt: zk.Event): void { //not zk.Widget.doMouseOut_
		// should close it if mouse out popup
		this._bover = false;
		_setCloseTimer(this);
	}

	/**
	 * Down opens the popup, Enter and Space send `onClick`, Escape closes it.
	 * @protected
	 */
	override doKeyDown_(evt: zk.Event): void {
		this._doKeyDown(evt);
		if (!evt.stopped)
			super.doKeyDown_(evt);
	}

	/** @internal */
	_doKeyDown(evt: zk.Event): false | undefined { //support enter,space, arrow down, and escape
		if (this.isDisabled()) {
			return false;
		}
		var keyCode = evt.keyCode,
			bOpen = this.isOpen();
		if (keyCode == 40 && !bOpen)
			this.open({ sendOnOpen: true });
		else if (keyCode == 13 || keyCode == 32) {
			this.fire('onClick');
		} else if (keyCode == 27 && bOpen)
			this.close();
		return undefined;
	}

	override focus_(timeout: number): boolean {
		if (this.isDisabled())
			return false;
		if (!zk.focusBackFix || !this._upload) {
			var self = this,
				n = this.$n_();
			zk.afterAnimate(function () {
				try {
					n.focus();
					zk.currentFocus = self;
					zjq.fixInput(n);
				} catch (e) {
					zk.debugLog((e as Error).message || e as string);
				}
			}, timeout);
		}
		return true;
	}

	override ignoreDescendantFloatUp_(des: zk.Widget): boolean {
		return des && des instanceof zul.wgt.Popup;
	}

	// B60-ZK-1216
	// Combobutton has problems with label-change if its popup did not close beforehand
	// Override rerender should also work for the case of image-change
	/**
	 * Closes the popup, if open, then rerenders.
	 * @param skipper - the skipper, or the delay in milliseconds (`-1` for at once)
	 * @returns this widget
	 */
	override rerender(skipper?: zk.Skipper | number): this {
		if (this.isOpen()) {
			this.close();
		}
		return super.rerender(skipper);
	}
}