/* Image.ts

	Purpose:

	Description:

	History:
		Thu Mar 26 15:07:07     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * An image: an HTML IMG element whose source is {@link getSrc}.
 */
@zk.WrapClass('zul.wgt.Image')
export class Image extends zul.Widget<HTMLImageElement> {
	/** @internal */
	_src?: string;
	/** @internal */
	_hover?: string;
	/** @internal */
	_align?: string;
	/** @internal */
	_hspace?: string;
	/** @internal */
	_vspace?: string;
	/** @internal */
	_preloadImage?: boolean;

	/**
	 * Returns the source URI of the image.
	 * @returns the source URI, or `undefined` if it is not set
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getSrc(): string | undefined {
		return this._src;
	}

	/**
	 * Sets the source URI of the image.
	 * @param src - the URI of the image source; `null` or empty clears it
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getSrc
	 */
	setSrc(src: string, opts?: Record<string, boolean>): this {
		const o = this._src;
		this._src = src;

		if (o !== src || opts?.force) {
			if (src && this._preloadImage) zUtl.loadImage(src);
			var n = this.getImageNode();
			if (n) n.src = src || '';
		}

		return this;
	}

	/**
	 * The same as {@link getSrc}; the stateless mode treats it as the `src` attribute.
	 * @returns the source URI
	 */
	getContent(): string | undefined {
		return this.getSrc();
	}
	/**
	 * The same as {@link setSrc}; the stateless mode treats it as the `src` attribute.
	 * @param content - the URI of the image source
	 * @param opts - see {@link setSrc}
	 * @returns this widget
	 */
	setContent(content: string, opts?: Record<string, boolean>): this {
		return this.setSrc(content, opts);
	}

	/**
	 * Returns the URI of the hover image.
	 * The hover image is used when the mouse is moving over this component.
	 * @returns the URI of the hover image, or `undefined` if it is not set
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getHover(): string | undefined {
		return this._hover;
	}

	/**
	 * Sets the URI of the hover image.
	 * The hover image is used when the mouse is moving over this component.
	 * @param hover - the URI of the hover image
	 * @returns this widget
	 * @see getHover
	 */
	setHover(hover: string): this {
		this._hover = hover;
		return this;
	}

	/**
	 * Returns the alignment of the image.
	 * @returns the alignment, or `undefined` if it is not set
	 * @defaultValue `undefined` (use browser default; the server's `null`).
	 * @deprecated as of release 6.0.0, use CSS instead.
	 */
	getAlign(): string | undefined {
		return this._align;
	}

	/**
	 * Sets the alignment: one of top, texttop, middle, absmiddle,
	 * bottom, absbottom, baseline, left, right and center.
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
			var n = this.getImageNode();
			if (n) n.align = align || '';
		}

		return this;
	}

	/**
	 * Returns the number of pixels of extra space to the left and right
	 * side of the image.
	 * @returns the number of pixels, or `undefined` if it is not set
	 * @defaultValue `undefined` (use browser default; the server's `null`).
	 * @deprecated as of release 6.0.0, use CSS instead.
	 */
	getHspace(): string | undefined {
		return this._hspace;
	}

	/**
	 * Sets number of pixels of extra space to the left and right side of the image.
	 * @param hspace - the number of pixels
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getHspace
	 * @deprecated as of release 6.0.0, use CSS instead.
	 */
	setHspace(hspace: string, opts?: Record<string, boolean>): this {
		const o = this._hspace;
		this._hspace = hspace;

		if (o !== hspace || opts?.force) {
			var n = this.getImageNode();
			if (n) n.hspace = hspace as unknown as number;
		}

		return this;
	}

	/**
	 * Returns the number of pixels of extra space to the top and bottom side of the
	 * image.
	 * @returns the number of pixels, or `undefined` if it is not set
	 * @defaultValue `undefined` (use browser default; the server's `null`).
	 * @deprecated as of release 6.0.0, use CSS instead.
	 */
	getVspace(): string | undefined {
		return this._vspace;
	}

	/**
	 * Sets number of pixels of extra space to the top and bottom side of the image.
	 * @param vspace - the number of pixels
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getVspace
	 * @deprecated as of release 6.0.0, use CSS instead.
	 */
	setVspace(vspace: string, opts?: Record<string, boolean>): this {
		const o = this._vspace;
		this._vspace = vspace;

		if (o !== vspace || opts?.force) {
			var n = this.getImageNode();
			if (n) n.vspace = vspace as unknown as number;
		}

		return this;
	}

	/**
	 * Returns the image node if any.
	 * @returns the image element, or `undefined` if it is not rendered
	 */
	getImageNode(): HTMLImageElement | undefined {
		return this.$n();
	}

	/**
	 * Shows the hover image, if any, then handles the event as the base class does.
	 * @protected
	 */
	override doMouseOver_(evt: zk.Event): void {
		var hover = this._hover;
		if (hover) {
			var img = this.getImageNode();
			if (img) img.src = hover;
		}
		super.doMouseOver_(evt);
	}

	/**
	 * Restores the source image, if a hover image is set, then handles the event as the
	 * base class does.
	 * @protected
	 */
	override doMouseOut_(evt: zk.Event): void {
		if (this._hover) {
			var img = this.getImageNode();
			if (img) img.src = this._src || '';
		}
		super.doMouseOut_(evt);
	}

	/**
	 * Appends {@link contentAttrs_} unless `no.content` is set.
	 * @protected
	 */
	override domAttrs_(no?: zk.DomAttrsOptions): string {
		var attrHTML = super.domAttrs_(no);
		if (!no || !no.content)
			attrHTML += /*safe*/ this.contentAttrs_();
		return attrHTML;
	}

	/**
	 * Returns the attributes (`src`, `align`, `hspace` and `vspace`) of the IMG
	 * element.
	 *
	 * This method is required only if IMG is placed in the inner.
	 * And, it also has to specify `{content:true}` when calling {@link domAttrs_}
	 * @returns the attributes
	 * @protected
	 */
	contentAttrs_(): string {
		var attr = ' src="' + zUtl.encodeXMLAttribute(this._src || '') + '"', v;
		if (v = this._align)
			attr += ' align="' + zUtl.encodeXMLAttribute(v as never) + '"';
		if (v = this._hspace)
			attr += ' hspace="' + zUtl.encodeXMLAttribute(v as never) + '"';
		if (v = this._vspace)
			attr += ' vspace="' + zUtl.encodeXMLAttribute(v as never) + '"';
		return attr;
	}
}