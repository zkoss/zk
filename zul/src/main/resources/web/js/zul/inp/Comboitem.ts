/* Comboitem.ts

	Purpose:

	Description:

	History:
		Sun Mar 29 20:53:45     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * An item of a combo box.
 *
 * Non-XUL extension. Refer to {@link Combobox}.
 *
 * @remarks
 * Clicking an enabled item selects it in the {@link Combobox} (sending `onChange`
 * and `onSelect`) and closes the popup.
 *
 * @defaultValue {@link getZclass}: z-comboitem.
 * @see Combobox
 */
@zk.WrapClass('zul.inp.Comboitem')
export class Comboitem extends zul.LabelImageWidget implements zul.LabelImageWidgetWithDisable {
	override parent!: zul.inp.Combobox;
	override nextSibling!: zul.inp.Comboitem | undefined;
	override previousSibling!: zul.inp.Comboitem | undefined;
	/** @internal */
	_maxFlexWidth = true; //ZK-5044
	/** @internal */
	_description?: string;
	/** @internal */
	_content?: string;
	/** @internal */
	declare _value: unknown;
	/** @internal */
	_disabled = false;
	/** @internal */
	_autodisable?: string;

	/**
	 * Returns whether it is disabled. A disabled item cannot be clicked, and is
	 * skipped when the user navigates by keyboard or types ahead.
	 * @returns `true` if it is disabled.
	 * @defaultValue `false`.
	 */
	isDisabled(): boolean {
		return this._disabled;
	}

	/**
	 * Sets whether it is disabled.
	 * @param disabled - whether it is disabled.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link isDisabled}
	 */
	setDisabled(disabled: boolean, opts?: Record<string, boolean>): this {
		const o = this._disabled;
		this._disabled = disabled;

		if (o !== disabled || opts?.force) {
			var n = this.$n();
			if (n) {
				var disd = this.$s('disabled');
				disabled ? jq(n).addClass(disd) : jq(n).removeClass(disd);
			}
		}

		return this;
	}

	/**
	 * Returns the description.
	 * The description is used to provide extra information such that
	 * users is easy to make a selection.
	 *
	 * Deriving class can override it to return whatever it wants
	 * other than null.
	 * @returns the description. It is `undefined` until the server sends it, which
	 * it does only if it is not empty (the server-side value is never null).
	 * @defaultValue `""` on the server
	 */
	getDescription(): string | undefined {
		return this._description;
	}

	/**
	 * Sets the description, and re-renders this item.
	 * @param description - the description.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link getDescription}
	 */
	setDescription(description: string, opts?: Record<string, boolean>): this {
		const o = this._description;
		this._description = description;

		if (o !== description || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns the embedded content (i.e., HTML tags) that is
	 * shown as part of the description.
	 *
	 * It is useful to show the description in more versatile way.
	 *
	 * Deriving class can override it to return whatever it wants
	 * other than null.
	 * @returns the content. It is `undefined` until the server sends it, which it
	 * does only if it is not empty.
	 * @defaultValue empty (`""`) on the server
	 * @see {@link getDescription}
	 */
	getContent(): string | undefined {
		return this._content;
	}

	/**
	 * Sets the embedded content (i.e., HTML tags) that is
	 * shown as part of the description.
	 *
	 * It is useful to show the description in more versatile way.
	 * The content is sanitized before it is shown, while the description is encoded.
	 * @param content - the content, in HTML.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link getContent}
	 * @see {@link setDescription}
	 */
	setContent(content: string, opts?: Record<string, boolean>): this {
		const o = this._content;
		this._content = content;

		if (o !== content || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Sets the value associated with this item. It is application dependent. The
	 * server renders its value only if it is a string, and does not push a later
	 * change.
	 * @param value - the value, which can be anything.
	 * @returns this widget.
	 * @see {@link getValue}
	 * @since 10.0.0
	 */
	setValue(value: unknown): this {
		this._value = value;
		return this;
	}

	/**
	 * Returns the value associated with this item.
	 * @returns the value, or `undefined` if none was set, or the server value is not
	 * a string.
	 * @since 10.0.0
	 */
	getValue(): unknown {
		return this._value;
	}

	override domLabel_(): string {
		return zUtl.encodeXML(this.getLabel(), {pre: true});
	}

	override doClick_(evt: zk.Event, popupOnly?: boolean): void {
		if (!this._disabled) {

			var cb = this.parent;
			cb._select(this, {sendOnSelect: true, sendOnChange: true});
			this._updateHoverImage();
			cb.close({sendOnOpen: true, focus: true});

			// Fixed the onFocus event is triggered too late in IE.
			cb._shallClose = true;
			if (zul.inp.InputCtrl.isPreservedFocus(this))
				zk(cb.getInputNode()).focus();
			evt.stop();
		}
	}

	override domClass_(no?: zk.DomClassOptions): string {
		var /*safe*/ scls = super.domClass_(no);
		if (this._disabled && (!no || !no.zclass)) {
			scls += ' ' + this.$s('disabled');
		}
		return scls;
	}

	override deferRedrawHTML_(out: string[]): void {
		out.push('<li', this.domAttrs_({domClass: true}), ' class="z-renderdefer"></li>');
	}
}