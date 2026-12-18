/* Confirmpopup.ts

        Purpose:
                
        Description:
                
        History:
                Mon May 11 15:04:18 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/

/**
 * An inline confirmation popup: a {@link zul.wgt.Popup} anchored at its trigger, with
 * a message and the OK and Cancel buttons.
 *
 * `onOK` is sent when the user chooses OK; every other way of closing it (Cancel,
 * Escape, a click outside, or a call to {@link close}) sends `onCancel` once.
 * @defaultValue {@link getZclass}: "z-confirmpopup".
 */
@zk.WrapClass('zul.wgt.Confirmpopup')
export class Confirmpopup extends zul.wgt.Popup {
	/** @internal */ _title?: string;
	/** @internal */ _message?: string;
	/** @internal */ _iconSclass = 'z-icon-exclamation-triangle';
	/** @internal */ _severity = 'warning';
	/** @internal */ _placement = 'top';
	/** @internal */ _defaultFocus = 'ok';
	/** @internal */ _focusTimerId?: number;
	/** @internal */ _restoreFocusTimerId?: number;
	/** @internal */ _arrowTimerId?: number;
	/** @internal */ _prevFocus?: HTMLElement;
	/** @internal */ _okFired = false;
	/** @internal */ _cancelFired = false;
	/** @internal */ _refNode?: HTMLElement;

	/**
	 * Returns the optional title row shown above the message body.
	 * @returns the title, or `undefined` if it is not set
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getTitle(): string | undefined { return this._title; }
	/**
	 * Sets the optional title row shown above the message body.
	 * The popup is rerendered, after it is closed if it is open.
	 * @param title - the title text; null or an empty string clears it (the
	 * popup renders with no title row)
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getTitle
	 */
	setTitle(title: string, opts?: Record<string, boolean>): this {
		const o = this._title;
		this._title = title;
		if (o !== title || opts?.force) this._rerenderOrDeferUntilClose();
		return this;
	}

	/**
	 * Returns the placement of this popup relative to the trigger element. One
	 * of "top", "bottom", "left" or "right". The arrow points from this popup
	 * toward the trigger.
	 * @returns the placement
	 * @defaultValue `"top"`.
	 */
	getPlacement(): string { return this._placement; }
	/**
	 * Sets the placement of this popup relative to the trigger element.
	 * An open popup is anchored again at once.
	 * @param placement - one of `"top"`, `"bottom"`, `"left"` or `"right"`
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getPlacement
	 */
	setPlacement(placement: string, opts?: Record<string, boolean>): this {
		const o = this._placement;
		this._placement = placement;
		if (o !== placement || opts?.force) {
			this.updateDomClass_();
			if (this.isOpen() && this.desktop)
				this._reanchor();
		}
		return this;
	}

	/**
	 * Returns the confirmation message shown in the popup body.
	 * @returns the message, or `undefined` if it is not set
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getMessage(): string | undefined { return this._message; }
	/**
	 * Sets the confirmation message shown in the popup body.
	 * The popup is rerendered, after it is closed if it is open.
	 * @param message - the message text; null or an empty string clears it
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getMessage
	 */
	setMessage(message: string, opts?: Record<string, boolean>): this {
		const o = this._message;
		this._message = message;
		if (o !== message || opts?.force) this._rerenderOrDeferUntilClose();
		return this;
	}

	/**
	 * Returns the icon CSS class shown beside the message. An empty string means
	 * the icon is explicitly suppressed (no icon node is rendered).
	 * @returns the icon CSS class
	 * @defaultValue `"z-icon-exclamation-triangle"`.
	 */
	getIconSclass(): string { return this._iconSclass; }
	/**
	 * Sets the icon CSS class. null restores the default
	 * (`z-icon-exclamation-triangle`); an empty string explicitly suppresses the
	 * icon (the popup renders with no icon node); any other value is used as the
	 * icon's CSS class. The popup is rerendered, after it is closed if it is open.
	 * @param iconSclass - the icon CSS class; null restores the default, an empty
	 * string suppresses the icon
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getIconSclass
	 */
	setIconSclass(iconSclass: string, opts?: Record<string, boolean>): this {
		if (iconSclass == null) iconSclass = 'z-icon-exclamation-triangle';
		const o = this._iconSclass;
		this._iconSclass = iconSclass;
		if (o !== iconSclass || opts?.force) this._rerenderOrDeferUntilClose();
		return this;
	}

