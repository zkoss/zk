/* Style.ts

	Purpose:

	Description:

	History:
		Wed Jan 14 15:28:14     2009, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * The style component used to specify CSS styles for the owner desktop.
 *
 * A style component can appear anywhere in a ZUML page, but it affects
 * all components in the same desktop.
 *
 * If the `src` and `content` properties are both set, the later one overrides
 * the previous one.
 *
 * The corresponding Java class is `org.zkoss.zul.Style`.
 */
@zk.WrapClass('zul.utl.Style')
export class Style extends zk.Widget {
	/** @internal */
	_src?: string;
	/** @internal */
	_content?: string;
	/** @internal */
	_media?: string;

	/**
	 * Returns the URI of an external style sheet.
	 * @returns the URI; `undefined` if not set (or if the content is set later).
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setSrc}
	 */
	getSrc(): string | undefined {
		return this._src;
	}

	/**
	 * Sets the URI of an external style sheet, and re-renders the style if it is
	 * changed.
	 *
	 * A changed `src` clears the content, as if `content` were not set.
	 * @param src - the URI of an external style sheet
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getSrc}
	 */
	setSrc(src: string, opts?: Record<string, boolean>): this {
		const o = this._src;
		this._src = src;

		if (o !== src || opts?.force) {
			delete this._content;
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns the content of this style tag.
	 * @returns the content; `undefined` if not set (or if the `src` is set later).
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setContent}
	 * @since 5.0.8
	 */
	getContent(): string | undefined {
		return this._content;
	}

	/**
	 * Sets the content of this style tag, and re-renders the style if it is changed.
	 *
	 * A changed `content` clears the `src`, as if `src` were not set.
	 * @param content - the content of this style tag.
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getContent}
	 */
	setContent(content: string, opts?: Record<string, boolean>): this {
		const o = this._content;
		this._content = content;

		if (o !== content || opts?.force) {
			delete this._src;
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns the media dependencies for this style sheet, such as `print`; it is the
	 * `media` attribute of the HTML `style` or `link` element.
	 * @returns the media; `undefined` if not set.
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setMedia}
	 * @since 5.0.3
	 */
	getMedia(): string | undefined {
		return this._media;
	}

	/**
	 * Sets the media dependencies for this style sheet; the DOM element is updated in
	 * place.
	 * @param media - the media of this style sheet.
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getMedia}
	 * @since 5.0.3
	 */
	setMedia(media: string, opts?: Record<string, boolean>): this {
		const o = this._media;
		this._media = media;

		if (o !== media || opts?.force) {
			var n = this.$n('real');
			if (n) (n as HTMLStyleElement).media = media;
		}

		return this;
	}
}