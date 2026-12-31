/* NumberInputWidget.ts

	Purpose:

	Description:

	History:
		Fri May 27 16:12:42 TST 2011, Created by jumperchen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/

var _allowKeys: string,
	globallocalizedSymbols: Record<string, zk.LocalizedSymbols> = {};

// Fixed merging JS issue
zk.load('zul.lang', function () {
	_allowKeys = '0123456789-' + zk.MINUS + zk.PERCENT + (zk.groupingDenied ? '' : zk.GROUPING);
});
/**
 * A skeletal implementation for number-type input box.
 *
 * @remarks
 * Only the characters of a number (digits, the minus, percent and grouping symbols)
 * can be typed or pasted; {@link Decimalbox} and {@link Doublebox} allow more.
 * @since 5.0.8
 */
@zk.WrapClass('zul.inp.NumberInputWidget')
export class NumberInputWidget<ValueType> extends zul.inp.FormatWidget<ValueType> {
	/** @internal */
	_rounding?: number;
	/** @internal */
	_allowKeys?: string;
	/** @internal */
	_min?: number;
	/** @internal */
	_max?: number;

	/**
	 * Returns the rounding mode:
	 * - 0: ROUND_UP
	 * - 1: ROUND_DOWN
	 * - 2: ROUND_CEILING
	 * - 3: ROUND_FLOOR
	 * - 4: ROUND_HALF_UP
	 * - 5: ROUND_HALF_DOWN
	 * - 6: ROUND_HALF_EVEN
	 * - 7: ROUND_UNNECESSARY (the server decides whenever rounding is required)
	 * @returns the rounding mode, or `undefined` until the server sends it.
	 * @defaultValue `undefined` (ROUND_HALF_EVEN, 6, on the server)
	 */
	getRounding(): number | undefined {
		return this._rounding;
	}

	/**
	 * Sets the rounding mode. See {@link getRounding} for the modes.
	 * @param rounding - the mode, from 0 to 7.
	 * @returns this widget.
	 * @see {@link getRounding}
	 */
	setRounding(rounding: number): this {
		this._rounding = rounding;
		return this;
	}

	/**
	 * Returns the symbols of the locale that this widget uses to read and show a
	 * number (minus, percent, grouping and decimal separators).
	 * @returns the symbols, or `undefined` for the symbols of the browser's language
	 * that `zk` holds.
	 * @defaultValue `undefined` (`null` on the server, the current locale)
	 */
	getLocalizedSymbols(): zk.LocalizedSymbols | undefined {
		return this._localizedSymbols;
	}

