/* Content.ts

	Purpose:
		
	Description:
		
	History:
		Tue Aug  9 19:33:37 TST 2011, Created by tomyeh

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

*/
/**
 * The widget of a tag whose content is rendered as is, `org.zkoss.zhtml.impl.ContentTag`,
 * such as `org.zkoss.zhtml.Script`.
 *
 * The content is written directly into the page, so it cannot have children.
 */
@zk.WrapClass('zhtml.Content')
export class Content extends zhtml.Widget {
	/** @internal */
	_content?: string;
	/** The HTML to render after the content, if any. */
	epilog?: string;

	/**
	 * Returns the content, which is rendered as is.
	 * @returns the content, or `undefined` if the server has not sent it
	 */
	getContent(): string | undefined {
		return this._content;
	}

	/**
	 * Sets the content.
	 *
	 * The widget is rendered again if the value changes or `opts.force` is `true`.
	 * @param content - the content
	 * @param opts - set `force` to `true` to render again even if the value is unchanged
	 * @returns this widget
	 * @see {@link getContent}
	 */
	setContent(content: string, opts?: Record<string, boolean>): this {
		const o = this._content;
		this._content = content;

		if (o !== content || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Renders {@link prolog}, the content and {@link epilog} in this order.
	 *
	 * A `</` followed by `script>` in the content is written as `<\/script>`, so the
	 * browser does not end an enclosing script early.
	 * @param out - the array to which the HTML fragments are appended
	 */
	override redraw(out: string[]): void {
		var s = this.prolog;
		if (s) out.push(/*safe*/ s);

		// B65-ZK-1836
		out.push((this._content ?? '').replace(/<\/(?=script>)/ig, '<\\/'));

		s = this.epilog;
		if (s) out.push(/*safe*/ s);
	}
}