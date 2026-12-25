/* Popup.ts

	Purpose:

	Description:

	History:
		Wed Dec 17 19:15:59     2008, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/

// zul.menu.Menupopup.prototype.open passes an HTMLAnchorElement
/** The reference of a popup: a widget, an element, or the UUID of a widget. */
export type Ref = zk.Widget | HTMLElement | string;
/** The options of {@link zul.wgt.Popup.open} and {@link zul.wgt.Popup.close}. */
export interface PopupOptions extends zk.PositionOptions {
	/** Whether to focus the first item when it opens; honored by Menupopup only. */
	focusFirst?: boolean;
	/** Whether to send `onOpen` to the server when it opens or closes. */
	sendOnOpen?: boolean;
	/** The type; `"toggle"` keeps it open when its trigger is clicked again. */
	type?: string;
	/** Whether not to show the mask that hides the popup while waiting for `onOpen`. */
	disableMask?: boolean;
	which?: number; // See the usage of `Popup.prototype.open` in `zul.Widget`.
	/** Whether to only hide the popup when it closes, to reopen it later. */
	keepVisible?: boolean;
}
// Offset can be null in zul.inp.Errorbox.prototype.getPositionArgs_
/** The arguments of {@link zul.wgt.Popup.open}: reference, offset, position, options. */
export type PositionArgs = [
	Ref | undefined,
	zk.Offset | undefined,
	string | undefined,
	PopupOptions | undefined
]
/** The dimension to position against and the position, resolved from the arguments. */
export interface PositionInfo {
	dim?: zk.Dimension;
	pos?: string;
}

/**
 * A container that is displayed as a popup.
 * The popup window does not have any special frame.
 * Popups can be displayed when an element is clicked by assigning
 * the id of the popup to either the {@link zul.Widget.setPopup},
 * {@link zul.Widget.setContext} or {@link zul.Widget.setTooltip} attribute of the
 * element.
 *
 * It is invisible until opened, and closes when the user clicks outside it.
 *
 * @defaultValue {@link getZclass}: z-popup.
 */
@zk.WrapClass('zul.wgt.Popup')
export class Popup extends zul.Widget {
	/** @internal */
	override _visible = false;
	/** @internal */
	_fakeParent?: zk.Widget;
	mask?: zk.eff.Mask;
	/** @internal */
	_openInfo?: PositionArgs;
	/** @internal */
	_adjustLeft?: number;
	/** @internal */
	_adjustTop?: number;
	/** @internal */
	_shallToggle?: boolean;
	/** @internal */
	_keepVisible?: boolean;
	/** @internal */
	_stackup?: HTMLIFrameElement;

	/**
	 * Returns whether the popup is open, i.e., visible.
	 * @returns whether the popup is visible
	 */
	isOpen(): boolean {
		return this.isVisible();
	}

	/**
	 * Opens the popup with the given arguments; a delegator of {@link open} for the
	 * stateless mode. If the widget is not mounted yet, it waits until it is.
	 * @param open - the arguments of {@link open}: `[ref, offset, position, opts]`
	 * @returns this widget
	 */
	setOpen(open: PositionArgs): this {
		if (this.desktop || this.z_rod) {
			this.open(...open);
		} else {
			zk.afterMount(() => {
				if (this.desktop || this.z_rod) {// just in case if removed.
					this.open(...open);
				}
			});
		}
		return this;
	}

	/**
	 * Closes the popup when `close` equals {@link isOpen} (it delegates to
	 * {@link close}, for the stateless mode); otherwise nothing happens. If the widget
	 * is not mounted yet, it waits until it is.
	 * @param close - compared with {@link isOpen} as described above
	 * @returns this widget
	 */
	setClose(close: boolean): this {
		if (close != this.isOpen()) return this;
		if (this.desktop || this.z_rod) {
			this.close();
		} else {
			zk.afterMount(() => {
				if (this.desktop || this.z_rod) {
					this.close();
				}
			});
		}
		return this;
	}

