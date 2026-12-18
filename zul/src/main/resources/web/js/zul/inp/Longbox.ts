/* Longbox.ts

	Purpose:

	Description:

	History:
		Sun Mar 29 20:43:22     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * An edit box for holding a long integer.
 *
 * @remarks
 * The value is a `zk.Long`, from -9223372036854775808 to 9223372036854775807, so
 * that it does not lose digits as a `number` does.
 *
 * @defaultValue {@link getZclass}: z-longbox.
 */
@zk.WrapClass('zul.inp.Longbox')
export class Longbox extends zul.inp.NumberInputWidget<zk.Long> {
	/**
	 * Coerces the text into a `zk.Long`. Bug #2997037: a large long integer can be
	 * entered.
	 * @param value - the text.
	 * @returns `undefined` for an empty text; an error for a text that is not an
	 * integer or is out of the range of 64 bits; otherwise the value.
	 */
	override coerceFromString_(value: string | undefined): zul.inp.CoerceFromStringResult | zk.Long | undefined {
		if (!value) return undefined;

		var info = zk.fmt.Number.unformat(this._format!, value, false, this._localizedSymbols),
			val = new zk.Long(info.raw),
			sval = val.$toString();
		if (info.raw != sval && info.raw != '-' + sval) //1e2 not supported (unlike Doublebox)
			return {error: zk.fmt.Text.format(msgzul.INTEGER_REQUIRED, value)};
		if (info.divscale)
			val.scale(-info.divscale);
		if (this._isOutRange(val.$toString()))
			return {error: zk.fmt.Text.format(msgzul.OUT_OF_RANGE + '(−9223372036854775808 - 9223372036854775807)')};
		return val;
	}

	override coerceToString_(value?: zk.Long | string): string {
		var fmt = this._format;
		return value != null ? typeof value == 'string' ? value :
			fmt ? zk.fmt.Number.format(fmt, value.$toString(), this._rounding!, this._localizedSymbols)
				 : value.$toLocaleString() : '';
	}

	/** @internal */
	_isOutRange(val: string): boolean {
		var negative = val.startsWith('-');
		if (negative)
			val = val.substring(1);
		if (val.length > 19)
			return true;
		if (val.length < 19)
			return false;
		var maxval = negative ? '9223372036854775808' : '9223372036854775807';
		for (var j = 0; j < 19; ++j) {
			if (val.charAt(j) > maxval.charAt(j))
				return true;
			if (val.charAt(j) < maxval.charAt(j))
				return false;
		}
		return false;
	}

	override marshall_(val: zk.Long | undefined): string | undefined {
		return val ? val.$toString() : val;
	}

	override unmarshall_(val: string | number): zk.Long | '' | 0 {
		return val ? new zk.Long(val) : val as '' | 0;
	}
}