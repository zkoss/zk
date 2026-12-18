/* ComboWidget.ts

	Purpose:

	Description:

	History:
		Tue Mar 31 14:15:39     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/

/** The size of a popup: `[width, height]` as CSS lengths, each `'auto'` if not set. */
export type PopupSize = [width: string, height: string];
/** The options of the response, as passed to {@link ComboWidget.onResponse}. */
export interface ResponseOptions {
	rtags: { // see zk/evt/EventOptions
		onOpen?: unknown;
		onChanging?: unknown;
	};
}
/** The options of {@link ComboWidget.open}. */
export interface OpenOptions {
	/** Whether to move the focus to the input after opening. Default: not set. */
	focus?: boolean;
	/** Whether to send `onOpen` to the server after opening. Default: not set. */
	sendOnOpen?: boolean;
}

/**
 * A skeletal implementation for a combo widget: an input box with a button that
 * drops down a popup. {@link Combobox} and {@link Bandbox} derive from it.
 *
 * @remarks
 * A subclass supplies the HTML of the popup by overriding {@link redrawpp_}, and may
 * give its size by overriding {@link getPopupSize_}. The server drives the popup
 * with {@link setOpen}, which does not send `onOpen` back by default. When the user
 * opens or closes the popup, the widget sends `onOpen` (with `open` and `value`) to
 * the server, when the server listens to it.
 */
@zk.WrapClass('zul.inp.ComboWidget')
export class ComboWidget extends zul.inp.InputWidget<string> {
	/** @internal */
	_buttonVisible = true;
	/** @internal */
	_iconSclass?: string;
	/** @internal */
	_autodrop?: boolean;
	/** @internal */
	_popupWidth?: string;
	/** @internal */
	_shallFixPopupDimension?: boolean;
	/** @internal */
	_repos?: boolean;
	/** @internal */
	_open?: boolean;
	/** @internal */
	_shallSyncPopupPosition?: boolean;
	/** @internal */
	_shadow?: zk.eff.Shadow;
	/** @internal */
	_windowX?: number;
	/** @internal */
	_windowY?: number;

	/**
	 * Returns whether the button (on the right of the textbox) is visible.
	 * @returns `true` if the button is shown.
	 * @defaultValue `true`.
	 */
	isButtonVisible(): boolean {
		return this._buttonVisible;
	}

	/**
	 * Sets whether the button (on the right of the textbox) is visible.
	 * @param buttonVisible - whether to show the button.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link isButtonVisible}
	 */
	setButtonVisible(buttonVisible: boolean, opts?: Record<string, boolean>): this {
		const o = this._buttonVisible;
		this._buttonVisible = buttonVisible;

		if (o !== buttonVisible || opts?.force) {
			zul.inp.RoundUtl.buttonVisible(this, buttonVisible);
			// the button's room in the input's padding changed, so the width hflex="min" cached is stale
			if (this._hflex == 'min')
				zUtl.fireSized(this);
		}

		return this;
	}

	/**
	 * Returns whether to automatically drop down the list when the user is changing
	 * the text, or presses the up or down key, in the input.
	 * @returns `true` if the list drops down automatically.
	 * @defaultValue `false`.
	 */
	isAutodrop(): boolean {
		return !!this._autodrop;
	}

	/**
	 * Sets whether to automatically drop down the list when the user is changing
	 * the text, or presses the up or down key, in the input.
	 * @param autodrop - whether to drop down automatically.
	 * @returns this widget.
	 * @see {@link isAutodrop}
	 */
	setAutodrop(autodrop: boolean): this {
		this._autodrop = autodrop;
		return this;
	}

	/**
	 * Returns the width of the popup of this component.
	 * @returns a CSS width, or a percentage of the width of this widget (such as
	 * `130%`). `undefined` (or an empty value) if not specified, then the popup is
	 * as wide as this widget at least.
	 * @defaultValue `undefined`
	 * @since 8.0.3
	 */
	getPopupWidth(): string | undefined {
		return this._popupWidth;
	}

