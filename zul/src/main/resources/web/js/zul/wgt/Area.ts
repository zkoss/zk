/* Area.ts

	Purpose:

	Description:

	History:
		Thu Mar 26 15:54:35     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * An area of a {@link zul.wgt.Imagemap}.
 *
 * A click on it is sent as the `onClick` event of the image map, with the ID of the
 * area (or its UUID if it has no ID) as the `area` data.
 */
@zk.WrapClass('zul.wgt.Area')
export class Area extends zk.Widget<HTMLAreaElement> {
	/** @internal */
	_shape?: string;
	/** @internal */
	_coords?: string;

	/**
	 * Returns the shape of this area.
	 * @returns the shape, or `undefined` if it is not set (means rectangle)
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getShape(): string | undefined {
		return this._shape;
	}

	/**
	 * Sets the shape of this area.
	 *
	 * @param shape - the shape only allows one of
	 * `null`, `"rect"`, `"rectangle"`, `"circle"`, `"circ"`, `"polygon"` and `"poly"`
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getShape
	 */
	setShape(shape: string, opts?: Record<string, boolean>): this {
		const o = this._shape;
		this._shape = shape;

		if (o !== shape || opts?.force) {
			var n = this.$n();
			if (n) n.shape = shape || '';
		}

		return this;
	}

	/**
	 * Returns the coordinates of this area; see {@link setCoords} for the format.
	 * @returns the coordinates, or `undefined` if it is not set
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getCoords(): string | undefined {
		return this._coords;
	}

	/**
	 * Sets the coords of this area.
	 * Its content depends on {@link getShape}:
	 * - circle: `x,y,r`
	 * - polygon: `x1,y1,x2,y2,x3,y3...`; the polygon is automatically closed, so it
	 *   is not necessary to repeat the first coordination
	 * - rectangle: `x1,y1,x2,y2`
	 *
	 * Note: (0, 0) is the upper-left corner.
	 * @param coords - the coordinates, separated by comma
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getCoords
	 */
	setCoords(coords: string, opts?: Record<string, boolean>): this {
		const o = this._coords;
		this._coords = coords;

		if (o !== coords || opts?.force) {
			// ZK-1892 rename the argument
			var n = this.$n();
			if (n) n.coords = coords || '';
		}

		return this;
	}

	/**
	 * Sends `onClick` of the parent image map, with the `area` data holding the ID (or
	 * UUID) of this area, and stops the event.
	 * @protected
	 */
	override doClick_(evt: zk.Event): void {
		if (zul.wgt.Imagemap._toofast()) return;

		var area = this.id || this.uuid;
		this.parent!.fire('onClick', {area: area}, {ctl: true});
		evt.stop();
	}

	/**
	 * Appends `href`, `coords` and `shape`.
	 * @protected
	 */
	override domAttrs_(no?: zk.DomAttrsOptions): string {
		var /*safe*/ attr = super.domAttrs_(no)
			+ ' href="javascript:;"', v;
		if (v = this._coords)
			attr += ' coords="' + zUtl.encodeXMLAttribute(v as string) + '"';
		if (v = this._shape)
			attr += ' shape="' + zUtl.encodeXMLAttribute(v as string) + '"';
		return attr;
	}
}