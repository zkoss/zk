/* HtmlSelectWidget.ts

	Purpose:

	Description:

	History:
		Tue Dec 29 18:41:17 CST 2026, Created by peggypeng

Copyright (C) 2026 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * The base class of the widgets that render an HTML `select`: {@link zul.wgt.Selectbox}
 * and {@link zul.sel.Select}.
 *
 * @remarks
 * It treats the `select` and its list as one, so `onFocus` and `onBlur` are not sent when the
 * focus moves between them, as it does in a customizable list (`appearance: base-select`).
 * @since 11.0.0
 */
@zk.WrapClass('zul.HtmlSelectWidget')
export abstract class HtmlSelectWidget extends zul.Widget<HTMLSelectElement> {
	/**
	 * Binds the widget; it also listens to the focus events of the select and of its list.
	 * @see {@link zk.Widget.bind_}
	 */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		const n = this.$n_();
		this.domListen_(n, 'onFocus', 'doFocus_')
			.domListen_(n, 'onBlur', 'doBlur_')
			.domListen_(n, 'onFocusin', '_doFocusin')
			.domListen_(n, 'onFocusout', '_doFocusout');
	}

	/**
	 * Unbinds the widget; it also stops listening to the focus events started by
	 * {@link bind_}.
	 * @see {@link zk.Widget.unbind_}
	 */
	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		const n = this.$n_();
		this.domUnlisten_(n, 'onFocus', 'doFocus_')
			.domUnlisten_(n, 'onBlur', 'doBlur_')
			.domUnlisten_(n, 'onFocusin', '_doFocusin')
			.domUnlisten_(n, 'onFocusout', '_doFocusout');
		super.unbind_(skipper, after, keepRod);
	}

	/** @internal */
	_isBaseSelect(): boolean {
		return jq(this.$n_()).css('appearance') == 'base-select';
	}

	/** @internal */
	_isFocusInside(evt: zk.Event): boolean {
		return jq.isAncestor(this.$n_(), (evt.domEvent as JQuery.FocusEventBase).relatedTarget as HTMLElement);
	}

	// ZK-6411: the focus can enter or leave a base-select list without an event on the select itself
	/** @internal */
	_doFocusin(evt: zk.Event): void {
		const n = this.$n_();
		if (evt.domTarget == n) return;
		if (this._isFocusInside(evt))
			zk.currentFocus = this;
		else
			jq(n).triggerHandler('focus');
	}

	/** @internal */
	_doFocusout(evt: zk.Event): void {
		if (this._isFocusInside(evt)) return;
		const n = this.$n_();
		if (evt.domTarget != n)
			jq(n).triggerHandler('blur');
		// ZK-6411: Safari focuses the select when its list closes, so close the list first, by re-inserting the select
		if (zk.safari && zk._cfByMD && this._isBaseSelect() && jq(n).is(':open'))
			n.replaceWith(n);
	}

	/**
	 * Focuses the select if the click opened a customizable list with no item to take the
	 * focus; then calls the super method.
	 * @param evt - the widget event.
	 * @param popupOnly - passed to the super method.
	 */
	override doClick_(evt: zk.Event, popupOnly?: boolean): void {
		const n = this.$n_();
		// ZK-6411: Chrome focuses an item when a base-select list opens, and nothing if the list is empty
		if (evt.domTarget == n && this._isBaseSelect() && !jq.isAncestor(n, document.activeElement as HTMLElement)) {
			zk.Widget.mimicMouseDown_(this); // ZK-6170: a mouse press must not scroll frozen columns
			n.focus();
		}
		super.doClick_(evt, popupOnly);
	}

	/**
	 * Ignores the focus that comes back from the list to the select.
	 * @param evt - the widget event.
	 */
	override doFocus_(evt: zk.Event): void {
		if (!this._isFocusInside(evt))
			super.doFocus_(evt);
	}

	/**
	 * Ignores the blur if the focus moves into the list.
	 * @param evt - the widget event.
	 */
	override doBlur_(evt: zk.Event): void {
		if (!this._isFocusInside(evt))
			super.doBlur_(evt);
	}
}