	/**
	 * Sets the symbols of the locale of this widget, and re-renders it.
	 * @param localizedSymbols - the JSON text of `[localeName, symbols]` that the
	 * server sends; the symbols of a locale are kept and shared. An empty value
	 * means no symbols.
	 * @param opts - it re-renders the widget whenever symbols are given, as the
	 * comparison with the previous symbols object never matches, so `force` adds
	 * nothing.
	 * @returns this widget.
	 * @see {@link getLocalizedSymbols}
	 */
	setLocalizedSymbols(localizedSymbols?: string, opts?: Record<string, boolean>): this {
		const o = this._localizedSymbols;

		if (localizedSymbols) {
			var ary = jq.evalJSON(localizedSymbols) as [string, zk.LocalizedSymbols];
			if (!globallocalizedSymbols[ary[0]])
				globallocalizedSymbols[ary[0]] = ary[1];
			this._localizedSymbols = globallocalizedSymbols[ary[0]];
		} else {
			this._localizedSymbols = localizedSymbols as undefined;
		}

		if (o !== localizedSymbols || opts?.force) {
			var symbols = this._localizedSymbols;
			this._allowKeys = symbols ?
				'0123456789' + symbols.MINUS + symbols.PERCENT
				+ (zk.groupingDenied ? '' : symbols.GROUPING) : undefined;
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns the keystrokes that are allowed: a string of the characters that can be
	 * typed or pasted. Override it to allow more, as {@link Doublebox} allows the
	 * decimal separator and `e`.
	 * @returns the allowed characters.
	 * @protected
	 * @since 5.0.8
	 */
	getAllowedKeys_(): string {
		return this._allowKeys ?? _allowKeys;
	}

	/**
	 * Parses the text of a floating point number, for {@link Doublebox} and {@link Doublespinner}.
	 * @returns the error for a text that is not a number or is too long to keep its digits;
	 * otherwise the number, not yet divided by the `divscale` of the format.
	 * @internal
	 */
	parseDouble_(value: string): {error: string} | {val: number; divscale: number} {
		var info = zk.fmt.Number.unformat(this._format!, value, false, this._localizedSymbols),
			raw = info.raw,
			val = parseFloat(raw),
			valstr = '' + val,
			valind = valstr.indexOf('.'),
			rawind = raw.indexOf('.');

		if (isNaN(val) || !valstr.includes('e')) {
			if (rawind == 0) {
				raw = '0' + raw;
				++rawind;
			}

			if (rawind >= 0 && raw.substring(raw.substring(rawind + 1) as unknown as number) && valind < 0) {
				valind = valstr.length;
				valstr += '.';
			}

			var len = raw.length,
				vallen = valstr.length;

			if (valind >= 0 && valind < rawind) {
				vallen -= valind;
				len -= rawind;
				for (var zerolen = rawind - valind; zerolen-- > 0;)
					valstr = '0' + valstr;
			}

			if (vallen < len) {
				for (var zerolen = len - vallen; zerolen-- > 0;)
					valstr += '0';
			}

			if (isNaN(val) || (raw != valstr && raw != '-' + valstr && !raw.includes('e'))) { //1e2: assumes OK
				if (!isNaN(val) && raw != valstr) //Bug ZK-1218: show Illegal value instead if input is number but too long
					return {error: zk.fmt.Text.format(msgzul.ILLEGAL_VALUE)};
				return {error: zk.fmt.Text.format(msgzul.NUMBER_REQUIRED, value)};
			}
		}

		return {val, divscale: info.divscale};
	}

	/**
	 * Coerces the value of a {@link Longbox} or a {@link Decimalbox} into text; a string is returned as it is.
	 * @internal
	 */
	formatBigNumber_(value?: zk.Long | zk.BigDecimal | string): string {
		var fmt = this._format;
		return value != null ? typeof value == 'string' ? value :
			fmt ? zk.fmt.Number.format(fmt, value.$toString(), this._rounding!, this._localizedSymbols)
			: value.$toLocaleString() : '';
	}

	override doKeyPress_(evt: zk.Event): void {
		//Bug ZK-1373: ALTGR + 3 key in Spanish keyboard is a combination of Ctrl + Alt + 3 for € sign.
		if (evt.ctrlKey && evt.altKey)
			evt.stop();
		if (!this._shallIgnore(evt, this.getAllowedKeys_()))
			super.doKeyPress_(evt);
	}

	override doPaste_(evt: zk.Event): void {
		//Bug ZK-3838: add a paste event dealer
		var inp = this.getInputNode(),
			val = (evt.domEvent!.originalEvent as ClipboardEvent).clipboardData!.getData('text').trim();
		// ZK-5848: After ZK-4261, numberInputElement doesn't check for disabled status before pasting content to input
		if (!this.isDisabled() && !this.isReadonly() && !this._shallIgnore(evt, this.getAllowedKeys_())
			&& new RegExp('^[' + this.getAllowedKeys_().replace(/[-[\]{}()*+?.,\\^$|#\s]/g, '\\$&') + ']+$').test(val))
			inp!.value = val;
		evt.stop();
		super.doPaste_(evt);
	}

	/**
	 * Returns the type of the input element.
	 * @returns the type, such as `text`.
	 * @defaultValue `text`
	 */
	override getType(): string {
		return this._type;
	}

	override domAttrs_(no?: zk.DomAttrsOptions): string {
		var /*safe*/ attr = super.domAttrs_(no);
		if ((!no || !no.text) && zk.mobile)
			attr += ' inputmode="decimal"';
		return attr;
	}
}