	/** @internal */ _pendingRerender = false;

	/**
	 * Re-render the popup, deferring while it's visible. A live rerender
	 * destroys the DOM mid-display: focus is lost (breaking the Tab trap),
	 * `_prevFocus` / `_arrowTimerId` / `_focusTimerId` get untracked because
	 * unbind_ runs between, and the popup visually flickers. When open, we
	 * stash the request and let close() drain it on the next reopen path.
	 * @internal
	 */
	_rerenderOrDeferUntilClose(): void {
		if (this.isOpen()) {
			this._pendingRerender = true;
			return;
		}
		this.rerender();
	}

	/**
	 * Returns the severity, which drives the icon/color styling of the popup. One
	 * of "info", "success", "warning", "error" or "neutral".
	 * @returns the severity
	 * @defaultValue `"warning"`.
	 */
	getSeverity(): string { return this._severity; }
	/**
	 * Sets the severity, which drives the icon/color styling of the popup. null
	 * restores the default (`warning`).
	 * @param severity - one of `"info"`, `"success"`, `"warning"`, `"error"` or
	 * `"neutral"`
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getSeverity
	 */
	setSeverity(severity: string, opts?: Record<string, boolean>): this {
		if (severity == null) severity = 'warning';
		const o = this._severity;
		this._severity = severity;
		if (o !== severity || opts?.force) this.updateDomClass_();
		return this;
	}

	/**
	 * Returns which button gets keyboard focus when the popup opens — either "ok"
	 * or "cancel". For destructive operations (severity="error"), prefer
	 * "cancel" so an accidental Enter keypress does not commit the action.
	 * @returns either `"ok"` or `"cancel"`
	 * @defaultValue `"ok"`.
	 */
	getDefaultFocus(): string { return this._defaultFocus; }
	/**
	 * Sets which button gets keyboard focus when the popup opens. Accepts "ok" or
	 * "cancel"; any other value is coerced to "ok". For destructive operations
	 * (severity="error"), prefer "cancel" so an accidental Enter keypress does
	 * not commit the action. An open popup moves the focus to that button if the
	 * focus is on the other one.
	 * @param defaultFocus - either `"ok"` or `"cancel"`
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getDefaultFocus
	 */
	setDefaultFocus(defaultFocus: string, opts?: Record<string, boolean>): this {
		if (defaultFocus !== 'ok' && defaultFocus !== 'cancel') {
			zk.error('Confirmpopup: defaultFocus must be "ok" or "cancel" — '
					+ defaultFocus + ' coerced to "ok"');
			defaultFocus = 'ok';
		}
		const o = this._defaultFocus;
		this._defaultFocus = defaultFocus;
		if ((o !== defaultFocus || opts?.force) && this.isOpen() && this.desktop) {
			var root = this.$n(), btn = this.$n(defaultFocus);
			if (btn && root && root.contains(document.activeElement)
					&& document.activeElement !== btn)
				btn.focus();
		}
		return this;
	}

	/**
	 * Returns the widget's CSS class.
	 * @returns the style class prefix
	 * @defaultValue `z-confirmpopup`.
	 */
	override getZclass(): string {
		return this._zclass == null ? 'z-confirmpopup' : this._zclass;
	}