	/**
	 * Sets the width of the popup of this component.
	 *
	 * If the value is a percentage, the popup width is that percentage of the width of
	 * this widget (e.g. `130%` of a 300px widget gives 390px). Any other value is
	 * used as the CSS width directly. If the popup is open, it is resized at once.
	 * @param popupWidth - the width of the popup; a falsy value restores the automatic
	 * width.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link getPopupWidth}
	 * @since 8.0.3
	 */
	setPopupWidth(popupWidth: string, opts?: Record<string, boolean>): this {
		const o = this._popupWidth;
		this._popupWidth = popupWidth;

		if (o !== popupWidth || opts?.force) {
			if (this._open) {
				var pp = this.getPopupNode_(),
					pp2 = this.getPopupNode_(true);
				if (!pp) return this;

				var ppofs = this._getPopupSize(pp, pp2);
				this._fixsz(ppofs);
				this._checkPopupSpaceAndPosition(pp, this.$n_());
				this._fixFfWhileBothScrollbar(pp, pp2);
			}
		}

		return this;
	}

	/**
	 * Returns the type of the input, `text` or `password`.
	 * @returns the type of the input element.
	 * @defaultValue `text`
	 */
	override getType(): string {
		return this._type;
	}

	/**
	 * Sets the type of the input.
	 *
	 * Unlike XUL, `timed` is not a type: it is enabled as long as `onChanging` is
	 * listened to.
	 * @param type - the type. Acceptable values are `text` and `password`.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link getType}
	 * @since 8.5.0
	 */
	setType(type: string, opts?: Record<string, boolean>): this {
		const o = this._type;
		this._type = type;

		if (o !== type || opts?.force) {
			var inp = this.getInputNode();
			if (inp)
				inp.type = type;
		}

		return this;
	}

	/**
	 * Returns the CSS class of the icon in the button.
	 * @returns the icon sclass.
	 * @defaultValue `z-icon-caret-down` for {@link Combobox}, `z-icon-search` for
	 * {@link Bandbox}; the server sends it only when it differs.
	 */
	getIconSclass(): string | undefined {
		return this._iconSclass;
	}

	/**
	 * Sets the CSS class of the icon in the button.
	 * @param iconSclass - the icon sclass.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link getIconSclass}
	 * @since 8.6.2
	 */
	setIconSclass(iconSclass: string, opts?: Record<string, boolean>): this {
		const o = this._iconSclass;
		this._iconSclass = iconSclass;

		if (o !== iconSclass || opts?.force) {
			var icon = this.$n('icon');
			if (this.desktop && icon)
				icon.className = (this.$s('icon') + ' ' + iconSclass);
		}

		return this;
	}

	/**
	 * Sets the width of this widget, and re-fits the popup if it is open.
	 * @param width - the CSS width.
	 * @returns this widget.
	 */
	override setWidth(width?: string): this {
		super.setWidth(width);
		if (this.desktop) {
			this.onSize();
		}
		return this;
	}

	/**
	 * Asks to re-fit the popup size the next time the server responds.
	 *
	 * The server calls it with `true` when a child is added or removed. It takes
	 * effect only once the widget is attached to the desktop.
	 * @param repos - `true` to request the re-fit; `false` does nothing.
	 * @returns this widget.
	 */
	setRepos(repos: boolean): this {
		if (!this._repos && repos) {
			if (this.desktop) {
				this._shallFixPopupDimension = true;
			}
			this._repos = false;
		}
		return this;
	}

	/**
	 * Watch callback of `onSize`: re-fits and repositions the popup if it is open.
	 */
	override onSize(): void {
		if (this._open) {
			var pp = this.getPopupNode_();
			if (pp) {
				// ZK-5612: resize before repositioning the popup because its position depends on its size
				this.fixPopupDimension_();
				this._checkPopupSpaceAndPosition(pp, this.$n_());
			}
		}
	}

	/**
	 * Watch callback of `onFloatUp`: closes the popup (sending `onOpen`) when the
	 * floating widget that triggered it is neither this widget nor its descendant.
	 * In inplace mode it also turns the widget back to the inplace look.
	 * @param ctl - the controller of the watch; `ctl.origin` is the widget that
	 * floats up.
	 */
	onFloatUp(ctl: zk.ZWatchController): void {
		if ((!this._inplace && !this.isOpen()) || jq(this.getPopupNode_()).is(':animated'))
			return;
		var wgt = ctl.origin;
		if (!zUtl.isAncestor(this, wgt)) {
			if (this.isOpen())
				this.close({sendOnOpen: true});
			if (this._inplace) {
				var n = this.$n()!,
					inplace = this.getInplaceCSS();

				if (jq(n).hasClass(inplace)) return;

				n.style.width = jq.px0(zk(n).revisedWidth(n.offsetWidth));
				jq(this.getInputNode()).addClass(inplace);
				jq(n).addClass(inplace);
				this.onSize();
				// should not clear node width if hflex is true, as RoundUtl.doBlur_
				if (!this.getHflex())
					n.style.width = this.getWidth() ?? '';
			}
		}
	}

