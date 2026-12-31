/* Doublebox.ts

	Purpose:

	Description:

	History:
		Fri Jan 16 13:35:32     2009, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * An edit box for holding a floating point value (double).
 *
 * @remarks
 * The value is a `number`. A text with an exponent, such as `1e2`, is accepted.
 *
 * @defaultValue {@link getZclass}: z-doublebox.
 */
@zk.WrapClass('zul.inp.Doublebox')
export class Doublebox extends zul.inp.NumberInputWidget<number> {
	/**
	 * Coerces the text into a `number`.
	 * @param value - the text.
	 * @returns `undefined` for an empty text; an error for a text that is not a
	 * number, or that is too long to keep its digits; `server: true` if the rounding
	 * mode is `ROUND_UNNECESSARY` and rounding is required or an error is pending,
	 * so the server decides; otherwise the number.
	 */
	override coerceFromString_(value: string | undefined): zul.inp.CoerceFromStringResult | number | undefined {
		if (!value) return undefined;

		var parsed = this.parseDouble_(value);
		if ('error' in parsed) return parsed;
		var val = parsed.val;

		if (this._rounding == 7 && (this._errmsg/*server has to clean up*/
			|| zk.fmt.Number.isRoundingRequired(value, this.getFormat()!, this._localizedSymbols)))
					return {server: true};

		if (parsed.divscale) val = val / Math.pow(10, parsed.divscale);
		return val;
	}

	override coerceToString_(value?: number | string): string {
		var fmt = this._format,
			symbols = this._localizedSymbols,
			DECIMAL = (symbols ? symbols : zk).DECIMAL;
		return value == null ? '' : fmt ?
			zk.fmt.Number.format(fmt, value as string, this._rounding!, symbols) :
			DECIMAL == '.' ? ('' + value) : ('' + value).replace('.', DECIMAL!);
	}

	override getAllowedKeys_(): string {
		var symbols = this._localizedSymbols;
		return super.getAllowedKeys_()
			+ (symbols ? symbols : zk).DECIMAL + 'e';
		//supports scientific expression such as 1e2
	}
}