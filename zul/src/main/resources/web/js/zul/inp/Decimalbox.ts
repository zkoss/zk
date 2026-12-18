/* Decimalbox.ts

	Purpose:

	Description:

	History:
		Fri June 11 13:35:32     2009, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * An edit box for holding BigDecimal.
 *
 * @remarks
 * The value is a `zk.BigDecimal`. A text with an exponent (such as `1e2`), which
 * {@link Doublebox} accepts, is rejected.
 *
 * @defaultValue {@link getZclass}: z-decimalbox.
 */
@zk.WrapClass('zul.inp.Decimalbox')
export class Decimalbox extends zul.inp.NumberInputWidget<zk.BigDecimal> {
	/** @internal */
	_scale?: number;

	/**
	 * Sets the scale of the decimal number held in this widget: the value that the
	 * user enters is rounded to it, by the rounding mode ({@link getRounding}).
	 * @param scale - the scale. A value that is not positive leaves the scale to
	 * what the user entered (the server sends its AUTO, -1000000000, only when the
	 * scale changes to it after the initial render).
	 * @returns this widget.
	 * @see {@link getScale}
	 */
	setScale(scale: number): this {
		this._scale = scale;
		return this;
	}

	/**
	 * Returns the precision scale.
	 * @returns the scale, or `undefined` until the server sends it. The initial
	 * render leaves AUTO out; a later change to AUTO sends -1000000000.
	 * @defaultValue `undefined` (the server's AUTO)
	 */
	getScale(): number | undefined {
		return this._scale;
	}

	/**
	 * Coerces the text into a `zk.BigDecimal`, rounded to the scale if specified.
	 * @param value - the text.
	 * @returns `undefined` for an empty text; an error for a text that is not a
	 * decimal number; `server: true` if the rounding mode is `ROUND_UNNECESSARY` and
	 * rounding is required or an error is pending, so the server decides; otherwise
	 * the value.
	 */
	override coerceFromString_(value: string | undefined): zul.inp.CoerceFromStringResult | zk.BigDecimal | undefined {
		if (!value) return undefined;

		var info = zk.fmt.Number.unformat(this._format!, value, false, this._localizedSymbols),
			val = new zk.BigDecimal(info.raw),
			sval = val.$toString();
		if (info.raw != sval && info.raw != '-' + sval) //1e2 not supported (unlike Doublebox)
			return {error: zk.fmt.Text.format(msgzul.NUMBER_REQUIRED, value)};

		if (this._rounding == 7 && (this._errmsg/*server has to clean up*/
			|| zk.fmt.Number.isRoundingRequired(value, this.getFormat()!, this._localizedSymbols)))
			return {server: true};

		if (info.divscale) val.setPrecision(val.getPrecision() + info.divscale);
		if (this._scale! > 0) //bug #3089502: setScale in decimalbox not working
			val = zk.fmt.Number.setScale(val, this._scale!, this._rounding!);
		return val;
	}

	override coerceToString_(value?: zk.BigDecimal | string): string {
		var fmt = this._format;
		return value != null ? typeof value == 'string' ? value :
			fmt ? zk.fmt.Number.format(fmt, value.$toString(), this._rounding!, this._localizedSymbols)
			: value.$toLocaleString() : '';
	}

	override marshall_(val: zk.BigDecimal | undefined): string | undefined {
		return val ? val.$toString() : val;
	}

	override unmarshall_(val: string | number): zk.BigDecimal | '' | 0 {
		return val ? new zk.BigDecimal(val) : val as '' | 0;
	}

	override getAllowedKeys_(): string {
		var symbols = this._localizedSymbols;
		return super.getAllowedKeys_()
			+ (symbols ? symbols : zk).DECIMAL; //not support scientific expression
	}
}