	/**
	 * Opens the popup.
	 *
	 * Note: the ref with the position parameter is prior to the offset parameter,
	 * if any.
	 * @param ref - the referred widget or its uuid
	 * @param offset - the offset of x and y
	 * @param position - Possible values for the position attribute are:
	 * - `before_start`: the popup appears above the anchor, aligned to the left
	 * - `before_center`: above the anchor, aligned to the center
	 * - `before_end`: above the anchor, aligned to the right
	 * - `after_start`: below the anchor, aligned to the left
	 * - `after_center`: below the anchor, aligned to the center
	 * - `after_end`: below the anchor, aligned to the right
	 * - `start_before`: to the left of the anchor, aligned to the top
	 * - `start_center`: to the left of the anchor, aligned to the middle
	 * - `start_after`: to the left of the anchor, aligned to the bottom
	 * - `end_before`: to the right of the anchor, aligned to the top
	 * - `end_center`: to the right of the anchor, aligned to the middle
	 * - `end_after`: to the right of the anchor, aligned to the bottom
	 * - `overlap` / `top_left`: overlaps the anchor, aligned at top-left
	 * - `top_center`: overlaps the anchor, aligned at top-center
	 * - `overlap_end` / `top_right`: overlaps the anchor, aligned at top-right
	 * - `middle_left`: overlaps the anchor, aligned at middle-left
	 * - `middle_center`: overlaps the anchor, aligned at middle-center
	 * - `middle_right`: overlaps the anchor, aligned at middle-right
	 * - `overlap_before` / `bottom_left`: overlaps the anchor, aligned at bottom-left
	 * - `bottom_center`: overlaps the anchor, aligned at bottom-center
	 * - `overlap_after` / `bottom_right`: overlaps the anchor, aligned at bottom-right
	 * - `at_pointer`: the upper-left corner is aligned with the mouse cursor
	 * - `after_pointer`: the top is aligned with the bottom of the mouse cursor, and
	 *   the left side at the horizontal position of the mouse cursor
	 * @param opts - if `opts.sendOnOpen` exists, it will fire onOpen event. If
	 * `opts.disableMask` exists, it will not show the mask that hides the popup while
	 * waiting for the response of `onOpen`. If `opts.overflow` exists, it allows the
	 * popup to appear out of the screen range. If `opts.dodgeRef` exists, it will
	 * avoid covering the reference element. `opts.type` set to `"toggle"` keeps it open
	 * when its trigger is clicked again, and `opts.focusFirst` is honored by
	 * Menupopup only.
	 */
	open(ref?: Ref, offset?: zk.Offset, position?: string, opts?: PopupOptions): void {
		this._fakeParent = zk.$(ref);
		this._fakeParent?.listen({'onUnbindNow': this.proxy(this._fakeParentOnUnbind)});
		var posInfo = this._posInfo(ref, offset, position),
			node = this.$n(),
			$n = jq(node);

		// the top is depend on children's height, if child will re-size after onSize/onShow,
		// popup need to re-position top after children height has calculated.
		// B50-ZK-391
		// should keep openInfo each time,
		// maybe have to reposition in onResponse if the child changed with onOpen event,
		if (arguments.length != 0) //do not update _openInfo when just call open()
			this._openInfo = arguments as unknown as PositionArgs;

		//F70-ZK-2007: Check if it is toggle type.
		this._shallToggle = opts && opts.type == 'toggle';

		$n.css({position: 'absolute'}).zk.makeVParent();

		// F70-ZK-2007: Fire to all the widgets that listen onVParent.
		zWatch.fire('onVParent', this);

		if (posInfo)
			$n.zk.position(posInfo.dim, posInfo.pos, opts);

		this.setFloating_(true); // B50-ZK-280: setFloating_ first
		this.setTopmost();
		this.openAnima_(ref, offset, position, opts);
	}

	/**
	 * The effect for opening the popup. Override this function to provide
	 * opening effect. afterOpenAnima_ needs to be called after the effect.
	 * The default one shows the popup at once.
	 * @param ref - the referred widget
	 * @param offset - the offset of x and y
	 * @param position - the position, see {@link open}
	 * @param opts - the options, see {@link open}
	 * @protected
	 * @since 6.0.1
	 */
	openAnima_(ref?: Ref, offset?: zk.Offset, position?: string, opts?: PopupOptions): void {
		this.afterOpenAnima_(ref, offset, position, opts);
	}

