/* Imagemap.ts

	Purpose:

	Description:

	History:
		Thu Mar 26 15:54:00     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * An image map: an image whose child {@link zul.wgt.Area} widgets are the clickable
 * regions.
 *
 * A click on an area sends `onClick` with the ID of the area; a click on an image map
 * without any area sends `onClick` with the `x` and `y` coordinates (in pixels,
 * relative to the image).
 */
@zk.WrapClass('zul.wgt.Imagemap')
export class Imagemap extends zul.wgt.Image {
	/** @internal */
	static _doneURI?: string;
	/** @internal */
	static _stamp?: number;

	/**
	 * Returns the width of the image.
	 * @returns the width, or `undefined` if it is not set
	 */
	override getWidth(): string | undefined {
		return this._width;
	}

	/**
	 * Sets the width, which is applied to the image (not the enclosing element).
	 * @param width - the width, a CSS length
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 */
	override setWidth(width: string, opts?: Record<string, boolean>): this {
		const o = this._width;
		this._width = width;

		if (o !== width || opts?.force) { // B50-ZK-478
			var n = this.getImageNode();
			if (n)
				n.style.width = width;
		}

		return this;
	}

	/**
	 * Returns the height of the image.
	 * @returns the height, or `undefined` if it is not set
	 */
	override getHeight(): string | undefined {
		return this._height;
	}

	/**
	 * Sets the height, which is applied to the image (not the enclosing element).
	 * @param height - the height, a CSS length
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 */
	override setHeight(height: string, opts?: Record<string, boolean>): this {
		const o = this._height;
		this._height = height;

		if (o !== height || opts?.force) { // B50-ZK-478
			var n = this.getImageNode();
			if (n)
				n.style.height = height;
		}

		return this;
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);

		if (!jq('#zk_hfr_')[0])
			jq.newFrame('zk_hfr_', undefined,
				zk.webkit ? 'position:absolute;top:-1000px;left:-1000px;width:0;height:0;display:inline'
					: undefined/*invisible*/);
			//creates a hidden frame. However, in safari, we cannot use invisible frame
			//otherwise, safari will open a new window
	}

	/**
	 * Returns the image node, the `real` sub-element.
	 * @returns the image element, or `undefined` if it is not rendered
	 */
	override getImageNode(): HTMLImageElement | undefined {
		return this.$n('real');
	}

	/**
	 * Returns the node that holds the areas, the `map` sub-element.
	 * @returns the map element, or `undefined` if it is not rendered
	 */
	override getCaveNode(): HTMLElement | undefined {
		return this.$n('map');
	}

	override onChildAdded_(child: zk.Widget): void {
		super.onChildAdded_(child);
		if (this.desktop && this.firstChild == this.lastChild)
			this._fixchd(true);
	}

	override onChildRemoved_(child: zk.Widget): void {
		super.onChildRemoved_(child);
		if (this.desktop && !this.firstChild)
			this._fixchd(false);
	}

	/** @internal */
	_fixchd(bArea: boolean): void {
		var mapid = this.uuid + '-map',
			img = this.getImageNode()!;
		img.useMap = bArea ? '#' + mapid : '';
		img.isMap = !bArea;
	}

	/**
	 * Appends the size as a style and `usemap` (with areas) or `ismap` (without) to
	 * the attributes of the image.
	 * @returns the attributes
	 * @protected
	 */
	override contentAttrs_(): string {
		var attr = super.contentAttrs_(),
			w = this._width,
			h = this._height;
		if (w || h) { // B50-ZK-478
			attr += ' style="';
			if (w)
				attr += 'width:' + zUtl.encodeXMLAttribute(w) + ';';
			if (h)
				attr += 'height:' + zUtl.encodeXMLAttribute(h) + ';';
			attr += '"';
		}
		return attr + (this.firstChild ? ' usemap="#' + this.uuid + '-map"' :
			' ismap="ismap"');
	}

	/**
	 * Converts a page coordinate to one relative to the image.
	 * @param x - the X coordinate relative to the page
	 * @param y - the Y coordinate relative to the page
	 * @returns the `[x, y]` offset relative to the image
	 */
	override fromPageCoord(x: number, y: number): zk.Offset {
		//2997402: Imagemap rightclick/doubleclick wrong coordinates
		var ofs = zk(this.getImageNode()).revisedOffset();
		return [x - ofs[0], y - ofs[1]];
	}

	/** @internal */
	_doneURI(): string {
		var Imagemap = zul.wgt.Imagemap,
			url = Imagemap._doneURI;
		return url ? url :
			Imagemap._doneURI = zk.IMAGEMAP_DONE_URI ? zk.IMAGEMAP_DONE_URI :
				zk.ajaxURI('/web/zul/html/imagemap-done.html', {desktop: this.desktop, au: true});
	}

	/**
	 * Called by `imagemap-done.html` when an `ismap` image is clicked; it sends
	 * `onClick` with the coordinates to the server.
	 * @param href - the URL that the browser followed, which carries the ID of the
	 * widget and the coordinates
	 */
	static onclick(href: string): void {
		if (zul.wgt.Imagemap._toofast()) return;

		var j = href.indexOf('?');
		if (j < 0) return;

		var k = href.indexOf('?', ++j);
		if (k < 0) return;

		var id = href.substring(j, k),
			wgt = zk.Widget.$(id);
		if (!wgt) return; //component might be removed

		j = href.indexOf(',', ++k);
		if (j < 0) return;

		wgt.fire('onClick', {
			x: zk.parseInt(href.substring(k, j)),
			y: zk.parseInt(href.substring(j + 1))
		}, {ctl: true});
	}

	/** @internal */
	static _toofast(): boolean {
		if (zk.gecko) { //bug 1510374
			var Imagemap = zul.wgt.Imagemap,
				now = jq.now();
			if (Imagemap._stamp && now - Imagemap._stamp < 800)
				return true;
			Imagemap._stamp = now;
		}
		return false;
	}
}