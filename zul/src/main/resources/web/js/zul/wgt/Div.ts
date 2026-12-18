/* Div.ts

	Purpose:

	Description:

	History:
		Sun Oct  5 00:20:23     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * The same as HTML DIV tag.
 *
 * Note: a {@link zul.wnd.Window} without title and caption has the same visual effect
 * as {@link Div}, but {@link Div} doesn't implement IdSpace.
 * In other words, {@link Div} won't affect the uniqueness of identifiers.
 */
@zk.WrapClass('zul.wgt.Div')
export class Div extends zul.Widget {
	/** @internal */
	_align?: string;

	/**
	 * Returns the alignment of the DIV (the `align` attribute).
	 * @returns the alignment, or `undefined` if it is not set (the browser default).
	 * @defaultValue `undefined` (use browser default).
	 * @deprecated as of release 6.0.0, use CSS instead.
	 */
	getAlign(): string | undefined {
		return this._align;
	}

	/**
	 * Sets the alignment: one of `left`, `center`, `right` and `justify`.
	 * The value is written to the `align` attribute of the DIV as is.
	 * @param align - the alignment
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getAlign
	 * @deprecated as of release 6.0.0, use CSS instead.
	 */
	setAlign(align: string, opts?: Record<string, boolean>): this {
		const o = this._align;
		this._align = align;

		if (o !== align || opts?.force) {
			var n = this.$n();
			if (n)
				(n as HTMLDivElement).align = align;
		}

		return this;
	}

	/**
	 * Appends the `align` attribute to the attributes of the DIV if the alignment is
	 * set.
	 * @protected
	 */
	override domAttrs_(no?: zk.DomAttrsOptions): string {
		var align = this._align,
			/*safe*/ attr = super.domAttrs_(no);
		return align != null ? attr + ' align="' + zUtl.encodeXML(align) + '"' : attr;
	}
}