	/**
	 * Adds the severity and placement style classes (and `open` while it is open).
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		var /*safe*/ sc = super.domClass_(no);
		if (!no || !no.zclass) {
			sc += ' ' + this.$s(this._severity);
			sc += ' ' + this.$s('placement-' + this._placement);
			// Popup.open adds the open class imperatively; re-emit it so a live updateDomClass_ does not strip it from a visible popup.
			if (this.isOpen())
				sc += ' ' + this.$s('open');
		}
		return sc;
	}

	/**
	 * Anchors the popup at the trigger element with an arrow on the
	 * `placement` side. Always overrides the incoming `position` (the
	 * server-side `Popup.open(Component)` defaults to `at_pointer`, which
	 * would detach the popup from the trigger and stop the arrow from
	 * pointing at it).
	 *
	 * Also captures the currently-focused element so close() can restore
	 * focus there — required by WCAG 2.4.3 (focus order) for any
	 * dialog/popup that steals focus.
	 * @param ref - the trigger, a widget or an element
	 * @param offset - the offset
	 * @param position - ignored; it is derived from {@link getPlacement}
	 * @param opts - the options passed to the base class
	 */
	override open(ref?: zul.wgt.Ref, offset?: zk.Offset, position?: string,
			opts?: zul.wgt.PopupOptions): void {
		// _keepVisible still set: Popup._onSyncScroll reopening after a scroll-hide; keep focus state and one-shots, reposition only.
		var reentry = this._keepVisible === true;
		// Before scheduling the timers below: _clearFocusTimer also clears _arrowTimerId, and a prior open may have left timers pending.
		this._clearFocusTimer();
		if (!reentry) {
			this._prevFocus = document.activeElement as HTMLElement | undefined;
			this._okFired = false;
			this._cancelFired = false;
		}
		this._refNode = this._resolveRefNode(ref);
		position = this._placementPosition();
		super.open(ref, offset, position, opts);
		// Next tick, as Popup.open positions partly async: re-centre the arrow on the trigger when the popup is shifted to fit the viewport.
		var arrowSelf = this;
		this._arrowTimerId = window.setTimeout(function (): void {
			arrowSelf._arrowTimerId = undefined;
			if (arrowSelf.desktop) arrowSelf._repositionArrow();
		}, 0);
		// Next tick: focus inside a still-hidden popup is a no-op in some browsers; tracked so a quick close cannot focus a stale node.
		if (!reentry) {
			var self = this;
			this._focusTimerId = window.setTimeout(function (): void {
				self._focusTimerId = undefined;
				if (!self.desktop) return;
				var btn = self.$n(self._defaultFocus);
				if (btn) btn.focus();
			}, 0);
		}
	}

	/**
	 * Closes the popup. Treats any path other than the OK button as a
	 * passive dismissal and fires `onCancel` exactly once — covers
	 * Cancel-button click, Escape key, click-outside (Popup base class
	 * auto-closes on outside click), and programmatic `close()` calls.
	 *
	 * `_cancelFired` is a sticky one-shot: it's reset to `false` only by
	 * {@link open}, never inside close itself. That matters because
	 * `Popup` base internals can re-enter `close()` during outside-click
	 * detection + transitionend cleanup — a non-sticky flag would let the
	 * second invocation fire onCancel again, including over the OK path
	 * (since the first call's reset would clear `_okFired` too).
	 * @param opts - the options; with `keepVisible` it only hides the popup (no
	 * `onCancel`, no focus restore)
	 */
	override close(opts?: zul.wgt.PopupOptions): void {
		// keepVisible = Popup._onSyncScroll hiding it while scrolled out of view: not a dismissal, so no onCancel or focus restore.
		if (opts && opts.keepVisible) {
			super.close(opts);
			return;
		}
		if (!this._okFired && !this._cancelFired) {
			this._cancelFired = true;
			this.fire('onCancel', {}, {toServer: true});
		}
		this._clearFocusTimer();
		var hadPending = this._pendingRerender;
		this._pendingRerender = false;
		const focusTarget = this._pickFocusTargetForRestore();
		this._prevFocus = undefined;
		this._refNode = undefined;
		super.close(opts);
		if (hadPending) this.rerender();
		if (focusTarget) {
			var self = this;
			this._restoreFocusTimerId = window.setTimeout(function (): void {
				self._restoreFocusTimerId = undefined;
				if (document.body.contains(focusTarget)
						&& typeof focusTarget.focus === 'function') {
					try { focusTarget.focus(); } catch (e) { /* non-focusable */ }
				}
			}, 0);
		}
	}

	/** @internal */
	_pickFocusTargetForRestore(): HTMLElement | undefined {
		// Some platforms do not focus a button on click, so activeElement at open() can be body or html: fall back to the trigger.
		const prev = this._prevFocus;
		if (prev && prev !== document.body && prev !== document.documentElement)
			return prev;
		return this._refNode;
	}

	/** @internal */
	_resolveRefNode(ref: unknown): HTMLElement | undefined {
		if (!ref) return undefined;
		if (ref instanceof HTMLElement) return ref;
		const w = zk.$(ref as Parameters<typeof zk.$>[0]);
		if (w && typeof w.$n === 'function') {
			return w.$n() ?? undefined;
		}
		return undefined;
	}

	/**
	 * Moves the arrow so its tip stays aligned with the trigger's center
	 * along the placement axis. The popup itself may have been shifted by
	 * the framework's viewport-clamp logic so it remains on-screen — the
	 * arrow follows the trigger, not the popup.
	 *
	 * Clamps within the popup's edges so the arrow can't slide off the
	 * box when the trigger is far enough away to push it past the corner.
	 *
	 * @internal
	 */
	_repositionArrow(): void {
		const root = this.$n();
		if (!root) return;
		const arrow = root.querySelector<HTMLElement>('.' + this.$s('arrow'));
		if (!arrow) return;
		const refNode = this._refNode;
		if (!refNode) {
			arrow.style.display = 'none';
			return;
		}
		arrow.style.display = '';
		arrow.style.left = '';
		arrow.style.top = '';
		const triggerRect = refNode.getBoundingClientRect(),
			popupRect = root.getBoundingClientRect();
		if (this._placement === 'top' || this._placement === 'bottom') {
			const triggerCenter = triggerRect.left + triggerRect.width / 2;
			let local = triggerCenter - popupRect.left;
			const arrowHalfWidth = arrow.offsetWidth / 2;
			local = Math.max(arrowHalfWidth, Math.min(popupRect.width - arrowHalfWidth, local));
			arrow.style.left = local + 'px';
		} else {
			const triggerCenter = triggerRect.top + triggerRect.height / 2;
			let local = triggerCenter - popupRect.top;
			const arrowHalfHeight = arrow.offsetHeight / 2;
			local = Math.max(arrowHalfHeight, Math.min(popupRect.height - arrowHalfHeight, local));
			arrow.style.top = local + 'px';
		}
	}

	/**
	 * The ZK popup position string for the current `placement`. The box is
	 * anchored on the side opposite the arrow so the arrow points back at the
	 * trigger (placement "top" → box above → arrow on the bottom edge).
	 * @internal
	 */
	_placementPosition(): string {
		switch (this._placement) {
		case 'bottom': return 'after_center';
		case 'left': return 'start_center';
		case 'right': return 'end_center';
		case 'top':
		default: return 'before_center';
		}
	}

	/**
	 * Re-anchors an already-open popup to the current `placement` and re-points
	 * its arrow. Reuses the open-time ref/offset/opts (only the position string
	 * changes) and goes through {@link Popup#position} — the same non-disruptive
	 * re-place path as `reposition()` / `_onSyncScroll`, so focus and the
	 * onOK/onCancel one-shots are left intact.
	 * @internal
	 */
	_reanchor(): void {
		const args = this.getPositionArgs_();
		if (!args) return;
		this.position(args[0], args[1], this._placementPosition(), args[3]);
		if (this._arrowTimerId !== undefined)
			clearTimeout(this._arrowTimerId);
		const self = this;
		this._arrowTimerId = window.setTimeout(function (): void {
			self._arrowTimerId = undefined;
			if (self.desktop) self._repositionArrow();
		}, 0);
	}

	/** @internal */
	_clearFocusTimer(): void {
		if (this._focusTimerId !== undefined) {
			clearTimeout(this._focusTimerId);
			this._focusTimerId = undefined;
		}
		if (this._restoreFocusTimerId !== undefined) {
			clearTimeout(this._restoreFocusTimerId);
			this._restoreFocusTimerId = undefined;
		}
		if (this._arrowTimerId !== undefined) {
			clearTimeout(this._arrowTimerId);
			this._arrowTimerId = undefined;
		}
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		var ok = this.$n('ok'), cancel = this.$n('cancel'), root = this.$n();
		if (ok) this.domListen_(ok, 'onClick', '_onOk');
		if (cancel) this.domListen_(cancel, 'onClick', '_onCancel');
		if (root) this.domListen_(root, 'onKeyDown', '_onKeyDown');
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		this._clearFocusTimer();
		var ok = this.$n('ok'), cancel = this.$n('cancel'), root = this.$n();
		if (ok) this.domUnlisten_(ok, 'onClick', '_onOk');
		if (cancel) this.domUnlisten_(cancel, 'onClick', '_onCancel');
		if (root) this.domUnlisten_(root, 'onKeyDown', '_onKeyDown');
		super.unbind_(skipper, after, keepRod);
	}

	/** @internal */
	_onKeyDown(evt: zk.Event): void {
		var ke = evt.domEvent as KeyboardEvent | undefined;
		if (!ke) return;
		if (ke.key === 'Escape') {
			this.close();
			evt.stop();
			return;
		}
		if (ke.key === 'Enter') {
			var active = document.activeElement,
				cancelBtn = this.$n('cancel'),
				okBtn = this.$n('ok');
			if (active === cancelBtn && cancelBtn) {
				(cancelBtn as HTMLButtonElement).click();
			} else if (active === okBtn && okBtn) {
				(okBtn as HTMLButtonElement).click();
			} else if (this._defaultFocus === 'cancel' && cancelBtn) {
				(cancelBtn as HTMLButtonElement).click();
			} else if (okBtn) {
				(okBtn as HTMLButtonElement).click();
			}
			evt.stop();
			return;
		}
		if (ke.key === 'Tab') {
			var ok = this.$n('ok'), cancel = this.$n('cancel');
			if (!ok || !cancel) return;
			// The mold puts cancel before ok, so the trap wraps in that DOM order whatever _defaultFocus is.
			var active = document.activeElement;
			if (!ke.shiftKey && active === ok) {
				cancel.focus();
				evt.stop();
			} else if (ke.shiftKey && active === cancel) {
				ok.focus();
				evt.stop();
			} else if (active !== ok && active !== cancel) {
				// WCAG 2.4.3 Focus Order: focus that left the buttons returns to the default one, so Tab never reaches the page under the modal.
				var dest = this._defaultFocus === 'cancel' ? cancel : ok;
				dest.focus();
				evt.stop();
			}
		}
	}

	/** @internal */
	_onOk(evt: zk.Event): void {
		evt.stop();
		// Safari may follow the synthesized Enter click with a native default-button click; _okFired (reset by open()) drops the second.
		if (this._okFired) return;
		this._okFired = true;
		this.fire('onOK', {}, {toServer: true});
		this.close();
	}
	/** @internal */
	_onCancel(evt: zk.Event): void {
		// close() fires onCancel for every non-OK dismissal, so it is not fired here.
		evt.stop();
		this.close();
	}
}