	/**
	 * Watch callback of `onResponse`: re-fits the popup if it is open and a re-fit
	 * is pending ({@link setRepos}), or the response carries the `onOpen` or
	 * `onChanging` tag. It waits while the popup is animating.
	 * @param ctl - the controller of the watch.
	 * @param opts - the options of the response, the request tags in particular.
	 */
	onResponse(ctl: zk.ZWatchController, opts: ResponseOptions): void {
		if ((this._shallFixPopupDimension || opts.rtags.onOpen || opts.rtags.onChanging) && this.isOpen()) {
			// ZK-2192: Only need to determine if popup is animating
			if (jq(this.getPopupNode_()).is(':animated')) {
				setTimeout(() => {if (this.desktop) this.onResponse(ctl, opts);}, 50);
				return;
			}
			this.fixPopupDimension_();
		}
	}

	/**
	 * Re-computes the size of the popup from {@link getPopupSize_} and applies it,
	 * keeping the scroll position of the popup.
	 * @protected
	 */
	fixPopupDimension_(): void {
		this._shallFixPopupDimension = false;
		var pp = this.getPopupNode_()!,
			pz = this.getPopupSize_(pp),
			scrollPos: {left?: number; Top?: number} = {}; // Bug ZK-2294
		try {
			scrollPos.left = pp.scrollLeft;
			scrollPos.Top = pp.scrollTop;
			pp.style.height = 'auto'; // ZK-2086: BandBox popup invalid render if ON_OPEN event listener is attached
			this._fixsz(pz);
		} finally {
			// Bug ZK-2294, restore the scroll position
			pp.scrollTop = scrollPos.Top ?? 0;
			pp.scrollLeft = scrollPos.left ?? 0;
		}
	}

	/**
	 * Watch callback of `onScroll`: while open, moves the popup under the input, or
	 * closes it (sending `onOpen`) once the input is scrolled out of view.
	 * @param wgt - the widget that was scrolled; nothing happens if omitted.
	 */
	onScroll(wgt?: zk.Widget): void {
		if (this.isOpen()) {
			// ZK-1552: fix the position of popup when scroll
			if (wgt) {
				var inp = this.getInputNode();
				// ZK-2211: should close when the input is out of view
				if (inp && zul.inp.InputWidget._isInView(this))
					zk(this.getPopupNode_()).position(inp, 'after_start');
				else
					this.close({sendOnOpen: true});
			}
		}
	}

	/**
	 * Drops down or closes the list of combo items ({@link Comboitem}).
	 *
	 * It takes effect only if this widget is really visible; if it is not attached
	 * yet, it is applied after the mount. It does not send `onOpen` by default;
	 * `opts.sendOnOpen` does.
	 * @param open - `true` to drop down, `false` to close.
	 * @param opts - the options of {@link open} or {@link close}.
	 * @returns this widget.
	 * @see {@link open}
	 * @see {@link close}
	 */
	setOpen(open: boolean, opts?: Record<string, unknown>): this {
		if (this.desktop) {
			if (this.isRealVisible()) {
				if (open) this.open(opts);
				else this.close(opts);
			}
		} else {
			zk.afterMount(() => this.setOpen(open, opts));
		}
		return this;
	}

	/**
	 * Returns whether the list of combo items is open.
	 * @returns `true` if the popup is dropped down.
	 * @defaultValue `false`
	 */
	isOpen(): boolean {
		return !!this._open;
	}

