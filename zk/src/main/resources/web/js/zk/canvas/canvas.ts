/* canvas.ts

	Purpose:
		
	Description:
		
	History:
		Mon Dec 28 12:26:39 TST 2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

*/
/**
 * Canvas - 2D command-based drawing.
 * Specify this package (`zk.canvas`) in the `depends` attribute if one of your
 * packages would like to use the canvas function. For example,
 * ```xml
 * //zk.wpd
 * <package name="foo.whatever" language="xul/html" depends="zk.canvas">
 * ```
 */
/**
 * @class zk.canvas.Canvas
 * Utilities to create and manipulate the canvas element.
 * @since 5.0.2
 */
export var Canvas = {
	/**
	 * Creates a canvas element.
	 * The element is not attached to the document; the caller appends it.
	 * A `width` or `height` that is omitted or `0` leaves the browser default
	 * (300 x 150) in place.
	 *
	 * @example
	 * Drawing on a new canvas
	 * ```ts
	 * var main = jq("#main");
	 * var canvas = zk.canvas.Canvas.create(main[0].clientWidth, main[0].clientHeight);
	 * main.append(canvas);
	 * var ctx = canvas.getContext("2d");
	 * ctx.fillStyle = "rgb(200,0,0)";
	 * ctx.fillRect (10, 10, 55, 50);
	 *
	 * ctx.fillStyle = "rgba(0, 0, 200, 0.5)";
	 * ctx.fillRect (30, 30, 255, 50);
	 * ```
	 *
	 * @param width - the width in pixels. Ignored if not specified.
	 * Notice that it accepts only integer (unlike other DOM element)
	 * @param height - the height in pixels. Ignored if not specified.
	 * Notice that it accepts only integer (unlike other DOM element)
	 * @returns the new `canvas` element
	 */
	create(width?: number, height?: number): HTMLCanvasElement {
		var el = document.createElement('canvas');
		if (width) el.width = zk.parseInt(width);
		if (height) el.height = zk.parseInt(height);
		return el;
	}
};
zk.canvas.Canvas = Canvas;