	/**
	 * The handling after the opening effect of popup: it shows the popup, places it
	 * again, adds the stackup if {@link shallStackup_}, and sends `onOpen` if
	 * `opts.sendOnOpen`. A subclass overriding {@link openAnima_} must call it when
	 * the effect ends.
	 * @param ref - the referred widget
	 * @param _offset - not used
	 * @param _position - not used
	 * @param opts - the options, see {@link open}
	 * @protected
	 * @since 6.0.1
	 */
	afterOpenAnima_(ref?: Ref, _offset?: zk.Offset, _position?: string, opts?: PopupOptions): void {
		var node = this.$n(),
			sendOnOpen = opts && opts.sendOnOpen;
		// B85-ZK-3606: for adjusting popup position
		// B86-ZK-4030: because afterSize, in setVisible would use the this._adjustLeft property.
		ref = zk.Widget.$(ref); // just in case, if ref is not a kind of zul.Widget.
		this._adjustOffsets(ref);
		this.setVisible(true);
		if ((!opts || !opts.disableMask) && this.isListen('onOpen', {asapOnly: true})) {
			//Racing? Previous onResponse has not been fired and user triggers open again
			if (this.mask) this.mask.destroy();

			//ZK-2775, only trigger open() with doClick_ will set sendOnOpen to true
			if (sendOnOpen) {
				// use a progress bar to hide the popup
				this.mask = new zk.eff.Mask({
					id: this.uuid + '-mask',
					anchor: node
				});
				// register onResponse to remove the progress bar after receiving
				// the response from server.
				zWatch.listen({onResponse: this});
			}
		}

		// resync position if the content is not calculated. Bug ZK-2257
		const openInfo = this._openInfo;
		if (openInfo) {
			this.position(...openInfo);
			this._adjustOffsets(ref);
		}
		// B30-1819264 : should skip null
		if (this.shallStackup_() && node) {
			if (!this._stackup)
				this._stackup = jq.newStackup(node, node.id + '-stk');
			else {
				let dst: CSSStyleDeclaration, src: CSSStyleDeclaration;
				(dst = this._stackup.style).top = (src = node.style).top;
				dst.left = src.left;
				dst.zIndex = src.zIndex;
				dst.display = 'block';
			}
		}

		if (sendOnOpen) this.fire('onOpen', {open: true, reference: ref});
		//add extra CSS class for easy customize
		jq(node).addClass(this.$s('open'));
	}

	/** @internal */
	_adjustOffsets(ref?: zk.Widget): void {
		if (ref && ref.desktop && this.desktop) {
			var refDim = zk(ref).dimension(true),
				thisDim = zk(this).dimension(true);
			if (refDim && thisDim) {
				this._adjustLeft = thisDim.left - refDim.left;
				this._adjustTop = thisDim.top - refDim.top;
			}
			this._keepVisible = true;
		}
	}

	/**
	 * Returns whether to instantiate a stackup when {@link open}
	 * is called.
	 *
	 * If the derive class created its own stackup (such as creating
	 * a shadow), it shall override this method to return false.
	 * @returns whether to instantiate a stackup
	 * @protected
	 */
	shallStackup_(): boolean {
		return zk.eff.shallStackup();
	}

	/**
	 * Sets the popup position.
	 *
	 * Note: the ref with the position parameter is prior to the offset parameter,
	 * if any.
	 * @param ref - the referred widget
	 * @param offset - the offset of x and y
	 * @param position - Possible values for the position attribute refer to {@link open}.
	 * @param opts - a map of addition options. Allowed values: refer to
	 * {@link zjq.position}
	 */
	position(ref?: Ref, offset?: zk.Offset, position?: string, opts?: zk.PositionOptions): void {
		var posInfo = this._posInfo(ref, offset, position);
		if (posInfo)
			zk(this.$n()).position(posInfo.dim, posInfo.pos, opts);
	}

	/**
	 * Reset the position on scroll
	 * @internal
	 */
	_onSyncScroll(evt: zk.ZWatchController): void {
		if (evt && (!this._fakeParent || zUtl.isAncestor(evt.origin, this._fakeParent))) {
			if (this.isInView_()) {
				const args = this.getPositionArgs_();
				if (!this.isOpen() && this._keepVisible) {
					this.open(...args);
				} else {
					this.position(...args);
				}
			} else if (this.isOpen()) {
				this.close({keepVisible: true});
			}
		}
	}

	/** @internal */
	_posInfo(ref?: Ref, offset?: zk.Offset, position?: string, _opts?: PopupOptions): PositionInfo | undefined {
		var pos: string | undefined,
			dim: zk.Dimension | undefined;

		if (position) {
			if (ref) {
				if (typeof ref == 'string')
					ref = zk.Widget.$(ref);

				if (ref) {
					var refn = (ref instanceof zul.Widget) ? ref.$n() as HTMLElement | undefined : ref;
					// B65-ZK-1934: Make sure refn is not null
					if (refn) {
						pos = position;
						dim = zk(refn).dimension(true);
					} else
						return {pos: position};
				}
			} else
				return {pos: position};
		} else if (Array.isArray(offset)) {
			dim = {
				left: zk.parseInt(offset[0]), top: zk.parseInt(offset[1]),
				width: 0, height: 0
			};
		}
		if (dim) {
			// we should include margin in this case for customizing theme. (since ZK 7.0.0)
			var $n = zk(this.$n());
			dim.top += $n.sumStyles('t', jq.margins);
			dim.left += $n.sumStyles('l', jq.margins);
			return {pos: pos, dim: dim};
		}
		return undefined;
	}

