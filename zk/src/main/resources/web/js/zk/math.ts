/* math.ts

	Purpose:

	Description:

	History:
		Sun Dec 14 17:16:17     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A decimal number of arbitrary length, kept as a digit string so no precision
 * is lost on the client.
 * @remarks
 * The constructor parses its argument like `parseFloat`: an optional leading
 * `-`, digits and at most one `.` are taken, and the first other character ends
 * the number. The character right after a leading `-` is not checked: `'-abc'` gives
 * `'-a'`, and the point of `'-.5'` is not counted in the precision.
 * A leading `+` is not stripped; it stays in the stored value. The decimal point is always `.` here, not {@link zk.DECIMAL}.
 */
export class BigDecimal extends zk.Object {
	/** @internal */
	_precision = 0;
	/** @internal */
	declare _negative?: boolean;
	/** @internal */
	declare _dot?: boolean;
	/** @internal */
	declare _value: string;
	/**
	 * Creates a big decimal.
	 * @param value - a number or a string. A falsy value (`0`, `''`) is taken as
	 * `'0'`; a string is parsed up to its first invalid character.
	 */
	constructor(value: number | string) {
		super();
		value = value ? '' + value : '0';
		var jdot = -1;
		for (var j = 0, len = value.length; j < len; ++j) {
			var cc = value.charAt(j);
			if (j == 0 && cc == '-') {
				this._negative = true;
				value = value.substring(1);
				continue;
			}
			if (((cc < '0' || cc > '9') && cc != '-' && cc != '+')
				|| (j && (cc == '-' || cc == '+')))
				if (jdot < 0 && cc == '.') {
					jdot = j;
				} else {
					value = value.substring(0, j);
					break;
				}
		}
		if (jdot >= 0) {
			value = value.substring(0, jdot) + value.substring(jdot + 1);
			this._precision = value.length - jdot;
			this._dot = true;
		}
		this._value = value;
	}
	/**
	 * Returns the precision, i.e., the number of digits after the decimal point.
	 * @returns the precision.
	 * @defaultValue `0`
	 */
	getPrecision(): number {
		return this._precision;
	}
	/**
	 * Sets the precision, i.e., the number of digits after the decimal point.
	 * It only changes where the point is placed in the stored digits; it does
	 * not round or pad them.
	 * @param precision - the precision
	 * @returns this object, so calls can be chained
	 * @see {@link getPrecision}
	 */
	setPrecision(precision: number): this {
		this._precision = precision;
		return this;
	}
	/**
	 * Converts this big decimal to a JavaScript number. A value too long for a
	 * `number` loses its low digits.
	 * @returns the number
	 */
	$toNumber(): number {
		var v = parseFloat(this._value), p;
		if (this._negative)
			v *= -1;
		if (p = this._precision)
			v /= Math.pow(10, p as number);
		return v;
	}
	/**
	 * Returns a string for this big decimal (per the original form), always with
	 * `.` as the decimal point and `-` as the minus sign.
	 * To have a Locale-dependent string, use {@link BigDecimal.$toLocaleString}
	 * instead.
	 * @returns the string; an empty string if there is no digit
	 */
	$toString(): string { //toString is reserved keyword for IE
		if (this._value.length == 0) return '';
		var j = this._value.length - this._precision,
			valFixed = '';
		if (j < 0)
			for (var len = -j; len-- > 0;)
				valFixed += '0';
		return (this._negative ? '-' : '') + this._value.substring(0, j) + (this._dot || this._precision ? '.' + valFixed + this._value.substring(j) : '');
	}
	/**
	 * Returns a Locale-dependent string for this big decimal (for human's eye),
	 * using {@link zk.DECIMAL} and {@link zk.MINUS}.
	 * @returns the string; an empty string if there is no digit
	 */
	$toLocaleString(): string { //toLocaleString is reserved keyword for IE
		if (this._value.length == 0) return '';
		var j = this._value.length - this._precision;
		if (j <= 0) {
			var valFixed = '';
			for (var len = -j; len-- > 0;)
				valFixed += '0';
			return (this._negative ? zk.MINUS : '') + '0' + (this._precision ? zk.DECIMAL + valFixed + this._value : '');
		}
		return (this._negative ? zk.MINUS : '') + this._value.substring(0, j) + (this._precision ? zk.DECIMAL + this._value.substring(j) : '');
	}
	/**
	 * Returns the value that `JSON.stringify` writes for this object.
	 * @returns a number when it converts back to the same string, otherwise the
	 * string, so that no digit is lost
	 */
	toJSON(): unknown {
		return this.$toString() == String(this.$toNumber()) ? this.$toNumber() : this.$toString();
	}
}

