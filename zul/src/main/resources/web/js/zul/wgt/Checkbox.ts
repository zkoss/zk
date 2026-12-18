/* Checkbox.ts

	Purpose:

	Description:

	History:
		Wed Dec 10 16:17:14     2008, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/

//Two onclick are fired if clicking on label, so ignore it if so
function _shallIgnore(evt: zk.Event): boolean {
	const v = evt.domEvent;
	// B96-ZK-4821: shall ignore if target is not the real input checkbox (label or span)
	return !!(v && !jq.nodeName(v.target as Node, 'input'));
}

// eslint-disable-next-line @typescript-eslint/no-unsafe-declaration-merging
export interface Checkbox {
	$n(subId: 'real'): HTMLInputElement | undefined;
	$n(subId: 'mold'): HTMLSpanElement | undefined;
	$n<T extends HTMLElement = HTMLElement>(subId?: string): T | undefined;
}
/**
 * A checkbox.
 *
 * Event: `onCheck` is sent when a checkbox is checked or unchecked by user. Its data
 * is the new state: `true`, `false`, or `undefined` for the indeterminate state of a
 * `tristate` mold.
 */
@zk.WrapClass('zul.wgt.Checkbox')
// eslint-disable-next-line @typescript-eslint/no-unsafe-declaration-merging
export class Checkbox extends zul.LabelImageWidget implements zul.LabelImageWidgetWithDisable {
	/** @internal */
	_checked = false;
	/** @internal */
	_disabled?: boolean = false;
	/** @internal */
	_adbs?: boolean;
	/** @internal */
	_autodisable?: string;
	/** @internal */
	_name?: string;
	/** @internal */
	_value?: string;
	/** @internal */
	_indeterminate?: boolean;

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
	 * @param disabled - whether to disable the checkbox
	 * @param opts - `force` updates the DOM even if the value is unchanged; `adbs` is
	 * passed by the autodisable mechanism ({@link zul.wgt.ADBS}), so that it does not
	 * re-enable a checkbox that the application disabled meanwhile
	 * @returns this widget
	 * @see isDisabled
	 */
	setDisabled(disabled: boolean, opts?: Record<string, boolean>): this {
		const o = this._disabled;

		if (opts?.adbs)
			// called from zul.wgt.ADBS.autodisable
			this._adbs = true;
		else if (!opts || opts.adbs === undefined)
			// called somewhere else (including server-side)
			this._adbs = false;
		if (!disabled) {
			if (this._adbs) {
				// autodisable is still active, allow enabling
				this._adbs = false;
			// eslint-disable-next-line @typescript-eslint/no-unnecessary-boolean-literal-compare
			} else if (opts && opts.adbs === false)
				// ignore re-enable by autodisable mechanism
				disabled = !!this._disabled;
		}
		this._disabled = disabled;

		if (o !== disabled || opts?.force) {
			const n = this.$n('real');
			if (n) {
				n.disabled = disabled!;
				jq(this.$n()).toggleClass(this.$s(this.getMoldPrefix_() + 'disabled'), disabled);
				if (!this._isDefaultMold()) {
					this._setTabIndexForMold();
				}
			}
		}

		return this;
	}

	/**
	 * Returns whether it is checked.
	 * @returns whether it is checked
	 * @defaultValue `false`.
	 */
	isChecked(): boolean {
		return this._checked;
	}

	/**
	 * Sets whether it is checked,
	 * changing checked will set indeterminate to false.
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
			const n = this.$n('real');
			if (n) {
				//B70-ZK-2057: prop() method can access right property values;
				jq(n).prop('checked', checked);
				// ZK-6185: only once rendered, the initial render sets indeterminate before checked
				if (o !== checked && this._indeterminate) {
					this._indeterminate = false;
					jq(n).prop('indeterminate', false);
				}

				this.clearStateClassName_();
				jq(this.$n()).addClass(this.getClassNameByState_());
			}
		}

		return this;
	}

	/**
	 * Returns the name of this component.
	 *
	 * Don't use this method if your application is purely based
	 * on ZK's event-driven model.
	 *
	 * The name is used only to work with "legacy" Web application that
	 * handles user's request by servlets.
	 * It works only with HTTP/HTML-based browsers. It doesn't work
	 * with other kind of clients.
	 * @returns the name, or `undefined` if it is not set
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getName(): string | undefined {
		return this._name;
	}

	/**
	 * Sets the name of this component; see {@link getName} for when to use it.
	 * @param name - the name of this component
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getName
	 */
	setName(name: string, opts?: Record<string, boolean>): this {
		const o = this._name;
		this._name = name;

		if (o !== name || opts?.force) {
			const n = this.$n('real');
			if (n) n.name = name || '';
		}

		return this;
	}

