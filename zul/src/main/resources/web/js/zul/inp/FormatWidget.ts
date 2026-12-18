/* FormatWidget.ts

	Purpose:

	Description:

	History:
		Fri Jan 16 12:54:29     2009, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A skeletal implementation for an input box with format.
 *
 * @remarks
 * The text of the input is the value formatted by {@link getFormat}, and is
 * parsed back when the user leaves the input.
 */
@zk.WrapClass('zul.inp.FormatWidget')
export class FormatWidget<ValueType> extends zul.inp.InputWidget<ValueType> {
	/** @internal */
	_format?: string;
	/** @internal */
	_shortcut?: string;
	/** @internal */
	_localizedSymbols?: zk.LocalizedSymbols;
	getTimeZone?(): string | undefined;

	/**
	 * Sets the format, and shows the value in the new format.
	 * @param format - the format, whose syntax depends on the widget.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link getFormat}
	 */
	setFormat(format: string, opts?: Record<string, boolean>): this {
		const o = this._format;
		this._format = format;

		if (o !== format || opts?.force) {
			var inp = this.getInputNode();
			if (inp)
				inp.value = this.coerceToString_(this._value);
		}
		return this;
	}

	/**
	 * Returns the format.
	 * @returns the format, or `undefined` until the server sends it. The server sends
	 * its real format: the format property, or the one from the format sheet.
	 * @defaultValue `undefined`
	 */
	getFormat(): string | undefined {
		return this._format;
	}

	override doFocus_(evt: zk.Event): void {
		super.doFocus_(evt);
		if (this._shortcut)
			this.getInputNode()!.value = this._shortcut;
	}

	override updateChange_(clear?: boolean): boolean {
		var upd = super.updateChange_();
		if (clear)
			delete this._shortcut;
		return upd;
	}
}