/**
 * A long integer of arbitrary length, kept as a digit string so no precision is
 * lost on the client.
 * @remarks
 * The constructor keeps an optional leading sign and the digits, and the first
 * other character ends the number. Only a single non-digit character is turned
 * into `'NaN'`; a longer string with no leading digit gives an empty value, or only
 * its sign if it starts with one.
 */
export class Long extends zk.Object {
	/** @internal */
	declare _value: string;
	/**
	 * Creates a long integer.
	 * @param value - a number or a string. A falsy value (`0`, `''`) is taken as
	 * `'0'`; a string is parsed up to its first invalid character.
	 */
	constructor(value: number | string) {
		super();
	//Note: it shall work like parseInt:
	//1) consider '.' rather than zkDecimal
	//2) ignore unrecognized characters
		value = value ? '' + value : '0';
		var len = value.length;
		for (var j = 0; j < len; ++j) {
			var cc = value.charAt(j);
			if ((cc < '0' || cc > '9') && (j > 0 || (cc != '-' && cc != '+'))) {
				value = value.substring(0, j);
				break;
			}
		}
		if (len == 1) {
			var cc = value.charAt(0);
			if (cc < '0' || cc > '9')
				value = 'NaN';
		}
		this._value = value;
	}
	/**
	 * Scales the number as value * 10 ^ digits.
	 * @remarks
	 * A negative `digits` drops that many trailing characters (the result is `'0'` if
	 * none is left; a leading sign counts as a character, so `-5` scaled by -1 gives
	 * `'-'`). A positive one appends that many zeros; a single `0` stays `0`.
	 * @param digits - the number of digits to scale.
	 * If zero, nothing changed.
	 * @since 5.0.10
	 */
	scale(digits: number): void {
		var val = this._value || '',
			n = val.length;
		if (n)
			if (digits > 0) {
				if (n > 1 || !val.startsWith('0')) {
					while (digits-- > 0) //in case if digits is not an integer
						val += '0';
					this._value = val;
				}
			} else if (digits < 0)
				this._value = (n += digits) <= 0 ? '0' : val.substring(0, n);
	}
	/**
	 * Converts this long integer to a JavaScript number. A value beyond
	 * `Number.MAX_SAFE_INTEGER` loses its low digits.
	 * @returns the number
	 */
	$toNumber(): number {
		return parseFloat(this._value);
	}
	/**
	 * Returns a string for this long integer.
	 * To have a Locale-dependent string, use {@link Long.$toLocaleString}
	 * instead.
	 * @returns the string
	 */
	$toString(): string { //toString is reserved keyword for IE
		return this._value;
	}
	/**
	 * Returns a Locale-dependent string for this long integer. It is the same
	 * function as `$toString`: the digits are not grouped or localized.
	 * @returns the string
	 */
	$toLocaleString = Long.prototype.$toString;
	/**
	 * Returns the value that `JSON.stringify` writes for this object.
	 * @returns a number when it converts back to the same string, otherwise the
	 * string, so that no digit is lost
	 */
	toJSON(): unknown {
		return this.$toString() == String(this.$toNumber()) ? this.$toNumber() : this.$toString();
	}
}
zk.BigDecimal = BigDecimal;
zk.Long = Long;