	/**
	 * Returns the tab order of this component.
	 * @returns the tab order, or `undefined` if it is not set (the browser's default)
	 * @defaultValue `undefined`.
	 */
	override getTabindex(): number | undefined {
		return this._tabindex;
	}

	/**
	 * Sets the tab order of this component. It is applied to the real input
	 * element; `null` removes the `tabindex` attribute.
	 * @param tabindex - the tab order
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getTabindex
	 */
	override setTabindex(tabindex: number, opts?: Record<string, boolean>): this {
		const o = this._tabindex;
		this._tabindex = tabindex;

		if (o !== tabindex || opts?.force) {
			const n = this.$n('real');
			if (n) {
				if (tabindex == null)
					n.removeAttribute('tabindex');
				else
					n.tabIndex = tabindex;
			}
		}

		return this;
	}

	/**
	 * Returns the value.
	 * @returns the value, or `undefined` if it is not set (considered as empty)
	 * @defaultValue `undefined` (the server's `null`).
	 * @since 5.0.4
	 */
	getValue(): string | undefined {
		return this._value;
	}

	/**
	 * Sets the value.
	 * @param value - the value; If null, it is considered as empty
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getValue
	 * @since 5.0.4
	 */
	setValue(value: string, opts?: Record<string, boolean>): this {
		const o = this._value;
		this._value = value;

		if (o !== value || opts?.force) {
			const n = this.$n('real');
			if (n) n.value = value || '';
		}

		return this;
	}

	/**
	 * Returns a list of checkbox component IDs that shall be disabled when the user
	 * clicks this checkbox.
	 *
	 * To represent the checkbox itself, the developer can specify `self`.
	 * For example, `self,cancel` on the checkbox `ok` is the same as `ok,cancel`:
	 * it disables both the ok and cancel checkboxes when an user clicks it.
	 *
	 * The checkbox being disabled will be enabled automatically
	 * once the client receives a response from the server or a fixed timeout.
	 * In other words, the server doesn't notice if a checkbox is disabled
	 * with this method.
	 *
	 * However, if you prefer to enable them later manually, you can
	 * prefix with '+'.
	 * @example
	 * Disable the checkbox itself and `cancel`, and enable them manually later.
	 * ```ts
	 * checkbox.setId('ok');
	 * checkbox.setAutodisable('+self,+cancel');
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
	 * Sets a list of component IDs that shall be disabled when the user clicks this
	 * checkbox.
	 * @param autodisable - the IDs separated by comma; see {@link getAutodisable}
	 * @returns this widget
	 * @see getAutodisable
	 */
	setAutodisable(autodisable: string): this {
		this._autodisable = autodisable;
		return this;
	}

	/**
	 * Returns whether the checkbox is in indeterminate state.
	 * @returns whether checkbox is in indeterminate state
	 * @defaultValue `false`.
	 * @since 8.6.0
	 */
	isIndeterminate(): boolean {
		return !!this._indeterminate;
	}

	/**
	 * Sets whether checkbox is in indeterminate state.
	 * @param indeterminate - whether checkbox is indeterminate
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see isIndeterminate
	 * @since 8.6.0
	 */
	setIndeterminate(indeterminate: boolean, opts?: Record<string, boolean>): this {
		const o = this._indeterminate;
		this._indeterminate = indeterminate;

		if (o !== indeterminate || opts?.force) {
			const n = this.$n('real');
			if (n) {
				jq(n).prop('indeterminate', indeterminate);
				this.clearStateClassName_();
				jq(this.$n()).addClass(this.getClassNameByState_());
			}
		}

		return this;
	}