	/**
	 * Drops down the list of combo items ({@link Comboitem}).
	 *
	 * It does nothing if the popup is already open. It is what {@link setOpen}
	 * does for `true`, except that it does not check the visibility.
	 * @param opts - `focus` moves the focus to the input, `sendOnOpen` sends `onOpen`
	 * (`open: true` and the current input value) to the server.
	 */
	open(opts?: OpenOptions): void {
		if (this._open) return;
		if (this._inplace) this._inplaceIgnore = true;
		this._open = true;
		if (opts && opts.focus)
			this.focus();

		var pp = this.getPopupNode_(),
			inp = this.getInputNode(),
			pp2 = this.getPopupNode_(true);
		if (!pp) return;

		this.setFloating_(true, {node: pp});
		zWatch.fire('onFloatUp', this);
		var topZIndex = this.setTopmost(),
			/*safe*/ sclass = this.getSclass();
		pp.className = this.$s('popup') + (sclass ? ' ' + sclass : ''); // ZK-4234: updated sclass on combobox doesn't update popup

		pp.style.zIndex = (topZIndex > 0 ? topZIndex : 1) as unknown as string;
		pp.style.position = 'absolute'; //just in case
		pp.style.display = 'block';

		var ppofs = this._getPopupSize(pp, pp2);
		// throw out
		pp.style.visibility = 'hidden';
		pp.style.left = '-10000px';

		//FF: Bug 1486840
		//IE: Bug 1766244 (after specifying position:relative to grid/tree/listbox)
		//NOTE: since the parent/child relation is changed, new listitem
		//must be inserted into the popup (by use of uuid!child) rather
		//than invalidate!!
		var $pp = zk(pp);
		$pp.makeVParent();
		zWatch.fireDown('onVParent', this);

		this._fixsz(ppofs);

		// throw in
		pp.style.left = '';

		var n = this.$n()!,
			jqn = jq(n), jqpp = jq(pp);

		this._checkPopupSpaceAndPosition(pp, n);
		this._shallSyncPopupPosition = false;

		var pptop = jqpp.offset()!.top;

		pp.style.display = 'none';
		pp.style.visibility = '';

		if (jqn.offset()!.top > pptop)
			this.slideDown_(pp, 'b');
		else
			this.slideDown_(pp);

		this._fixFfWhileBothScrollbar(pp, pp2);

		if (!this._shadow)
			this._shadow = new zk.eff.Shadow(pp,
				{left: -4, right: 4, top: -2, bottom: 3});

		if (opts && opts.sendOnOpen)
			this.fire('onOpen', {open: true, value: inp!.value}, {rtags: {onOpen: 1}});

		//add extra CSS class for easy customize
		var openClass = this.$s('open');
		jqn.addClass(openClass);
		jqpp.addClass(openClass);
	}

	/** @internal */
	_getPopupSize(pp: HTMLElement, pp2?: HTMLElement): PopupSize {
		var ppofs = this.getPopupSize_(pp);
		pp.style.width = ppofs[0];
		pp.style.height = 'auto';

		if (pp2) pp2.style.width = pp2.style.height = 'auto';

		// B50-ZK-859: need to carry out min size here
		if (this.presize_())
			ppofs = this.getPopupSize_(pp);
		return ppofs;
	}

	/** @internal */
	_checkPopupSpaceAndPosition(pp: HTMLElement, inp: HTMLElement): void {
		//B80-ZK-3051
		//check the popup space before position()
		var $pp = zk(pp),
			ppHeight = $pp.dimension().height,
			ppWidth = $pp.dimension().width,
			inpDim = zk(inp).dimension(true),
			inpTop = inpDim.top,
			inpLeft = inpDim.left,
			inpHeight = inpDim.height,
			btn = this.$n('btn'),
			inpWidth = inpDim.width - (btn ? btn.offsetWidth : 0),
			screenX = jq.innerX(),
			screenY = jq.innerY(),
			screenHeight = jq.innerHeight(),
			screenWidth = jq.innerWidth(),
			hPosition = 'start',
			vPosition = 'after',
			opts: zk.PositionOptions | undefined;

		if (screenX + screenWidth - inpLeft > ppWidth) {
			hPosition = 'start';
		} else if (inpLeft + inpWidth - screenX > ppWidth) {
			hPosition = 'end';
		} else {
			opts = {overflow: true};
		}
		if (screenY + screenHeight - inpTop - inpHeight > ppHeight) {
			vPosition = 'after';
		} else if (inpTop - screenY > ppHeight) {
			vPosition = 'before';
		} else {
			opts = {overflow: true};
		}

		$pp.position(inp, vPosition + '_' + hPosition, opts);
	}

