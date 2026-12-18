/* Auxheader.ts

	Purpose:

	Description:

	History:
		Mon May  4 17:00:30     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * An auxiliary header, i.e. a header cell of an {@link Auxhead} that can span
 * several columns or rows.
 * @defaultValue {@link getZclass}: z-auxheader.
 */
@zk.WrapClass('zul.mesh.Auxheader')
export abstract class Auxheader extends zul.mesh.HeaderWidget {
	/** @internal */
	override _colspan = 1;
	/** @internal */
	override _rowspan = 1;

	/**
	 * @returns number of columns to span this header.
	 * @defaultValue `1`.
	 */
	getColspan(): number {
		return this._colspan;
	}

	/**
	 * Sets the number of columns to span this header.
	 * It is the same as the colspan attribute of HTML TD tag.
	 * The DOM is updated at once if the header is bound.
	 *
	 * @param colspan - the number of columns to span
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see {@link getColspan}
	 */
	setColspan(colspan: number, opts?: Record<string, boolean>): this {
		const o = this._colspan;
		this._colspan = colspan;

		if (o !== colspan || opts?.force) {
			var n = this.$n();
			if (n) {
				n.colSpan = colspan;
			}
		}

		return this;
	}

	/**
	 * @returns number of rows to span this header.
	 * @defaultValue `1`.
	 */
	getRowspan(): number {
		return this._rowspan;
	}

	/**
	 * Sets the number of rows to span this header.
	 * It is the same as the rowspan attribute of HTML TD tag.
	 * The DOM is updated at once if the header is bound.
	 *
	 * @param rowspan - the number of rows to span
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see {@link getRowspan}
	 */
	setRowspan(rowspan: number, opts?: Record<string, boolean>): this {
		const o = this._rowspan;
		this._rowspan = rowspan;

		if (o !== rowspan || opts?.force) {
			var n = this.$n();
			if (n) {
				n.rowSpan = rowspan;
			}
		}

		return this;
	}

	/**
	 * Adds the `colspan` and `rowspan` attributes if they are not `1`.
	 *
	 * @param no - the options to exclude some attributes
	 * @returns the HTML attributes
	 */
	override domAttrs_(no?: zk.DomAttrsOptions): string {
		var /*safe*/ s = super.domAttrs_(no);
		if (this._colspan != 1)
			s += ` colspan="${zUtl.encodeXMLAttribute(this._colspan as never)}"`;
		if (this._rowspan != 1)
			s += ` rowspan="${zUtl.encodeXMLAttribute(this._rowspan as never)}"`;
		return s;
	}
}