	/**
	 * Returns the current state according to {@link isIndeterminate} and
	 * {@link isChecked}.
	 * @returns `undefined` if indeterminate, otherwise whether it is checked
	 * @since 9.0.0
	 */
	// eslint-disable-next-line zk/preferStrictBooleanType
	getState(): boolean | undefined {
		if (this.isIndeterminate())
			return undefined;
		else
			return this.isChecked();
	}

	override focus_(timeout?: number): boolean {
		zk(this.$n('real') || this.$n()).focus(timeout);
		return true;
	}

	/**
	 * Returns the attributes (`name`, `disabled`, `checked`, `tabindex` and `value`) of
	 * the real input element, to be put into its HTML.
	 * @returns the attributes, separated by space
	 * @protected
	 */
	contentAttrs_(): string {
		const out: string[] = [],
			name = this.getName(); // cannot use this._name for radio
		if (name)
			out.push(`name="${zUtl.encodeXMLAttribute(name)}"`);
		if (this._disabled)
			out.push('disabled="disabled"');
		if (this._checked)
			out.push('checked="checked"');
		if (this._tabindex)
			out.push(`tabindex="${this._tabindex}"`);
		const value = this.getValue();
		if (value)
			out.push(`value="${zUtl.encodeXMLAttribute(value)}"`);
		return out.join(' ');
	}

	/** @internal */
	_moldA11yAttrs(): string {
		return '';
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);

		const n = this.$n('real')!,
			mold = this.$n('mold')!;

		// Bug 2383106
		n.checked = n.defaultChecked;
		if (this.isIndeterminate())
			n.indeterminate = true;

		this.domListen_(n, 'onFocus', 'doFocus_')
			.domListen_(n, 'onBlur', 'doBlur_')
			.domListen_(mold, 'onMouseDown', '_doMoldMouseDown')
			.domListen_(mold, 'onClick', '_doMoldClick')
			._setTabIndexForMold();
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		const n = this.$n('real')!,
			mold = this.$n('mold')!;