	/** @internal */
	_fixFfWhileBothScrollbar(pp: HTMLElement, pp2?: HTMLElement & Partial<Pick<HTMLTableElement, 'rows'>>): void {
		//FF issue:
		//If both horz and vert scrollbar are visible:
		//a row might be hidden by the horz bar.
		if (zk.gecko) {
			var rows = pp2 ? pp2.rows : undefined;
			if (rows) {
				var gap = pp.offsetHeight - pp.clientHeight;
				if (gap > 10 && pp.offsetHeight < 150) { //scrollbar
					var hgh = 0;
					for (var j = rows.length; j--;)
						hgh += rows[j].offsetHeight;
					pp.style.height = jq.px0((hgh + 20));
						//add the height of scrollbar (18 is an experimental number)
				}
			}
		}
	}

	/** @internal */
	_checkPopupPosition(): boolean {
		var pp = this.getPopupNode_(),
			$pp = zk(pp),
			inp = this.getInputNode(),
			ppDim = $pp.dimension(true),
			inpDim = zk(inp).dimension(true),
			ppBottom = ppDim.top + ppDim.height,
			ppRight = ppDim.left + ppDim.width,
			ppRelativeBottom = ppBottom - $pp.scrollOffset()[1],
			inpBottom = inpDim.top + inpDim.height,
			inpRight = inpDim.left + inpDim.width;

		if (ppRelativeBottom >= jq.innerHeight()
			|| (ppDim.top < inpDim.top && ppBottom < inpDim.top)
			|| ppDim.left < inpRight
			&& ppRight > inpDim.left
			&& ppBottom > inpDim.top
			&& ppDim.top < inpBottom
		) {
			return this._shallSyncPopupPosition = true;
		}
		return false;
	}

	/**
	 * Called before the popup is measured, for a subclass whose popup has a minimum
	 * flex size (`hflex`/`vflex` = `min`) to compute it. Calling `super` is not needed.
	 * @returns `true` if the size is affected, so the popup size is queried again.
	 * @defaultValue `false`
	 * @protected
	 */
	presize_(): boolean {
		return false;
	}

	/**
	 * Slides down the drop-down list. Override it to change the animation.
	 * @param pp - the DOM element of the drop-down list.
	 * @param anchor - where the list slides from; `'b'` slides it up from the bottom
	 * (it is used when the list is above the input).
	 * @defaultValue `zk(pp).slideDown(this, {afterAnima, duration: 100, anchor})`, where
	 * `afterAnima` syncs the shadow.
	 * @protected
	 * @since 5.0.4
	 */
	slideDown_(pp: HTMLElement, anchor?: string): void {
		zk(pp).slideDown(this, {afterAnima: this._afterSlideDown, duration: 100, anchor: anchor});
	}

	/**
	 * Slides up the drop-down list. Override it to change the animation.
	 * @param pp - the DOM element of the drop-down list.
	 * @defaultValue `pp.style.display = "none";`<br/>
	 * In other words, it just hides it without any animation effect.
	 * @protected
	 * @since 5.0.4
	 */
	slideUp_(pp: HTMLElement): void {
		pp.style.display = 'none';
	}

	/**
	 * Re-syncs the shadow of the popup when it is open (needed only when the
	 * browser lacks CSS3).
	 * @param opts - the options passed by `zsync`.
	 */
	override zsync(opts?: zk.Object): void {
		super.zsync(opts);
		if (!zk.css3 && this.isOpen() && this._shadow)
			this._shadow.sync();
	}

	/** @internal */
	_afterSlideDown(n: HTMLElement): void {
		if (!this.desktop) {
			//Bug 3035847: close (called by unbind) won't remove popup when animating
			zk(n).undoVParent(); //no need to fire onVParent since it will be removed
			jq(n).remove();
		}
		if (this._shadow) this._shadow.sync();
	}

	/**
	 * Returns the DOM element of the popup. Override it if the popup is not
	 * `-pp` (and `-cave` for the inner one).
	 *
	 * ComboWidget assumes there is at least one popup, returned by
	 * `getPopupNode_()`, and there might be an inner DOM element returned by
	 * `getPopupNode_(true)`.
	 * @param inner - whether to return the inner popup.
	 * @returns the popup, or `undefined` if it is not rendered.
	 * @defaultValue `inner ? this.$n("cave") : this.$n("pp")`.
	 * @protected
	 * @since 5.0.4
	 */
	getPopupNode_(inner?: boolean): HTMLElement | undefined {
		return inner ? this.$n('cave') : this.$n('pp');
	}

