/* FooterWidget.ts

	Purpose:

	Description:

	History:
		Tue Jul 27 09:24:17 TST 2010, Created by jimmy

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A skeletal implementation for a footer, i.e. a cell of the footer row of a mesh
 * widget, such as a grid, a listbox or a tree.
 * @since 5.0.4
 */
@zk.WrapClass('zul.mesh.FooterWidget')
export abstract class FooterWidget extends zul.LabelImageWidget<HTMLTableCellElement> {
	override parent!: zul.mesh.HeadWidget | undefined;
	/** @internal */
	_span = 1;
	/** @internal */
	_align?: string;
	/** @internal */
	_valign?: string;

	/**
	 * @returns number of columns to span this footer.
	 * @defaultValue `1`.
	 */
	getSpan(): number {
		return this._span;
	}

	/**
	 * Sets the number of columns to span this footer.
	 * It is the same as the colspan attribute of HTML TD tag.
	 * The DOM is updated at once if the footer is bound.
	 *
	 * @param span - the number of columns to span
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see {@link getSpan}
	 */
	setSpan(span: number, opts?: Record<string, boolean>): this {
		const o = this._span;
		this._span = span;

		if (o !== span || opts?.force) {
			var n = this.$n();
			if (n) n.colSpan = span;
		}

		return this;
	}

	/**
	 * @returns the horizontal alignment of this footer.
	 * @defaultValue `undefined`. No alignment is set then, so the footer takes
	 * the alignment of the header in the same column if it has one, or else the
	 * alignment is left unless CSS specifies otherwise.
	 */
	getAlign(): string | undefined {
		return this._align;
	}

	/**
	 * Sets the horizontal alignment of this footer.
	 * It sets the `align` attribute of the footer cell at once if the footer is
	 * bound.
	 *
	 * @param align - the alignment, such as `left`, `center` or `right`
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see {@link getAlign}
	 */
	setAlign(align: string, opts?: Record<string, boolean>): this {
		const o = this._align;
		this._align = align;

		if (o !== align || opts?.force) {
			var n = this.$n();
			if (n) n.align = align;
		}

		return this;
	}

	/**
	 * @returns the vertical alignment of this footer.
	 * @defaultValue `undefined`. No alignment is set then, so the footer takes
	 * the alignment of the header in the same column if it has one, or else the
	 * alignment is decided by CSS.
	 */
	getValign(): string | undefined {
		return this._valign;
	}

	/**
	 * Sets the vertical alignment of this footer.
	 * It sets the `vAlign` property of the footer cell at once if the footer is
	 * bound.
	 *
	 * @param valign - the alignment, such as `top`, `middle` or `bottom`
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see {@link getValign}
	 */
	setValign(valign: string, opts?: Record<string, boolean>): this {
		const o = this._valign;
		this._valign = valign;

		if (o !== valign || opts?.force) {
			var n = this.$n();
			if (n) n.vAlign = valign;
		}

		return this;
	}

	/**
	 * @returns the mesh widget that this belongs to, or `undefined` if it has no
	 * parent.
	 */
	getMeshWidget(): zul.mesh.MeshWidget | undefined {
		return this.parent ? this.parent.parent : undefined;
	}

	/**
	 * @returns the header widget (such as a column) that is in the same column as
	 * this footer, or `undefined` if not available.
	 */
	getHeaderWidget(): zul.mesh.HeaderWidget | undefined {
		var meshWidget = this.getMeshWidget();
		if (meshWidget) {
			var cs = meshWidget.getHeadWidget();
			if (cs)
				return cs.getChildAt<zul.mesh.HeaderWidget>(this.getChildIndex());
		}
		return undefined;
	}

	/**
	 * Adds the alignment styles: if this footer has no alignment, the alignment of
	 * the header widget in the same column is used.
	 *
	 * @param no - the options to exclude some styles
	 * @returns the CSS style
	 */
	override domStyle_(no?: zk.DomStyleOptions): string {
		var style = '',
			header = this.getHeaderWidget();
		if (this._align)
			style += 'text-align:' + this._align + ';';
		else if (header && header._align)
			style += 'text-align:' + header._align + ';';
		if (this._valign)
			style += 'vertical-align:' + this._align + ';';
		else if (header && header._valign)
			style += 'vertical-align:' + header._valign + ';';

		return super.domStyle_(no) + style;
	}

	override domAttrs_(no?: zk.DomAttrsOptions): string {
		return super.domAttrs_(no)
			+ (this._span > 1 ? ' colspan="' + this._span + '"' : '');
	}

	override deferRedrawHTML_(out: string[]): void {
		out.push('<td', this.domAttrs_({domClass: true}), ' class="z-renderdefer"></td>');
	}
}