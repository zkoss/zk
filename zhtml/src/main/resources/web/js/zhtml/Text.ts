/* Text.ts

	Purpose:
		
	Description:
		
	History:
		Sun Jan  4 15:35:22     2009, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A piece of text (of DOM), the widget of `org.zkoss.zhtml.Text`.
 *
 * It has no element of its own unless it must be addressable or carries attributes:
 * then the text is wrapped in a `<span>` with the UUID as ID, otherwise only the text is
 * rendered. The text is HTML-encoded unless {@link isEncode} is `false`.
 */
@zk.WrapClass('zhtml.Text')
export class Text extends zhtml.Widget {
	/** @internal */
	_value = '';
	/** @internal */
	_encode = true;
	/**
	 * Whether the server requires the ID, so the text is wrapped in a `<span>`
	 * unless it is blank or an HTML comment.
	 */
	idRequired?: boolean;

	/**
	 * Returns whether to encode the text, such as converting `<` to `&lt;`.
	 * @returns whether the text is encoded before it is rendered
	 * @defaultValue `true`
	 * @since 5.0.8
	 */
	isEncode(): boolean {
		return this._encode;
	}

	/**
	 * Sets whether to encode the text, such as converting `<` to `&lt;`.
	 *
	 * If the widget has its own DOM element (the `<span>`), its content is rendered again
	 * when the value changes or `opts.force` is `true`; nothing is updated otherwise.
	 * @param encode - whether to encode
	 * @param opts - set `force` to `true` to update the DOM even if unchanged
	 * @returns this widget
	 * @see {@link isEncode}
	 * @since 5.0.8
	 */
	setEncode(encode: boolean, opts?: Record<string, boolean>): this {
		const o = this._encode;
		this._encode = encode;

		if (o !== encode || opts?.force) {
			var n = this.$n();
			if (n) {
				var val = this._value;
				// eslint-disable-next-line @microsoft/sdl/no-inner-html
				n.innerHTML = this._encode ? zUtl.encodeXML(val) : /*safe*/ val;
				// See Bug 2871080 and ZK-294
			}
		}

		return this;
	}

	/**
	 * Returns the text of this widget.
	 * @returns the text, which is not encoded yet
	 * @defaultValue `''`
	 */
	getValue(): string {
		return this._value;
	}

	/**
	 * Sets the text of this widget.
	 *
	 * If the widget has its own DOM element (the `<span>`), its content is replaced
	 * when the value changes or `opts.force` is `true`; nothing is updated otherwise.
	 * The text is encoded unless {@link isEncode} is `false`;
	 * then it is inserted as HTML.
	 * @param label - the text
	 * @param opts - set `force` to `true` to update the DOM even if unchanged
	 * @returns this widget
	 * @see {@link getValue}
	 */
	// eslint-disable-next-line zk/javaStyleSetterSignature
	setValue(label: string, opts?: Record<string, boolean>): this {
		const o = this._value;
		this._value = label;

		if (o !== label || opts?.force) {
			var n = this.$n();
			if (n) {
				var val = this._value;
				// eslint-disable-next-line @microsoft/sdl/no-inner-html
				n.innerHTML = this._encode ? zUtl.encodeXML(val) : /*safe*/ val;
				// See Bug 2871080 and ZK-294
			}
		}

		return this;
	}

	/**
	 * ZK 7.5 enable to preserve the line break and comment into XHTML format so
	 * we need to skip them here.
	 * @internal
	 */
	_checkContentRequired(val: string): boolean {
		if (val) {
			val = val.trim();
			if (val && !(val.startsWith('<!--') && val.endsWith('-->')))
				return true;
		}
		return false;
	}

	/**
	 * Renders the text, wrapped in a `<span>` if the widget has DOM attributes, or
	 * {@link idRequired} is set and the text is not blank or an HTML comment.
	 * @param out - the array to which the HTML fragments are appended
	 */
	override redraw(out: string[]): void {
		var attrsHTML = this.domAttrs_({ id: true, zclass: true }),
			val = this._value,
			span = !!attrsHTML || (this.idRequired && this._checkContentRequired(val));
		// Bug 3245960: enclosed text was wrapped with <span>
		if (span) out.push('<span', ' id="', this.uuid, '"', attrsHTML, '>');
		out.push(this._encode ? zUtl.encodeXML(val) : /*safe*/ val);
		// See Bug 2871080 and ZK-294
		if (span) out.push('</span>');
	}
}