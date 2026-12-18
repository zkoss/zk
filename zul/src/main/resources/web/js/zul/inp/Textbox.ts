/* Textbox.ts

	Purpose:

	Description:

	History:
		Sat Dec 13 23:30:38     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A textbox.
 *
 * @remarks
 * A multiline textbox is a text area ({@link setMultiline}). The value is a string,
 * and is the empty string rather than `undefined` while nothing has been entered.
 *
 * @defaultValue {@link getZclass}: z-textbox.
 */
@zk.WrapClass('zul.inp.Textbox')
export class Textbox extends zul.inp.InputWidget<string> {
	/** @internal */
	override _value = '';
	/** @internal */
	_rows = 1;
	/** @internal */
	_submitByEnter?: boolean;

	/**
	 * Returns whether it is multiline.
	 * @returns `true` if the textbox is a text area.
	 * @defaultValue `false`.
	 */
	override isMultiline(): boolean {
		return !!this._multiline;
	}

	/**
	 * Sets whether it is multiline. It re-renders the widget.
	 * @param multiline - whether it is a text area.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link isMultiline}
	 */
	setMultiline(multiline: boolean, opts?: Record<string, boolean>): this {
		const o = this._multiline;
		this._multiline = multiline;

		if (o !== multiline || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns whether TAB is allowed.
	 * If true, the user can enter TAB in the textbox, rather than change
	 * focus.
	 * @returns `true` if TAB is entered as a character.
	 * @defaultValue `false`.
	 */
	isTabbable(): boolean {
		return !!this._tabbable;
	}

	/**
	 * Sets whether TAB is allowed.
	 * If true, the user can enter TAB in the textbox, rather than change
	 * focus.
	 * @param tabbable - whether TAB is entered as a character.
	 * @returns this widget.
	 * @see {@link isTabbable}
	 */
	setTabbable(tabbable: boolean): this {
		this._tabbable = tabbable;
		return this;
	}

	/**
	 * Returns the rows, the number of visible lines of a multiline textbox.
	 * @returns the rows.
	 * @defaultValue `1`.
	 */
	getRows(): number {
		return this._rows;
	}

	/**
	 * Sets the rows. It is applied only if the textbox is multiline.
	 * @param rows - the number of visible lines.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link getRows}
	 */
	setRows(rows: number, opts?: Record<string, boolean>): this {
		const o = this._rows;
		this._rows = rows;

		if (o !== rows || opts?.force) {
			interface ZULInputElement extends HTMLInputElement {
				rows: number;
			}
			// FIXME: grid?
			var inp = this.getInputNode() as ZULInputElement | undefined;
			if (inp && this.isMultiline())
				inp.rows = rows;
		}

		return this;
	}

	/**
	 * Returns the type of the input element.
	 * @returns the type, such as `text` or `password`.
	 * @defaultValue `text`
	 */
	override getType(): string {
		return this._type;
	}

	/**
	 * Sets the type.
	 *
	 * Unlike XUL, `timed` is not a type: it is enabled as long as `onChanging` is
	 * listened to.
	 * @param type - the type. Acceptable values are `text` and `password`, as well as
	 * `tel`, `email` and `url`.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link getType}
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
	 * Returns whether it is submitByEnter.
	 * If it is true, pressing Enter in a multiline textbox sends a pending change and
	 * fires `onOK` instead of moving to the next line; Shift + Enter moves to the next
	 * line.
	 * @returns `true` if Enter submits.
	 * @defaultValue `false`.
	 */
	isSubmitByEnter(): boolean {
		return !!this._submitByEnter;
	}

	/**
	 * Sets whether it is submitByEnter.
	 * @param submitByEnter - whether Enter submits.
	 * @returns this widget.
	 * @see {@link isSubmitByEnter}
	 */
	setSubmitByEnter(submitByEnter: boolean): this {
		this._submitByEnter = submitByEnter;
		return this;
	}

	/**
	 * Returns the attributes for the text control, with the `rows` of a multiline
	 * textbox.
	 * @returns the HTML attributes.
	 */
	override textAttrs_(): string {
		var html = /*safe*/ super.textAttrs_();
		if (this._multiline)
			html += ' rows="' + /*safe*/ zk.parseInt(this._rows) + '"';
		return html;
	}

	override doKeyDown_(evt: zk.Event): void {
		if (evt.keyCode == 13 && this._submitByEnter && this._multiline && !evt.shiftKey) {
			evt.stop();
			this.updateChange_(); // ZK-5651: need onChange event
			this.fire('onOK');
		}
		super.doKeyDown_(evt);
	}
}