	/**
	 * Closes the list of combo items ({@link Comboitem}) if it was dropped down.
	 *
	 * It does nothing if the popup is not open, and it retries later if the popup
	 * is animating.
	 * @param opts - `focus` moves the focus to the input, `sendOnOpen` sends `onOpen`
	 * (`open: false` and the current input value) to the server.
	 */
	close(opts?: Record<string, unknown>): void {
		if (!this._open) return;
		if (this._inplace) this._inplaceIgnore = false;
		var self = this;
		// ZK-2192: Only need to determine if popup is animating
		if (jq(this.getPopupNode_()).is(':animated')) {
			setTimeout(function () {if (self.desktop) self.close(opts);}, 50);
			return;
		}
		this._open = false;
		if (opts && opts.focus) {
			this.focus();
		}

		var pp = this.getPopupNode_();
		if (!pp) return;

		this.setFloating_(false);
		zWatch.fireDown('onHide', this);
		this.slideUp_(pp);

		zk.afterAnimate(function () {
			zk(pp).undoVParent();
			zWatch.fireDown('onVParent', self);
		}, -1);

		if (this._shadow) {
			this._shadow.destroy();
			this._shadow = undefined;
		}

		if (opts && opts.sendOnOpen)
			this.fire('onOpen', {open: false, value: this.getInputNode()!.value}, {rtags: {onOpen: 1}});

		var openClass = this.$s('open');
		jq(this.$n()).removeClass(openClass);
		jq(pp).removeClass(openClass);
	}

	/** @internal */
	_fixsz(ppofs: PopupSize): void {
		var pp = this.getPopupNode_();
		if (!pp) return;

		var pp2 = this.getPopupNode_(true);
		if (ppofs[1] == 'auto' && pp.offsetHeight > 350) {
			pp.style.height = '350px';
		} else if (pp.offsetHeight < 10) {
			// B65-ZK-2021: Only need to manually sync shadow when there is no item matched.
			if (this._shadow)
				this._shadow.sync();
		}

		var cb = this.$n()!,
			i: string | undefined;
		if (i = this.getPopupWidth()) {
			if (i.endsWith('%')) {
				pp.style.width = jq.px0(cb.offsetWidth * parseFloat(i) / 100.0);
			} else {
				pp.style.width = i;
			}
			return;
		}

		if (ppofs[0] == 'auto') {
			if (pp.offsetWidth <= cb.offsetWidth) {
				pp.style.width = jq.px0(zk(pp).revisedWidth(cb.offsetWidth));
				if (pp2) pp2.style.width = '100%';
					//Note: we have to set width to auto and then 100%
					//Otherwise, the width is too wide in IE
			} else {
				var wd = jq.innerWidth() - 20;
				if (wd < cb.offsetWidth) wd = cb.offsetWidth;
				if (pp.offsetWidth > wd) pp.style.width = jq.px0(wd);
			}
		}
	}

	/**
	 * Called when the down key is pressed in the input (without the Alt key). It
	 * opens the popup (sending `onOpen`) if {@link isAutodrop} is `true` and the popup
	 * is closed.
	 * @param evt - the key event.
	 * @protected
	 */
	dnPressed_(evt: zk.Event): void {
		this._handleAutodrop(evt);
	}

	/**
	 * Called when the up key is pressed in the input (without the Alt key). Same as
	 * {@link dnPressed_}.
	 * @param evt - the key event.
	 * @protected
	 */
	upPressed_(evt: zk.Event): void {
		this._handleAutodrop(evt);
	}

	/**
	 * Called when a key is pressed in the input that no other handler took: not Up
	 * or Down, not Tab, not Alt+Up/Down, and not Enter or Escape while the popup is
	 * open. Does nothing by default.
	 * @param evt - the key event.
	 * @protected
	 */
	otherPressed_(evt: zk.Event): void {
		// empty on purpose
	}

	/** @internal */
	_handleAutodrop(evt: zk.Event): void {
		if (!evt.altKey && this._autodrop && !this._open) {
			this.open({sendOnOpen: true});
		}
	}