	/**
	 * Removes the mask that {@link open} showed, and places the popup again; it is
	 * called when the server responds to `onOpen`.
	 */
	onResponse(): void {
		if (this.mask) this.mask.destroy();
		// B50-ZK-391: Tooltip loses "position=after_end" positioning if onOpen eventlistener added to popup
		var openInfo = this._openInfo;
		if (openInfo) {
			this.position(...openInfo);
		}
		zWatch.unlisten({onResponse: this});
		this.mask = undefined;
	}

	/**
	 * Closes this popup at the client.
	 *
	 * In most cases, the popup is closed automatically when the user
	 * clicks outside of the popup.
	 * @param opts - if `opts.sendOnOpen` exists, it will fire onOpen event; if
	 * `opts.keepVisible` exists, the popup is only hidden (it reopens when its
	 * reference scrolls back into view)
	 */
	close(opts?: PopupOptions): void {
		if (this._stackup)
			this._stackup.style.display = 'none';
		// F70-ZK-2007: Clear toggle type.
		this._shallToggle = false;

		try {
			//fix firefox, safari and ie issue
			if ((zk.ff || zk.safari) && zk.currentFocus) {
				 // Bug ZK-2922, check ancestor first.
				var n = zk.currentFocus.getInputNode ? zk.currentFocus.getInputNode() : zk.currentFocus.$n();
				if (jq.nodeName(n!, 'input')) {
					if ((zk.ff || zk.safari) && jq.isAncestor(this.$n(), n)) {
						jq(n).blur(); // trigger a missing blur event.
					}
				}
			}
		} catch (e) {
			zk.debugLog((e as Error).message || e as string);
		}

		this.closeAnima_(opts);  // Bug ZK-1124: should pass arguments to closeAnima_ function

		if (!opts || !opts.keepVisible) {
			this._keepVisible = false;
			if (this._fakeParent) {
				this._fakeParent.unlisten({'onUnbindNow': this.proxy(this._fakeParentOnUnbind)});
			}
			this._fakeParent = undefined;
		}
	}

	/**
	 * The effect for closing the popup. Override this function to provide
	 * closing effect. afterCloseAnima_ needs to be called after the effect.
	 * The default one hides the popup at once.
	 * @param opts - the options, see {@link close}
	 * @protected
	 * @since 6.0.1
	 */
	closeAnima_(opts?: PopupOptions): void {
		this.afterCloseAnima_(opts);
	}

	/**
	 * The handling after the closing effect of popup: it hides the popup and sends
	 * `onOpen` if `opts.sendOnOpen`. A subclass overriding {@link closeAnima_} must
	 * call it when the effect ends.
	 * @param opts - the options, see {@link close}
	 * @protected
	 * @since 6.0.1
	 */
	afterCloseAnima_(opts?: PopupOptions): void {
		this.setVisible(false);

		var node = this.$n()!;
		zk(node).undoVParent();
		zWatch.fireDown('onVParent', this);

		this.setFloating_(false);
		if (opts && opts.sendOnOpen)
			this.fire('onOpen', {open: false});
		jq(node).removeClass(this.$s('open'));
	}

	/**
	 * Closes the popup when the user clicks outside it (and not on the widget that
	 * opened it, if it is a `toggle` popup); it is called by the `onFloatUp` watch.
	 * @param ctl - the controller of the watch
	 * @param opts - the options of the watch
	 */
	onFloatUp(ctl: zk.ZWatchController, opts?: zk.FireOptions): void {
		this._keepVisible = false;
		if (!this.isVisible())
			return;
		var openInfo = this._openInfo;

		// F70-ZK-2007: If popup belongs to widget's ascendant then return.
		if (this._shallToggle && openInfo && opts && (
				opts.triggerByClick === undefined || (
				openInfo[3]!.which == opts.triggerByClick && zUtl.isAncestor(openInfo[0] as zk.Widget, ctl.origin)))) {
			return;
		}
		this._doFloatUp(ctl);
	}
	/** @internal */
	_fakeParentOnUnbind(): void {
		if (this._fakeParent) {
			this._fakeParent.unlisten({'onUnbindNow': this.proxy(this._fakeParentOnUnbind)});
		}
		this._fakeParent = undefined;
	}
	/** @internal */
	_doFloatUp(ctl: zk.ZWatchController): void {
		if (!this.isVisible())
			return;
		var wgt: zk.Widget | undefined = ctl.origin as zk.Widget | undefined;
		for (var floatFound = false; wgt; wgt = wgt.parent) {
			if (wgt == this) {
				if (!floatFound)
					this.setTopmost();
				return;
			}
			if (wgt == this.parent && wgt.ignoreDescendantFloatUp_(this))
				return;
			floatFound = floatFound || wgt.isFloating_();
		}
		this.close({sendOnOpen: true});
	}

