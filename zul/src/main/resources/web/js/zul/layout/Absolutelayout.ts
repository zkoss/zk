/* Absolutelayout.ts

	Purpose:

	Description:

	History:
		Mon Oct  3 11:14:17 TST 2011, Created by jumperchen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/

/**
 * A container whose children, which must be {@link Absolutechildren}, are
 * positioned absolutely at the offsets given by {@link Absolutechildren.setX}
 * and {@link Absolutechildren.setY}.
 *
 * The default {@link getZclass} is `z-absolutelayout`.
 *
 * @author ashish
 * @since 6.0.0
 */
@zk.WrapClass('zul.layout.Absolutelayout')
export class Absolutelayout extends zul.Widget {
	/**
	 * Draws a `div` with the children inside.
	 * @param out - an array to append the HTML to
	 */
	static redraw(this: zk.Widget, out: string[]): void {
		out.push('<div ', this.domAttrs_(), '>');
		for (var w = this.firstChild; w; w = w.nextSibling)
			w.redraw(out);
		out.push('</div>');
	}
}