	/**
	 * Called when the user presses enter while the popup is open and this widget has
	 * the focus ({@link focus}). It closes the popup (sending `onOpen`), sends
	 * the changed value and stops the event.
	 * @param evt - the widget event.
	 * The original DOM event and target can be retrieved by {@link zk.Event.domEvent}
	 * and {@link zk.Event.domTarget}
	 * @see {@link close}
	 * @protected
	 */
	enterPressed_(evt: zk.Event): void {
		this.close({sendOnOpen: true});
		this.updateChange_();
		evt.stop();
	}

	/**
	 * Called when the user presses the escape key while the popup is open and this
	 * widget has the focus ({@link focus}). It closes the popup (sending `onOpen`)
	 * and stops the event.
	 * @param evt - the widget event.
	 * The original DOM event and target can be retrieved by {@link zk.Event.domEvent}
	 * and {@link zk.Event.domTarget}
	 * @see {@link close}
	 * @protected
	 */
	escPressed_(evt: zk.Event): void {
		this.close({sendOnOpen: true});
		evt.stop();
	}

	/**
	 * Returns the size the popup should take, if the subclass knows it.
	 * @param pp - the DOM element of the popup.
	 * @returns `[width, height]`; `'auto'` for a side that is not specified.
	 * @defaultValue `['auto', 'auto']`
	 * @protected
	 */
	getPopupSize_(pp: HTMLElement): PopupSize {
		return ['auto', 'auto'];
	}

	/**
	 * Called by {@link redraw_} to render the popup, as the last child of the root
	 * element. The popup must be `id="uuid-pp"` and hidden at first.
	 * @param out - an array of HTML fragments.
	 * @defaultValue does nothing
	 * @protected
	 */
	redrawpp_(out: string[]): void {
		// empty on purpose
	}

	override afterKeyDown_(evt: zk.Event, simulated?: boolean): boolean {
		if (!simulated && this._inplace)
			jq(this.$n_()).toggleClass(this.getInplaceCSS(), evt.keyCode == 13);

		return super.afterKeyDown_(evt, simulated);
	}