	// ZK-2990: should also change the zIndex of the stackup of the widget
	override setFloatZIndex_(floatZIndex: HTMLElement, zi: number): void {
		super.setFloatZIndex_(floatZIndex, zi);
		if (this._stackup) {
			this._stackup.style.zIndex = zi as unknown as string;
		}
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		zWatch.listen({onFloatUp: this, onShow: this, afterSize: this, _onSyncScroll: this});
		this.setFloating_(true);
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		zk(this.$n()).undoVParent(); //Bug 3079480
		if (this._stackup) {
			jq(this._stackup).remove();
			this._stackup = undefined;
		}
		if (this._openInfo)
			this._openInfo = undefined;
		this._shallToggle = undefined;
		zWatch.unlisten({onFloatUp: this, onShow: this, afterSize: this, _onSyncScroll: this});
		this.setFloating_(false);
		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Places the popup again after its size changed.
	 */
	afterSize(): void {
		this.reposition();
	}

	/**
	 * Reposition popup: places it again at the arguments of the last {@link open}, or
	 * beside its reference if it still has one.
	 * @since 8.0.3
	 */
	reposition(): void {
		if (this._fakeParent) {
			// B85-ZK-3606: reposition based on the current position of the item
			this.position(...this.getPositionArgs_());
		} else {
			var openInfo = this._openInfo;
			//once opened
			if (openInfo) {
				//openInfo: ref, offset, position, opts
				var posInfo = this._posInfo(openInfo[0], openInfo[1], openInfo[2]);
				if (posInfo)
					jq(this.$n()).zk.position(posInfo.dim, posInfo.pos, openInfo[3]);
			}
		}
	}

	/**
	 * Notifies the children first, so that their size is known; it is called by the
	 * `onShow` watch.
	 * @param ctl - the controller of the watch
	 */
	onShow(ctl: zk.ZWatchController): void {
		//bug 3034505: call children's onShow to calculate the height first
		ctl.fire(this.firstChild);
		zk(this).redoCSS(-1, {'fixFontIcon': true});
	}

	/**
	 * Sets the height, and notifies the descendants that they are shown again.
	 * @param height - the height, a CSS length
	 * @returns this widget
	 */
	override setHeight(height?: string): this {
		super.setHeight(height);
		if (this.desktop)
			zUtl.fireShown(this);
		return this;
	}

	/**
	 * Sets the width, and notifies the descendants that they are shown again.
	 * @param width - the width, a CSS length
	 * @returns this widget
	 */
	override setWidth(width?: string): this {
		super.setWidth(width);
		if (this.desktop)
			zWatch.fireDown('onShow', this);
		return this;
	}

	/**
	 * Appends the HTML before the children; empty on purpose.
	 * @param _out - the buffer
	 * @protected
	 */
	prologHTML_(_out: string[]): void {
		// empty on purpose
	}

	/**
	 * Appends the HTML after the children; empty on purpose.
	 * @param _out - the buffer
	 * @protected
	 */
	epilogHTML_(_out: string[]): void {
		// empty on purpose
	}

	/**
	 * Returns whether the reference widget is scrolled into view; `false` if the popup
	 * has no reference.
	 * @returns whether the reference is in view
	 * @protected
	 */
	isInView_(): boolean {
		return this._fakeParent ? zk(this._fakeParent).isRealScrollIntoView(true) : false;
	}

	/**
	 * Returns the arguments to place the popup again, following the reference widget
	 * (with the offsets recorded when it opened).
	 * @returns `[ref, offset, position, opts]`, see {@link open}
	 * @protected
	 */
	getPositionArgs_(): PositionArgs {
		var p = this._fakeParent, dim = zk(p).dimension(true);
		return [p, [dim.left + this._adjustLeft!, dim.top + this._adjustTop!], undefined, {dodgeRef: false}];
	}
}