/* Panelchildren.ts

	Purpose:

	Description:

	History:
		Mon Jan 12 18:31:03     2009, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * The body of a {@link zul.wnd.Panel}: it holds the widgets shown in the panel.
 * Its parent must be a {@link zul.wnd.Panel}.
 * Note that the size of Panelchildren is automatically calculated by Panel so both
 * {@link setWidth} and {@link setHeight} are read-only; set them on the panel
 * instead.
 *
 * The default {@link getZclass} is `z-panelchildren`.
 */
@zk.WrapClass('zul.wnd.Panelchildren')
export class Panelchildren extends zul.ContainerWidget {
	override parent?: zul.wnd.Panel;

	/**
	 * Does nothing: the height is calculated by the panel. Please use
	 * {@link zul.wnd.Panel.setHeight} instead. (The server component throws
	 * `UnsupportedOperationException`.)
	 * @param height - ignored
	 * @returns this widget
	 */
	override setHeight(height?: string): this {
		// Empty on purpose. Shoudn't do anything.
		return this;
	}

	/**
	 * Does nothing: the width is calculated by the panel. Please use
	 * {@link zul.wnd.Panel.setWidth} instead. (The server component throws
	 * `UnsupportedOperationException`.)
	 * @param width - ignored
	 * @returns this widget
	 */
	override setWidth(width?: string): this {
		// Empty on purpose. Shoudn't do anything.
		return this;
	}

	/**
	 * Adds the style classes `z-panelchildren-noheader` if the panel has neither a
	 * title nor a caption, and `z-panelchildren-noborder` if it has no border.
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		const out: string[] = [],
			/*safe*/ scls = super.domClass_(no);
		if (scls)
			out.push(/*safe*/ scls);
		if (!no?.zclass) {
			const /*safe*/ zcls = this.getZclass(),
				parent = this.parent!;
			if (!parent.getTitle() && !parent.caption)
				out.push(/*safe*/ zcls + '-noheader');
			if (!parent._bordered())
				out.push(/*safe*/ zcls + '-noborder');
		}
		return out.join(' ');
	}

	/**
	 * Updates the style, then fires a size event for the panel.
	 * @protected
	 */
	override updateDomStyle_(): void {
		super.updateDomStyle_();
		if (this.desktop)
			zUtl.fireSized(this.parent!);
	}
}