	/** @internal */
	_dnInputOpen(): void {
		if (this._autodrop && !this._open)
			this.open({sendOnOpen: true});
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		var btn: HTMLElement | undefined;

		if (btn = this.$n('btn')) {
			this.domListen_(btn, 'onClick', '_doBtnClick');
			if (this._inplace) this.domListen_(btn, 'onMouseDown', '_doBtnMouseDown');
		}

		this.domListen_(this.$n('real')!, 'onInput', '_dnInputOpen');

		zWatch.listen({onSize: this, onFloatUp: this, onResponse: this, onScroll: this});
		if (!zk.css3) jq.onzsync(this);
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		this.close();

		var btn = this.$n('btn');
		if (btn) {
			this.domUnlisten_(btn, 'onClick', '_doBtnClick');
			if (this._inplace) this.domUnlisten_(btn, 'onMouseDown', '_doBtnMouseDown');
		}

		zWatch.unlisten({onSize: this, onFloatUp: this, onResponse: this, onScroll: this});
		if (!zk.css3) jq.unzsync(this);

		this.domUnlisten_(this.$n('real')!, 'onInput', '_dnInputOpen');

		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Returns whether this widget is rendered in the rounded mold.
	 * @returns always `true`.
	 */
	override inRoundedMold(): boolean {
		return true;
	}

	/** @internal */
	_doBtnClick(evt: zk.Event): void {
		this._inplaceIgnore = false;
		if (!this._buttonVisible) return;
		// ZK-2192: Only need to determine if popup is animating
		if (!this._disabled && !jq(this.getPopupNode_()).is(':animated')) {
			if (this._open) this.close({focus: zul.inp.InputCtrl.isPreservedFocus(this), sendOnOpen: true});
			else this.open({focus: zul.inp.InputCtrl.isPreservedFocus(this), sendOnOpen: true});
		}
		if (zk.ios) { //Bug ZK-1313: keep window offset information before virtual keyboard opened on ipad
			this._windowX = window.pageXOffset;
			this._windowY = window.pageYOffset;
		}
		// Bug ZK-2544, B70-ZK-2849
		evt.stop((this._open ? {propagation: 1 as unknown as boolean} : undefined));
	}

	/** @internal */
	_doBtnMouseDown(evt: zk.Event): void {
		this._inplaceIgnore = true;
	}

	override doKeyDown_(evt: zk.Event): void {
		if (!this._disabled) {
			this._doKeyDown(evt);
			if (!evt.stopped)
				super.doKeyDown_(evt);
		}
	}

	override doKeyUp_(evt: zk.Event): void {
		this._updateValue();
		super.doKeyUp_(evt);
	}

	override doClick_(evt: zk.Event, popupOnly?: boolean): void {
		if (!this._disabled) {
			if (evt.domTarget == this.getPopupNode_())
				this.close({
					focus: zul.inp.InputCtrl.isPreservedFocus(this),
					sendOnOpen: true
				});
			else if (this._readonly && !this.isOpen() && this._buttonVisible)
				this.open({
					focus: zul.inp.InputCtrl.isPreservedFocus(this),
					sendOnOpen: true
				});
			super.doClick_(evt, popupOnly);
		}
	}

	/** @internal */
	_doKeyDown(evt: zk.Event): void {
		var keyCode = evt.keyCode,
			bOpen = this._open;
			// Bug ZK-475, ZK-3635
		if (evt.target == this && keyCode == 9) { //TAB or SHIFT-TAB
			if (bOpen)
				this.close({sendOnOpen: true});
			return;
		}

		if (evt.altKey && (keyCode == 38 || keyCode == 40)) {//UP/DN
			if (bOpen) this.close({sendOnOpen: true});
			else this.open({sendOnOpen: true});

			//FF: if we eat UP/DN, Alt+UP degenerate to Alt (select menubar)
			var opts = {propagation: true};
			evt.stop(opts);
			return;
		}

		//Request 1537962: better responsive
		if (bOpen && (keyCode == 13 || keyCode == 27)) { //ENTER or ESC
			if (keyCode == 13) this.enterPressed_(evt);
			else this.escPressed_(evt);
			return;
		}

		if (keyCode == 38) this.upPressed_(evt);
		else if (keyCode == 40) this.dnPressed_(evt);
		else this.otherPressed_(evt);
	}

	/* B65-ZK-2021: Too many unnecessary shadow sync calls.
	onChildAdded_: _zkf = function (child) {
		if (this._shadow) this._shadow.sync();
	},
	onChildRemoved_: _zkf,
	onChildVisible_: _zkf,
	*/
	
	override shallHtmlAutocompleteOff_(): boolean {
		return !this.hasCustomHtmlAutocomplete_();
	}

	/**
	 * Renders the HTML of this widget (it is the `$redraw` of the class): the root
	 * `span`, the input, the button and, through {@link redrawpp_}, the popup.
	 * @param out - an array of HTML fragments.
	 * @internal
	 */
	redraw_(out: string[]): void {
		var uuidHTML = this.uuid,
			isButtonVisible = this._buttonVisible;

		// aria-controls is a required property of role="combobox" and must sit on the combobox
		// element, not the inner input.
		out.push('<span', this.domAttrs_({text: true, tabindex: true}),
			' role="combobox" aria-expanded="false" aria-controls="', uuidHTML, '-pp"',
			' aria-owns="', uuidHTML, '-pp" aria-haspopup="dialog"><input id="',
			uuidHTML, '-real" class="', this.$s('input'));

		if (!isButtonVisible)
			out.push(' ', this.$s('input-full'));

		out.push('"', this.shallHtmlAutocompleteOff_() ? ' autocomplete="off"' : '',
			' aria-autocomplete="none" aria-controls="', uuidHTML, '-pp"',
			/*safe*/ this.textAttrs_(), '/><a id="', uuidHTML, '-btn" tabindex="-1" role="button" aria-label="', /*safe*/ msgzul.PANEL_EXPAND, '" class="',
			this.$s('button'));

		if (!isButtonVisible)
			out.push(' ', this.$s('disabled'));

		out.push('" aria-hidden="true"><i id="', /*safe*/ uuidHTML, '-icon" class="', this.$s('icon'), ' ', /*safe*/ this.getIconSclass()!, '"></i></a>');

		this.redrawpp_(out);

		out.push('</span>');
	}

	static $redraw = ComboWidget.prototype.redraw_;
}