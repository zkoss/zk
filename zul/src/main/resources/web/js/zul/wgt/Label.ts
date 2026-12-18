/* Label.ts

	Purpose:

	Description:

	History:
		Sun Oct  5 00:22:03     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
*/

/**
 * A label: it shows a text, which is encoded, so that HTML tags in it are shown as
 * they are.
 *
 * @defaultValue {@link getZclass}: z-label.
 */
@zk.WrapClass('zul.wgt.Label')
export class Label extends zul.Widget {
	/** @internal */
	_value = '';
	/** @internal */
	_maxlength = 0;
	/** @internal */
	_multiline?: boolean;
	/** @internal */
	_pre?: boolean;

	/**
	 * Returns the value.
	 *
	 * Deriving class can override it to return whatever it wants
	 * other than null.
	 * @returns the value
	 * @defaultValue `""`.
	 */
	getValue(): string {
		return this._value;
	}

	/**
	 * Sets the value.
	 * @param value - the text to show; it is encoded
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getValue
	 */
	setValue(value: string, opts?: Record<string, boolean>): this {
		const o = this._value;
		this._value = value;

		if (o !== value || opts?.force) {
			var n = this.$n();
			// eslint-disable-next-line @microsoft/sdl/no-inner-html
			if (n) n.innerHTML = /*safe*/ this.getEncodedText();
		}

		return this;
	}

	/**
	 * Returns whether to preserve the new line and the white spaces at the
	 * beginning of each line.
	 * @returns whether to preserve the new line and the white spaces
	 * @defaultValue `false`.
	 */
	isMultiline(): boolean {
		return !!this._multiline;
	}

	/**
	 * Sets whether to preserve the new line and the white spaces at the
	 * beginning of each line.
	 * @param multiline - whether to preserve them
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see isMultiline
	 */
	setMultiline(multiline: boolean, opts?: Record<string, boolean>): this {
		const o = this._multiline;
		this._multiline = multiline;

		if (o !== multiline || opts?.force) {
			var n = this.$n();
			// eslint-disable-next-line @microsoft/sdl/no-inner-html
			if (n) n.innerHTML = /*safe*/ this.getEncodedText();
		}

		return this;
	}

	/**
	 * Returns whether to preserve the white spaces, such as space,
	 * tab and new line.
	 *
	 * It is the same as `style="white-space:pre"`.
	 *
	 * Note: the new line is preserved either {@link isPre} or
	 * {@link isMultiline} returns true.
	 * In other words, `pre` implies `multiline`
	 * @returns whether to preserve the white spaces
	 * @defaultValue `false`.
	 */
	isPre(): boolean {
		return !!this._pre;
	}

	/**
	 * Sets whether to preserve the white spaces, such as space, tab and new line.
	 * @param pre - whether to preserve them
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see isPre
	 */
	setPre(pre: boolean, opts?: Record<string, boolean>): this {
		const o = this._pre;
		this._pre = pre;

		if (o !== pre || opts?.force) {
			var n = this.$n();
			// eslint-disable-next-line @microsoft/sdl/no-inner-html
			if (n) n.innerHTML = /*safe*/ this.getEncodedText();
		}

		return this;
	}

	/**
	 * Returns the maximal length of the label; see {@link setMaxlength} for when it
	 * applies.
	 * @returns the maximal length
	 * @defaultValue `0` (means no limitation).
	 */
	getMaxlength(): number {
		return this._maxlength;
	}

	/**
	 * Sets the maximal length of the label.
	 * It is ignored when {@link isMultiline} or {@link isPre} is on; a longer text is
	 * truncated and ends with `...`.
	 * @param maxlength - the maximal length; 0 or less for no limitation
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getMaxlength
	 */
	setMaxlength(maxlength: number, opts?: Record<string, boolean>): this {
		const o = this._maxlength;
		this._maxlength = maxlength;

		if (o !== maxlength || opts?.force) {
			var n = this.$n();
			// eslint-disable-next-line @microsoft/sdl/no-inner-html
			if (n) n.innerHTML = /*safe*/ this.getEncodedText();
		}

		return this;
	}

	/**
	 * Returns the HTML of the label: the value, encoded and, if {@link isMultiline},
	 * {@link isPre} or {@link getMaxlength} is set, formatted accordingly.
	 * @returns the encoded text
	 * @see {@link zUtl.encodeXML}
	 */
	getEncodedText(): string {
		return zUtl.encodeXML(this._value, {multiline: this._multiline, pre: this._pre, maxlength: this._maxlength});
	}

	// fix for HTML5 doctype that give a special gap between top and button
	/**
	 * Adds the gap that HTML5 doctype leaves between the top and the bottom of the
	 * label to the height margin.
	 * @param attr - `'w'` for width or `'h'` for height
	 * @returns the margin size, in pixels
	 * @protected
	 */
	override getMarginSize_(attr: zk.FlexOrient): number { //'w' for width or 'h' for height
		var o = super.getMarginSize_(attr);
		if (attr == 'h') {
			var n = this.$n()!,
				oh = zk(n).offsetHeight();
			return o + oh - n.offsetHeight;
		}
		return o;
	}
}