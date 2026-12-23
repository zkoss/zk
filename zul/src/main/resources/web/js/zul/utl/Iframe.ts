/* Iframe.ts

	Purpose:

	Description:

	History:
		Thu Mar 19 11:47:53     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/** The utility widgets, such as iframe and script.
 */

/**
 * Includes an inline frame.
 *
 * Unlike HTML iframe, this component doesn't have the frameborder
 * property. Rather, use the CSS style to customize the border (like
 * any other components).
 *
 * The corresponding Java class is `org.zkoss.zul.Iframe`.
 */
@zk.WrapClass('zul.utl.Iframe')
export class Iframe extends zul.Widget<HTMLIFrameElement> {
	/** @internal */
	_scrolling = 'auto';
	/** @internal */
	_src?: string;
	/** @internal */
	_align?: string;
	/** @internal */
	_name?: string;
	/** @internal */
	_autohide = false;

	/**
	 * Returns the src.
	 * @returns the source URL; `undefined` if not set.
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setSrc}
	 */
	getSrc(): string | undefined {
		return this._src;
	}

	/**
	 * Sets the src, which loads the page into the frame at once if the widget is bound.
	 * @param src - the source URL. If null or empty, nothing is included.
	 * @param opts - `force` to reload even if the value is unchanged.
	 * @see {@link getSrc}
	 */
	setSrc(src: string, opts?: Record<string, boolean>): this {
		const o = this._src;
		this._src = src;

		if (o !== src || opts?.force) {
			var n = this.$n();
			if (n) n.src = src || '';
		}

		return this;
	}

	/**
	 * Returns the scroll bars.
	 * @returns `true`, `false`, `yes`, `no` or `auto`
	 * @defaultValue `"auto"`
	 * @see {@link setScrolling}
	 * @deprecated as of release 7.0.0, use CSS instead.
	 */
	getScrolling(): string | undefined {
		return this._scrolling;
	}

	/**
	 * Defines the scroll bars. The frame is updated in place on Firefox and Opera, and
	 * re-rendered on the other browsers.
	 * @param scrolling - `true`, `false`, `yes`, `no` or `auto`; if empty, `auto` is
	 * assumed.
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getScrolling}
	 * @deprecated as of release 7.0.0, use CSS instead.
	 */
	setScrolling(scrolling: string, opts?: Record<string, boolean>): this {
		const o = this._scrolling;
		this._scrolling = scrolling;

		if (o !== scrolling || opts?.force) {
			if (!scrolling) this._scrolling = scrolling = 'auto';
			var n = this.$n();
			if (n) {
				if (zk.gecko || zk.opera)
					n.scrolling = 'true' === scrolling ? 'yes' : 'false' === scrolling ? 'no' : scrolling;
				else
					this.rerender();
			}
		}

		return this;
	}


	/**
	 * Returns the alignment.
	 * @returns the alignment; `undefined` if not set, in which case the browser default
	 * is used.
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setAlign}
	 * @deprecated as of release 6.0.0, use CSS instead.
	 */
	getAlign(): string | undefined {
		return this._align;
	}

	/**
	 * Sets the alignment: one of top, middle, bottom, left, right and
	 * center.
	 * @param align - the alignment
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getAlign}
	 * @deprecated as of release 6.0.0, use CSS instead.
	 */
	setAlign(align: string, opts?: Record<string, boolean>): this {
		const o = this._align;
		this._align = align;

		if (o !== align || opts?.force) {
			var n = this.$n();
			if (n) n.align = align || '';
		}

		return this;
	}

	/**
	 * Returns the frame name.
	 * @returns the frame name; `undefined` if not set, in which case the browser default
	 * is used.
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setName}
	 */
	getName(): string | undefined {
		return this._name;
	}

	/**
	 * Sets the frame name.
	 * @param name - the frame name
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getName}
	 */
	setName(name: string, opts?: Record<string, boolean>): this {
		const o = this._name;
		this._name = name;

		if (o !== name || opts?.force) {
			var n = this.$n();
			if (n) n.name = name || '';
		}

		return this;
	}

	/**
	 * Returns whether to automatically hide this component if
	 * a popup or dropdown is overlapped with it.
	 *
	 * If an iframe contains PDF or other non-HTML resource,
	 * it is possible that it obscures the popup that shall be shown
	 * above it. To resolve this, you have to specify `autohide="true"`
	 * to this component, and specify the following in the page:
	 * @example
	 * ```xml
	 * <?script content="zk.useStackup='auto';"?>
	 * ```
	 * @returns `true` if the frame is hidden when a popup overlaps it.
	 * @defaultValue `false`
	 * @see {@link setAutohide}
	 */
	isAutohide(): boolean {
		return this._autohide;
	}

	/**
	 * Sets whether to automatically hide this component if
	 * a popup or dropdown is overlapped with it. Refer to {@link isAutohide} for more
	 * information.
	 * @param autohide - whether to hide it automatically
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link isAutohide}
	 */
	setAutohide(autohide: boolean, opts?: Record<string, boolean>): this {
		const o = this._autohide;
		this._autohide = autohide;

		if (o !== autohide || opts?.force) {
			var n = this.$n();
			if (n) jq(n).attr('z_autohide', autohide as unknown as string);
		}

		return this;
	}

	/**
	 * Binds the widget; the `src` is loaded after the widget is bound.
	 * @see {@link zk.Widget.bind_}
	 */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		if (this._src) {
			after?.push(() => {this.$n_().src = this._src!;});
		}
	}

	/**
	 * Returns the DOM attributes; it also adds the `src` placeholder, the `scrolling`,
	 * `align`, `name` and `z_autohide` attributes.
	 * @param no - the attributes to exclude
	 * @returns the DOM attributes
	 */
	override domAttrs_(no?: zk.DomAttrsOptions): string {
		var /*safe*/ attr = super.domAttrs_(no)
				+ ' src="' + /*safe*/ zjq.src0 + '" frameborder="0"',
		v: string | undefined | boolean = this._scrolling;
		if ('auto' != v)
			attr += ' scrolling="' + ('true' === v ? 'yes' : 'false' === v ? 'no' : v) + '"';
		if ((v = this._align))
			attr += ' align="' + zUtl.encodeXMLAttribute(v) + '"';
		if ((v = this._name))
			attr += ' name="' + zUtl.encodeXMLAttribute(v) + '"';
		if ((v = this._autohide))
			attr += ' z_autohide="' + v + '"';
		return attr;
	}
}