		this.domUnlisten_(mold, 'onClick', '_doMoldClick')
			.domUnlisten_(mold, 'onMouseDown', '_doMoldMouseDown')
			.domUnlisten_(n, 'onFocus', 'doFocus_')
			.domUnlisten_(n, 'onBlur', 'doBlur_');
		super.unbind_(skipper, after, keepRod);
	}

	/** @internal */
	_setTabIndexForMold(): void {
		const mold = this.$n('mold');
		if (mold)
			mold.tabIndex = this._canTabOnMold() ? 0 : -1;
	}

	/** @internal */
	_canTabOnMold(): boolean {
		return !this._isDefaultMold() && !this.isDisabled();
	}

	override doSelect_(evt: zk.Event): void {
		if (!_shallIgnore(evt))
			super.doSelect_(evt);
	}

	/**
	 * Handles a click on the real input (a click on the label or the mold is ignored,
	 * and so is any click when disabled): applies autodisable and updates the state.
	 * In the `tristate` mold it moves to the next state and always sends `onCheck`;
	 * in the other molds it sends `onCheck` only if the checked state changed.
	 * @protected
	 */
	override doClick_(evt: zk.Event, popupOnly?: boolean): void {
		// B96-ZK-4821: shall not doClick if the checkbox is disabled
		if (!_shallIgnore(evt) && !this.isDisabled()) {
			// F55-ZK-12: Checkbox automatically disable itself after clicked
			// use the autodisable handler of button directly
			zul.wgt.ADBS.autodisable(this);
			if (this._isTristateMold()) {
				this.nextState_();
				this.fireOnCheck_(this.getState());
			} else {
				const real = this.$n_<HTMLInputElement>('real'),
					checked = real.checked;
				if (checked != this._checked) {
					this.setChecked(checked); //so Radio has a chance to override it
					this.setIndeterminate(false);
					this.fireOnCheck_(checked);
				}
				if (zk.webkit && !zk.mobile)
					zk(real).focus();

				// B65-ZK-1837: should stop propagation
				evt.stop({ propagation: true });
				super.doClick_(evt, popupOnly);

				// B85-ZK-3866: do extra click, if it's a radio
				if (this instanceof zul.wgt.Radio) {
					this.getRadiogroup()?.doClick_(evt);
				}
			}
		}
	}

	/** @internal */
	_doMoldMouseDown(evt: zk.Event): void {
		if (this.isDisabled())
			evt.stop();
	}

	/** @internal */
	_doMoldClick(evt: zk.Event): void {
		// the mold is a span, so relay the activation the <label for> used to forward natively;
		// the resulting click is targeted at the real input, which doClick_ already handles
		this.$n_<HTMLInputElement>('real').click();
	}
	/**
	 * Sends the `onCheck` event to the server.
	 * @param checked - the new state; `undefined` for the indeterminate state
	 * @protected
	 */
	// eslint-disable-next-line zk/preferStrictBooleanType
	fireOnCheck_(checked: boolean | undefined): void {
		this.fire('onCheck', checked);
	}

	override beforeSendAU_(wgt: zk.Widget, evt: zk.Event): void {
		if (evt.name != 'onClick') //don't stop event if onClick (otherwise, check won't work)
			super.beforeSendAU_(wgt, evt);
	}

	/**
	 * Returns the node holding the label (the `cnt` sub-element).
	 * @returns the element, or `undefined` if it is not rendered
	 */
	override getTextNode(): HTMLElement | undefined {
		return this.$n('cnt');
	}

	override shallIgnoreClick_(): boolean {
		return this.isDisabled();
	}

	/**
	 * Adds the mold and state style classes (and the disabled one).
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		const out = [
			super.domClass_(no),
			this.$s(this.getMold()),
			this.getClassNameByState_()
		];
		if (this.isDisabled())
			out.push(this.$s(this.getMoldPrefix_() + 'disabled'));
		return out.join(' ');
	}

	/** @internal */
	_isDefaultMold(): boolean {
		return this.getMold() == 'default';
	}

	/** @internal */
	_isTristateMold(): boolean {
		return this.getMold() == 'tristate';
	}

	/**
	 * Moves to the next state of the `tristate` mold: indeterminate, then checked,
	 * then unchecked, then indeterminate again.
	 * @protected
	 */
	nextState_(): void {
		if (this._indeterminate) {
			this.setIndeterminate(false);
			this.setChecked(true);
		} else if (this._checked) {
			this.setChecked(false);
		} else {
			this.setIndeterminate(true);
		}
	}

	/**
	 * Returns the prefix of the style classes of the current mold.
	 * @returns an empty string for the `default` mold, otherwise the mold name and `-`
	 * @protected
	 */
	getMoldPrefix_(): string {
		return this._isDefaultMold() ? '' : (this.getMold() + '-');
	}

	/**
	 * Returns the style class of the current state (`on`, `off` or `indeterminate`,
	 * with the mold prefix).
	 * @returns the style class
	 * @protected
	 */
	getClassNameByState_(): string {
		const moldPrefix = this.getMoldPrefix_();
		if (this._indeterminate) {
			return this.$s(moldPrefix + 'indeterminate');
		} else {
			return this.$s(moldPrefix + (this._checked ? 'on' : 'off'));
		}
	}

	/**
	 * Removes the style classes of all the states from the element.
	 * @protected
	 */
	clearStateClassName_(): void {
		const n = jq(this.$n()),
			moldPrefix = this.getMoldPrefix_();
		if (n) {
			n.removeClass(this.$s(moldPrefix + 'off'))
				.removeClass(this.$s(moldPrefix + 'indeterminate'))
				.removeClass(this.$s(moldPrefix + 'on'));
		}
	}

	/**
	 * Toggles the state when the space key is pressed on the mold element (the
	 * default action, scrolling the page, is prevented) and sends `onCheck`.
	 * @protected
	 */
	override doKeyDown_(evt: zk.Event): void {
		super.doKeyDown_(evt);
		const spaceKeyCode = 32;
		if (evt.domTarget == this.$n('mold') && evt.keyCode == spaceKeyCode) {
			// B103-ZK-5918: should prevent default space key action: scroll down the page
			evt.domEvent?.preventDefault();

			if (this._isTristateMold()) {
				this.nextState_();
				this.fireOnCheck_(this.getState());
				return;
			}
			const checked = !this.isChecked();
			this.setChecked(checked);
			this.fireOnCheck_(checked);
		}
	}
}