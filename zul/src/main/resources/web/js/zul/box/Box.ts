/* Box.ts

	Purpose:

	Description:

	History:
		Wed Nov  5 12:10:53     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * The box widgets, such as hbox and vbox.
 * @internal
 */

function _spacing0(spacing?: string): boolean {
	return !!spacing && spacing.startsWith('0') && !zk.parseInt(spacing);
}
function _spacingHTML(box: zul.box.Box, child: zk.Widget): string {
	var oo = '',
		spacing = box._spacing,
		spacing0 = _spacing0(spacing),
		vert = box.isVertical(),
		spstyle = spacing && spacing != 'auto' ? (vert ? 'height:' : 'width:') + spacing : '';

	oo += '<t' + (vert ? 'r' : 'd') + ' id="' + /*safe*/ child.uuid
		+ '-chdex2" class="' + box.$s('separator') + '"';

	var s = spstyle;
	if (spacing0 || !child.isVisible()) s = 'display:none;' + s;
	if (s) oo += ' style="' + s + '"';

	oo += '>' + (vert ? '<td>' : '') + /*safe*/ zUtl.img0 + (vert ? '</td></tr>' : '</td>');
	return oo;
}

//notice it is invoked as a member of Box (so no need to pass box as argument
function _fixTd(this: zul.box.Box): void {
	//when align is stretched must release the children, then must "shrink td" manually
	var vert = this.isVertical();
	if (this._isStretchAlign() || (vert && this._nhflex) || (!vert && this._nvflex)) {
		for (var child = this.firstChild; child; child = child.nextSibling) {
			if (child.isVisible()) {
				var c = child.$n();
				if (vert) {
					if (child._nhflex && child._nhflex > 0) // B50-ZK-159: skip when min flex
						child.setFlexSize_({width: 'auto'});
					else if (c && this._isStretchAlign()) {//release width of children might cause wider box
								//bug 2951825, widget not necessary with HTML dom element(<script>)
								//add StretchAlign checking, see revision: 13172
						var oldwidth = c.style.width;
						if (oldwidth) {
							var oldoffwidth = c.offsetWidth;
							c.style.width = ''; //release the width of children so td can shrink
							if (c.offsetWidth > oldoffwidth)
								c.style.width = oldwidth;
						}
					}
					if (!(child instanceof zul.wgt.Cell) && this._nhflex) {
						var chdex = child.$n('chdex');
						chdex!.style.width = '';
					}
				} else {
					if (child._nvflex && child._nvflex > 0) // B50-ZK-159: skip when min flex
						child.setFlexSize_({height: 'auto'});
					else if (c && this._isStretchAlign()) {//release height of children might cause higher box
								//bug 2951825, widget not necessary with HTML dom element(<script>)
								//add StretchAlign checking, see revision: 13172
						var oldheight = c.style.height;
						if (oldheight) {
							var oldoffheight = c.offsetHeight;
							c.style.height = ''; //release the height of children so td can shrink
							if (c.offsetHeight > oldoffheight)
								c.style.height = oldheight;
						}
					}
					if (!(child instanceof zul.wgt.Cell) && this._nvflex) {
						var chdex = child.$n('chdex');
						chdex!.style.height = '';
					}
				}
			}
		}
	}
	//Safari/chrome will not extend the height of td to as tr (B30-2088496.zul)
	//but cannot always give pixels if size determined by contents (big gap in B30-1769047.zul)
	var nh: string;
	if (zk.webkit && !vert && (nh = this.$n()!.style.height)) {
		var td = this.$n('frame')!;
		td.style.height = '';
		td.style.height = nh.indexOf('%') > 0 ?
			jq.px0(td.offsetHeight) : nh; // B50-ZK-559
	}
}

/**
 * A box, the box model of XUL: it lays out its children in one row (hbox) or one
 * column (vbox) of a table. A {@link Splitter} child lets the user resize the
 * children on both sides of it. {@link Hlayout} and {@link Vlayout} are lighter
 * alternatives.
 *
 * The default {@link getZclass} is `z-vbox` if vertical, and `z-hbox` if horizontal.
 */
@zk.WrapClass('zul.box.Box')
export class Box extends zul.Widget {
	/** @internal */
	override _mold = 'vertical';
	/** @internal */
	_align = 'start';
	/** @internal */
	_pack = 'start';
	/** @internal */
	_sizedByContent = true;
	/** @internal */
	_spacing?: string;
	/** @internal */
	_sizes?: string[];
	/** @internal */
	_widths?: string[];
	/** @internal */
	_splitterKid = false;
	/** @internal */
	_stretchPack?: boolean;
	/** @internal */
	_watchBound?: boolean;
	/** @internal */
	_pack2?: string;
	/** @internal */
	_watchTd?: boolean;
	/** @internal */
	_watchAlign?: boolean;

	/**
	 * Sets the alignment of cells of this box in the 'opposite' direction
	 * (`start`, `center`, `end`, `stretch`). The box is redrawn if it changed.
	 * The value is not validated.
	 * @param align - the alignment in the 'opposite' direction. If empty or null,
	 * the browser's default is used.
	 * @param opts - set `force` to `true` to redraw even if the value is unchanged
	 * @returns this widget
	 * @see getAlign
	 */
	setAlign(align: string, opts?: Record<string, boolean>): this {
		const o = this._align;
		this._align = align;

		if (o !== align || opts?.force) {
			this.rerender(); //TODO: a better algoithm
		}

		return this;
	}

	/**
	 * Returns the alignment of cells of a box in the 'opposite' direction
	 * (`start`, `center`, `end` or `stretch`).
	 *
	 * The align attribute specifies how child elements of the box are aligned,
	 * when the size of the box is larger than the total size of the children. For
	 * boxes that have horizontal orientation, it specifies how its children will
	 * be aligned vertically. For boxes that have vertical orientation, it is used
	 * to specify how its children are aligned horizontally. The pack attribute
	 * ({@link getPack}) is
	 * related to the alignment but is used to specify the position in the
	 * opposite direction.
	 *
	 * - `start`: child elements are aligned starting from the left or top edge of
	 *   the box. If the box is larger than the total size of the children, the
	 *   extra space is placed on the right or bottom side.
	 * - `center`: extra space is split equally along each side of the child
	 *   elements, resulting in the children being placed in the center of the box.
	 * - `end`: child elements are placed on the right or bottom edge of the box. If
	 *   the box is larger than the total size of the children, the extra space is
	 *   placed on the left or top side.
	 * - `stretch`: child elements are stretched to fill the box.
	 *
	 * An empty value is drawn like `start`.
	 * @returns the alignment
	 * @defaultValue `"start"`
	 */
	getAlign(): string {
		return this._align;
	}

	/**
	 * Sets the alignment of cells of this box (`start`, `center`, `end`) plus an
	 * `stretch` option. The box is redrawn if it changed.
	 * @param pack - the alignment, such as `"center"` or `"stretch,end"`; see
	 * {@link getPack}. If empty or null, it is the same as `"start"`.
	 * @param opts - set `force` to `true` to redraw even if the value is unchanged
	 * @returns this widget
	 * @see getPack
	 */
	setPack(pack: string, opts?: Record<string, boolean>): this {
		const o = this._pack;
		this._pack = pack;

		if (o !== pack || opts?.force) {
			this.rerender(); //TODO: a better algoithm
		}

		return this;
	}

	/**
	 * Returns the pack alignment of cells of this box
	 * (`start`, `center`, `end`) plus an indication `stretch` option.
	 *
	 * The pack attribute specifies where child elements of the box are placed
	 * when the box is larger than the size of the children. For boxes with
	 * horizontal orientation, it is used to indicate the position of children
	 * horizontally. For boxes with vertical orientation, it is used to indicate
	 * the position of children vertically. The align attribute
	 * ({@link getAlign}) is used to specify
	 * the position in the opposite direction.
	 *
	 * - `start`: child elements are aligned starting from the left or top edge of
	 *   the box. If the box is larger than the total size of the children, the
	 *   extra space is placed on the right or bottom side.
	 * - `center`: extra space is split equally along each side of the child
	 *   elements, resulting in the children being placed in the center of the box.
	 * - `end`: child elements are placed on the right or bottom edge of the box. If
	 *   the box is larger than the total size of the children, the extra space is
	 *   placed on the left or top side.
	 * - `stretch`: an extra option in addition to the (`start`, `center`, `end`)
	 *   options, written before or after one of them, such as `"stretch,center"`.
	 *   The extra space is then placed proportionally and evenly along each child
	 *   element. With `"stretch,start"`, the evenly allocated space of each child
	 *   is placed on the right or bottom side of the child; with `"stretch,center"`,
	 *   it is split equally along each side of the child; with `"stretch,end"`,
	 *   it is placed on the left or top side of the child. A simple `"stretch"` is
	 *   the same as `"stretch,start"`.
	 *
	 * If there is a {@link Splitter} child inside this box, the box behaves as if
	 * the `stretch` option has been specified, whether you really specify it or not.
	 * An empty value (the server's `null`) is the same as `"start"`.
	 * @returns the pack alignment
	 * @defaultValue `"start"`
	 */
	getPack(): string {
		return this._pack;
	}

	/**
	 * Sets the spacing between adjacent children. The box is redrawn if it changed.
	 * @param spacing - the spacing (such as `"0"`, `"5px"`, `"3pt"` or `"1em"`).
	 * A value that starts with `"0"` and whose integer part is zero, such as `"0"`,
	 * `"0px"` or `"0.5em"` (not `".5em"`), hides the separator cells.
	 * If null, empty or `"auto"`, the spacing is controlled by CSS alone.
	 * @param opts - set `force` to `true` to redraw even if the value is unchanged
	 * @returns this widget
	 * @see getSpacing
	 */
	setSpacing(spacing: string, opts?: Record<string, boolean>): this {
		const o = this._spacing;
		this._spacing = spacing;

		if (o !== spacing || opts?.force) {
			this.rerender(); //TODO: a better algoithm
		}

		return this;
	}

	/**
	 * Returns the spacing between adjacent children, or `undefined` (or `"auto"`) to
	 * leave it to CSS.
	 *
	 * The spacing is a separator cell between adjacent children, whose style class is
	 * `z-hbox-separator` or `z-vbox-separator` (the {@link getZclass} plus
	 * `-separator`), and whose width (horizontal) or height (vertical) is the spacing.
	 * @returns the spacing, or `undefined` if it is left to CSS
	 * @defaultValue `undefined` (the server's `null`; the separator cell is sized by
	 * CSS).
	 */
	getSpacing(): string | undefined {
		return this._spacing;
	}

	/**
	 * Sets whether the size of each cell depends on its content. The box is
	 * redrawn if it changed.
	 *
	 * With {@link Splitter}, you can specify the sizedByContent to be false
	 * for resizing smoothly, if it contains a grid or other sophisticated
	 * components.
	 * @param sizedByContent - whether the size of each cell depends on its content
	 * @param opts - set `force` to `true` to redraw even if the value is unchanged
	 * @returns this widget
	 * @see isSizedByContent
	 * @since 5.0.4
	 */
	setSizedByContent(sizedByContent: boolean, opts?: Record<string, boolean>): this {
		const o = this._sizedByContent;
		this._sizedByContent = sizedByContent;

		if (o !== sizedByContent || opts?.force) {
			this.rerender(); //TODO: a better algoithm
		}

		return this;
	}

	/**
	 * Returns whether the size of each cell depends on its content. If `false`, a
	 * horizontal box renders its table with a fixed layout; a vertical box ignores it.
	 * @returns `true` if the size of each cell depends on its content
	 * @defaultValue `true`
	 * @since 5.0.4
	 */
	isSizedByContent(): boolean {
		return this._sizedByContent;
	}

	/**
	 * Returns the sizes of the cells: the width of each cell if the box is
	 * horizontal, or the height if vertical. Splitters are not counted.
	 * Only the value set on the client by {@link setWidths} is returned; a box created
	 * at the server returns `undefined` even if its widths is set.
	 * @returns the sizes, such as `["100px", "50%"]`, or `undefined` if none
	 * @defaultValue `undefined`
	 * @see setWidths
	 */
	getWidths(): string[] | undefined {
		return this._widths;
	}

	/**
	 * Sets the sizes of the cells and redraws the box if they changed. They also
	 * replace the sizes the server sends as `_sizes`, which the cells are drawn with.
	 * @param widths - the sizes of the cells, one for each non-splitter child
	 * @param opts - set `force` to `true` to redraw even if the value is unchanged
	 * @returns this widget
	 * @see getWidths
	 */
	setWidths(widths: string[], opts?: Record<string, boolean>): this {
		const o = this._widths;
		this._widths = widths;

		if (o !== widths || opts?.force) {
			this._sizes = widths;
			this.rerender();
		}

		return this;
	}

	/**
	 * Sets the sizes of the cells. It is the same as {@link setWidths}.
	 * @param heights - the sizes of the cells
	 * @returns this widget
	 * @see getHeights
	 */
	setHeights(heights: string[]): this {
		return this.setWidths(heights);
	}

	/**
	 * Returns the sizes of the cells. It is the same as {@link getWidths}.
	 * @returns the sizes, or `undefined` if none
	 */
	getHeights(): string[] | undefined {
		return this.getWidths();
	}

	/**
	 * Returns whether it is a vertical box.
	 * @returns `true` if the orient is `"vertical"`
	 * @see getOrient
	 */
	isVertical(): boolean {
		return 'vertical' == this._mold;
	}

	/**
	 * Returns the orient, which is the same as the mold.
	 * @returns `"vertical"` or `"horizontal"`
	 * @defaultValue `"vertical"` (the server sends `"horizontal"` for an `hbox`)
	 */
	getOrient(): string {
		return this._mold;
	}

	override getZclass(): string {
		var zcs = this._zclass;
		return zcs != null ? zcs : this.isVertical() ? 'z-vbox' : 'z-hbox';
	}

	override onChildVisible_(child: zk.Widget): void {
		super.onChildVisible_(child);
		if (this.desktop) this._fixChildDomVisible(child, child._visible);
	}

	/**
	 * Replaces the HTML of the child, then re-applies its visibility to the cell
	 * and separator around it. If the child is a {@link Splitter}, the size
	 * of the cell is reset and a size event is fired for this box.
	 * @protected
	 */
	override replaceChildHTML_(child: zk.Widget, en: HTMLElement | string, desktop?: zk.Desktop, skipper?: zk.Skipper, _trim_?: boolean): void {
		super.replaceChildHTML_(child, en, desktop, skipper, _trim_);
		this._fixChildDomVisible(child, child._visible);
		if (child instanceof zul.box.Splitter) {
			var n = this._chdextr(child);
			if (n) {
				n.style.height = '';
				n.style.width = '';
			}
			zUtl.fireSized(this, -1); //no beforeSize
		}
	}

	/** @internal */
	_fixChildDomVisible(child: zk.Widget, visible?: boolean): void {
		var n: zk.Widget | HTMLElement | undefined = this._chdextr(child);
		if (n) n.style.display = visible ? '' : 'none';
		n = child.$n('chdex2');
		if (n) n.style.display = visible && !_spacing0(this._spacing) ? '' : 'none';

		if (this.lastChild == child) {
			n = child.previousSibling;
			if (n) {
				n = n.$n('chdex2');
				if (n) n.style.display = visible ? '' : 'none';
			}
		}
	}

	/** @internal */
	_chdextr(child: zk.Widget): HTMLElement | undefined {
		return child.$n('chdex') || child.$n();
	}

	/**
	 * Inserts the HTML of the child, enclosed in its cell (and separator), before
	 * the cell of `before`, or at the end of the table if `before` is omitted.
	 * @protected
	 */
	override insertChildHTML_(child: zk.Widget, before?: zk.Widget, desktop?: zk.Desktop): void {
		if (before) {
			jq(this._chdextr(before)).before(/*safe*/ this.encloseChildHTML_(child) as string);
		} else {
			var n = this.$n<HTMLTableElement>('real')!, tbs = n.tBodies;
			if (!tbs || !tbs.length)
				n.appendChild(document.createElement('tbody'));
			jq(this.isVertical() ? tbs[0] : tbs[0].rows[0]).append(
				/*safe*/ this.encloseChildHTML_(child, true)!);
		}
		child.bind(desktop);
	}

	/**
	 * Removes the HTML of the child, together with its cell and the separator
	 * around it.
	 * @protected
	 */
	override removeChildHTML_(child: zk.Widget, ignoreDom?: boolean): void {
		super.removeChildHTML_(child, ignoreDom);
		jq(child.uuid + '-chdex', zk).remove();
		jq(child.uuid + '-chdex2', zk).remove();
		var sib: zk.Widget | undefined;
		if (this.lastChild == child && (sib = child.previousSibling))
			jq(sib.uuid + '-chdex2', zk).remove();
	}

	/**
	 * Encloses the child with HTML tags such as `TR` or `TD`, followed by the
	 * separator of the spacing if the child has a following sibling (other than a
	 * popup).
	 * @param child - the child which will be enclosed
	 * @param prefixSpace - if `true` and the child has no following sibling other than
	 * a popup, the separator of its previous sibling is put in front of the child
	 * @param out - an array to append the HTML fragments to; if omitted, the HTML is
	 * returned
	 * @returns the HTML if `out` is omitted, or `undefined` otherwise
	 * @internal
	 */
	encloseChildHTML_(child: zk.Widget, prefixSpace?: boolean, out?: string[]): string | undefined {
		var oo: string[] = [],
			isCell = child instanceof zul.wgt.Cell;
		if (this.isVertical()) {
			/*safe*/ oo.push('<tr id="', /*safe*/ child.uuid, '-chdex"',
				/*safe*/ this._childOuterAttrs(child), '>');

			if (!isCell) {
				/*safe*/ oo.push('<td', /*safe*/ this._childInnerAttrs(child));
				//follow xul vbox spec.
				var v = this.getAlign();
				if (v && v != 'stretch') oo.push(' align="', zul.box.Box._toHalign(v)!, '"');
				oo.push('>');
			}

			child.redraw(oo);

			if (!isCell) oo.push('</td>');

			oo.push('</tr>');

		} else {
			if (!isCell) {
				/*safe*/ oo.push('<td id="', /*safe*/ child.uuid, '-chdex"',
					/*safe*/ this._childOuterAttrs(child),
					/*safe*/ this._childInnerAttrs(child),
				'>');
			}
			child.redraw(oo);
			if (!isCell)
				oo.push('</td>');
		}
		var next = child.nextSibling; //Bug ZK-1526: popup should not consider spacing
		if (next && !(next instanceof zul.wgt.Popup))
			oo.push(_spacingHTML(this, child));
		else if (prefixSpace) {
			var pre = child.previousSibling;
			if (pre) oo.unshift(_spacingHTML(this, pre));
		}

		if (!out) return oo.join('');

		for (var j = 0, len = oo.length; j < len; ++j)
			out.push(/*safe*/ oo[j]);
		return undefined;
	}

	/** @internal */
	_resetBoxSize(vert: boolean): void {
		var	vert = this.isVertical(),
			k = -1,
			szes = this._sizes;

		if (!zk.mounting) {
			if (vert) {
				for (var kid = this.firstChild; kid; kid = kid.nextSibling) {
					if (szes && !(kid instanceof zul.box.Splitter) && !(kid instanceof zul.wgt.Cell))
						++k;
					if (kid._nvflex && kid.getVflex() != 'min') {
						kid.setFlexSize_({height: '', width: ''});
						var chdex = kid.$n('chdex');
						if (chdex) {
							var n: HTMLElement | undefined;
							if ((n = kid.$n()) && (n.scrollTop || n.scrollLeft)) {// keep the scroll status
								// do nothing Bug ZK-1885: scrollable div (with vflex) and tooltip
							} else {
								chdex.style.height = szes && k < szes.length ? szes[k] : '';
								chdex.style.width = '';
							}
						}
					}
				}
			} else {
				for (var kid = this.firstChild; kid; kid = kid.nextSibling) {
					if (szes && !(kid instanceof zul.box.Splitter) && !(kid instanceof zul.wgt.Cell))
						++k;
					if (kid._nhflex && kid.getHflex() != 'min') {
						kid.setFlexSize_({height: '', width: ''});
						var chdex = kid.$n('chdex');
						if (chdex) {
							var n: HTMLElement | undefined;
							if ((n = kid.$n()) && (n.scrollTop || n.scrollLeft)) {// keep the scroll status
								// do nothing Bug ZK-1885: scrollable div (with vflex) and tooltip
							} else {
								chdex.style.width = szes && k < szes.length ? szes[k] : '';
								chdex.style.height = '';
							}
						}
					}
				}
			}
		}
	}

	//Bug ZK-1569: add minium 1px width on <td> to pass isWatchable_
	/**
	 * Sets the minimum width of the cells of the children to 1px, so that they pass
	 * the watchable check.
	 * @protected
	 */
	override afterResetChildSize_(): void {
		for (var kid = this.firstChild, vert = this.isVertical(); kid; kid = kid.nextSibling) {
			// ZK-2231: kid may not bind to desktop yet (client rod enabled)
			if (kid.desktop) {
				var chdex = vert ? kid.$n('chdex')!.firstChild : kid.$n('chdex');
				if (chdex)
					(chdex as HTMLElement).style.minWidth = '1px';
			}
		}
	}

	//bug#3042306
	/**
	 * Resets the size of the frame, and the size of the cells of the flexed children
	 * to the sizes of the cells (widths/heights), or to empty if none.
	 * @protected
	 */
	override resetSize_(orient: zk.FlexOrient): void { //@Overrid zk.Widget#resetSize_, called when beforeSize
		super.resetSize_(orient);

		// B85-ZK-3516: remove size of frame
		var n = this.$n()!;
		if (!n.scrollTop && !n.scrollLeft)
			this.$n('frame')!.style[orient == 'w' ? 'width' : 'height'] = '';

		var	vert = this.isVertical(),
		k = -1,
		szes = this._sizes;
		if (vert) {
			for (var kid = this.firstChild; kid; kid = kid.nextSibling) {
				if (szes && !(kid instanceof zul.box.Splitter) && !(kid instanceof zul.wgt.Cell))
					++k;
				if (kid._nvflex && kid.getVflex() != 'min') {
					var chdex = kid.$n('chdex');
					if (chdex) {
						if (orient == 'h')
							chdex.style.height = szes && k < szes.length ? szes[k] : '';
						if (orient == 'w')
							chdex.style.width = '';
					}
				}
			}
		} else {
			for (var kid = this.firstChild; kid; kid = kid.nextSibling) {
				if (szes && !(kid instanceof zul.box.Splitter) && !(kid instanceof zul.wgt.Cell))
					++k;
				if (kid._nhflex && kid.getHflex() != 'min') {
					var chdex = kid.$n('chdex');
					if (chdex) {
						if (orient == 'w')
							chdex.style.width = szes && k < szes.length ? szes[k] : '';
						if (orient == 'h')
							chdex.style.height = '';
					}
				}
			}
		}
	}

	/** @internal */
	_getContentSize(): {height: number; width: number} {
		//bug 3010663: boxes do not resize when browser window is resized
		var p = this.$n(),
			zkp = zk(p),
			hgh = this._vflexsz !== undefined ?
					this._vflexsz - zkp.padBorderHeight() - zkp.marginHeight()
					// B50-ZK-286: subtract scroll bar width
					: zkp.contentHeight(true),
			wdh = this._hflexsz !== undefined ?
					this._hflexsz - zkp.padBorderWidth() - zkp.marginWidth()
					// B50-ZK-286: subtract scroll bar width
					: zkp.contentWidth(true);
		return zkp ? {height: hgh, width: wdh} : {height: 0, width: 0};
	}

	/**
	 * Calculates the flex sizes of all children at once, taking the sizes of their
	 * cells into account. It always returns `false` to skip the default flex
	 * handling.
	 * @param child - the child that triggers the flex calculation
	 * @returns `false`, always
	 * @protected
	 */
	override beforeChildrenFlex_(child: zk.Widget): boolean {
		child._flexFixed = true;

		let	vert = this.isVertical(),
			vflexs: zk.Widget[] = [],
			vflexsz = vert ? 0 : 1,
			hflexs: zk.Widget[] = [],
			hflexsz = !vert ? 0 : 1,
			chdex = child.$n('chdex'),
			p = chdex ? chdex.parentNode : child.$n()!.parentNode,
			n = this.$n()!,
			zkp = zk(n),
			psz = this._getContentSize(),
			hgh = psz.height,
			wdh = psz.width,
			xc = p!.firstChild,
			k = -1,
			szes = this._sizes,
			scrWdh;

		if (!zk.mounting) {
			this._resetBoxSize(vert);
		}

		// Bug 3185686, B50-ZK-452
		if (zkp.hasVScroll())
			wdh -= (scrWdh = jq.scrollbarWidth());

		// B50-3312936.zul
		if (zkp.hasHScroll())
			hgh -= scrWdh || jq.scrollbarWidth();

		for (; xc; xc = xc.nextSibling) {
			// eslint-disable-next-line @typescript-eslint/no-unnecessary-condition
			var c = (xc as HTMLElement).id?.endsWith('-chdex') ? vert ?
					(xc.firstChild as HTMLElement).id ? xc.firstChild : (xc.firstChild as HTMLElement).firstChild : xc.firstChild : xc;

			// B70-ZK-2390
			for (; c; c = c.nextSibling)
				if (c.nodeType == 1) break;

			var zkc = zk(c),
				fixedSize = false;
			if (zkc.isVisible()) {
				const j = (c as HTMLElement).id ? (c as HTMLElement).id.indexOf('-') : 1,
					cwgt = j < 0 ? zk.Widget.$((c as HTMLElement).id) : undefined,
					boxFlexSize = this._hflexsz,
					clearWidth = zk.chrome && boxFlexSize;

				if (szes && cwgt && !(cwgt instanceof zul.box.Splitter) && !(cwgt instanceof zul.wgt.Cell)) {
					++k;
					if (k < szes.length && szes[k] && ((vert && !cwgt._nvflex) || (!vert && !cwgt._nhflex))) {
						c = xc;
						zkc = zk(c);
						fixedSize = szes[k].endsWith('px');
					}
				}
				if (clearWidth)
					n.style.width = '';
				var offhgh = fixedSize && vert ? zk.parseInt(szes![k]) :
						zkc.offsetHeight(),
					offwdh = fixedSize && !vert ? zk.parseInt(szes![k]) : zkc.offsetWidth(),
					cwdh = offwdh + zkc.marginWidth(),
					chgh = offhgh + zkc.marginHeight();

				if (clearWidth)
					n.style.width = jq.px0(boxFlexSize);
				if (cwgt && cwgt._nvflex) {
					if (cwgt !== child)
						cwgt._flexFixed = true; //tell other vflex siblings I have done it.
					if (cwgt._vflex == 'min') {
						cwgt.fixMinFlex_(c as HTMLElement, 'h');
						if (vert) hgh -= chgh;
					} else {
						vflexs.push(cwgt);
						if (vert) vflexsz += cwgt._nvflex;
					}
				} else if (vert) hgh -= chgh;

				if (cwgt && cwgt._nhflex) {
					if (cwgt !== child)
						cwgt._flexFixed = true; //tell other hflex siblings I have done it.
					if (cwgt._hflex == 'min') {
						cwgt.fixMinFlex_(c as HTMLElement, 'w');
						if (!vert) wdh -= cwdh;
					} else {
						hflexs.push(cwgt);
						if (!vert) hflexsz += cwgt._nhflex;
					}
				} else if (!vert) wdh -= cwdh;
			}
		}

		//setup the height for the vflex child
		//avoid floating number calculation error(TODO: shall distribute error evenly)
		var lastsz = hgh > 0 ? hgh : 0;
		for (var j = vflexs.length - 1; j > 0; --j) {
			const cwgt = vflexs.shift()!,
				vsz = (cwgt._nvflex! * hgh / vflexsz) | 0,
				//B50-3014664.zul offtop = cwgt.$n().offsetTop,
				isz = vsz,
				chdex = cwgt.$n('chdex')!,
				$chdex = zk(chdex),
				minus = $chdex.padBorderHeight();

			// we need to remove the chdex padding and border for border-box mode
			cwgt.setFlexSize_({height: isz - minus});
			cwgt._vflexsz = vsz - minus;

			if (!(cwgt instanceof zul.wgt.Cell)) {
				// no need to subtract padding and border for border-box mode
				chdex.style.height = jq.px0(vsz - $chdex.marginHeight());
			}

			if (vert) lastsz -= vsz;
		}
		if (vflexs.length) {
			const cwgt = vflexs.shift()!,
				// B50-3014664.zul offtop = cwgt.$n().offsetTop,
				isz = lastsz,
				chdex = cwgt.$n('chdex')!,
				$chdex = zk(chdex),
				minus = $chdex.padBorderHeight();

			// we need to remove the chdex padding and border for border-box mode
			cwgt.setFlexSize_({height: isz - minus});
			cwgt._vflexsz = lastsz - minus;

			if (!(cwgt instanceof zul.wgt.Cell)) {
				// no need to subtract padding and border for border-box mode
				chdex.style.height = jq.px0(lastsz - $chdex.marginHeight());
			}
		}

		//setup the width for the hflex child
		//avoid floating number calculation error(TODO: shall distribute error evenly)
		lastsz = wdh > 0 ? wdh : 0;
		for (var j = hflexs.length - 1; j > 0; --j) {
			const cwgt = hflexs.shift()!, //{n: node, f: hflex}
				hsz = (cwgt._nhflex! * wdh / hflexsz) | 0,
				chdex = cwgt.$n('chdex')!,
				$chdex = zk(chdex),
				minus = $chdex.padBorderWidth();

			// we need to remove the chdex padding and border for border-box mode
			cwgt.setFlexSize_({width: hsz - minus});
			cwgt._hflexsz = hsz - minus;

			if (!(cwgt instanceof zul.wgt.Cell)) {
				// no need to subtract padding and border for border-box mode
				chdex.style.width = jq.px0(hsz - $chdex.marginWidth());
			}
			if (!vert) lastsz -= hsz;
		}
		if (hflexs.length) {
			const cwgt = hflexs.shift()!,
				chdex = cwgt.$n('chdex')!,
				$chdex = zk(chdex),
				minus = $chdex.padBorderWidth();

			// we need to remove the chdex padding and border for border-box mode
			cwgt.setFlexSize_({width: lastsz - minus});
			cwgt._hflexsz = lastsz - minus;

			if (!(cwgt instanceof zul.wgt.Cell)) {
				// no need to subtract padding and border for border-box mode
				chdex.style.width = jq.px0(lastsz - $chdex.marginWidth());
			}
		}

		child.parent!.afterChildrenFlex_(child);
		child._flexFixed = false;

		return false; //to skip original _fixFlex
	}

	/** @internal */
	_childOuterAttrs(child: zk.Widget): string {
		var html = '';
		if (child instanceof zul.box.Splitter)
			html = ' class="' + child.$s('outer') + '"';
		else if (this.isVertical()) {
			if (this._isStretchPack()) {
				var v = this._pack2;
				html = ' valign="' + (v ? /*safe*/ zul.box.Box._toValign(v) : 'top') + '"';
			} else html = ' valign="top"';
		} else
			return ''; //if hoz and not splitter, display handled in _childInnerAttrs

		if (!child.isVisible()) html += ' style="display:none"';
		return html;
	}

	/** @internal */
	_childInnerAttrs(child: zk.Widget): string {
		var html = '',
			vert = this.isVertical();
		if (child instanceof zul.box.Splitter)
			return '';
				//spliter's display handled in _childOuterAttrs

		if (this._isStretchPack()) {
			var v = vert ? this.getAlign() : this._pack2;
			if (v) html += ' align="' + /*safe*/ zul.box.Box._toHalign(v) + '"';
		}

		var style = '', szes = this._sizes;
		if (szes) {
			for (var j = 0, len = szes.length, c = this.firstChild;
			c && j < len; c = c.nextSibling) {
				if (child == c) {
					style = (vert ? 'height:' : 'width:') + szes[j];
					break;
				}
				if (!(c instanceof zul.box.Splitter))
					++j;
			}
		}

		if (!vert && !child.isVisible()) style += style ? ';display:none' : 'display:none';
		if (!vert) style += style ? ';height:100%' : 'height:100%';
		return style ? html + ' style="' + style + '"' : html;
	}

	/** @internal */
	_isStretchPack(): boolean {
		//when pack has specifies 'stretch' or there are splitter kids which
		//implies pack='stretch'
		return !!(this._splitterKid || this._stretchPack);
	}

	/** @internal */
	_isStretchAlign(): boolean {
		return this._align == 'stretch';
	}

	//called by Splitter
	/** @internal */
	_bindWatch(): void {
		if (!this._watchBound) {
			this._watchBound = true;
			zWatch.listen({onSize: this, onHide: this});
		}
	}

	/** @internal */
	_unbindWatch(): void {
		if (this._watchBound) {
			zWatch.unlisten({onSize: this, onHide: this});
			delete this._watchBound;
		}
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		this._bindFixTd();
		if (this._isStretchAlign())
			this._bindAlign();
		if (this._splitterKid)
			this._bindWatch();
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		this._unbindWatch();
		this._unbindAlign();
		this._unbindFixTd();
		super.unbind_(skipper, after, keepRod);
	}

	/** @internal */
	_bindAlign(): void {
		if (!this._watchAlign) {
			this._watchAlign = true;
			zWatch.listen({onSize: [this, this._fixAlign], onHide: [this, this._fixAlign]});
		}
	}

	/** @internal */
	_unbindAlign(): void {
		if (this._watchAlign) {
			zWatch.unlisten({onSize: [this, this._fixAlign], onHide: [this, this._fixAlign]});
			delete this._watchAlign;
		}
	}

	/** @internal */
	_fixAlign(): void {
		if (this._isStretchAlign()) {
			var vert = this.isVertical(),
				td = this.$n('frame')!,
				zktd = zk(td),
				tdsz = vert ? zktd.revisedWidth(td.offsetWidth) : zktd.revisedHeight(td.offsetHeight);

			for (var child = this.firstChild, c: HTMLElement | undefined; child; child = child.nextSibling) {
				if (child.isVisible() && (c = child.$n())) {
					//20100120, Henri Chen: Strange! After set c.style.height/width, the margin is gone in safari/chrome
					if (vert)
						c.style.width = zk(c).revisedWidth(tdsz, !zk.webkit) + 'px';
					else
						c.style.height = zk(c).revisedHeight(tdsz, !zk.webkit) + 'px';
				}
			}
		}
	}

	/** @internal */
	_bindFixTd(): void {
		if (!this._watchTd) {
			this._watchTd = true;
			zWatch.listen({onSize: [this, _fixTd], onHide: [this, _fixTd]});
		}
	}

	/** @internal */
	_unbindFixTd(): void {
		if (this._watchTd) {
			zWatch.unlisten({onSize: [this, _fixTd], onHide: [this, _fixTd]});
			delete this._watchTd;
		}
	}

	/** @internal */
	_configPack(): void {
		var w = this._pack;
		if (w) {
			var v = w.split(',');
			if (v[0].trim() == 'stretch') {
				this._stretchPack = true;
				this._pack2 = v.length > 1 ? v[1].trim() : undefined;
			} else {
				this._stretchPack = v.length > 1 && v[1].trim() == 'stretch';
				this._pack2 = v[0].trim();
			}
		} else {
			delete this._pack2;
			delete this._stretchPack;
		}
	}

	/**
	 * Fixes the sizes of the cells if this box has a {@link Splitter} child, so that
	 * the first drag of the splitter moves as expected. Listened to when a splitter
	 * is in this box.
	 */
	override onSize(): void {
		if (!this._splitterKid) return;
		// eslint-disable-next-line @typescript-eslint/non-nullable-type-assertion-style
		var vert = this.isVertical(), real = this.$n('real') as HTMLTableElement;
		real.style.height = real.style.width = '100%';

		//Note: we have to assign width/height first
		//Otherwise, the first time dragging the splitter won't be moved
		//as expected (since style.width/height might be "")

		var nd = vert ? real.rows : real.rows[0].cells,
			total = vert ? zk(real).revisedHeight(real.offsetHeight) :
							zk(real).revisedWidth(real.offsetWidth),
			sizes = this._sizes;

		for (var i = nd.length; i--;) {
			var d = nd[i];
			if (zk(d).isVisible())
				if (vert) {
					var diff = d.offsetHeight;
					if (d.id && !d.id.endsWith('-chdex2')) { //TR
						//Bug 1917905: we have to manipulate height of TD in Safari
						if ((d as HTMLTableRowElement).cells.length) {
							var c = (d as HTMLTableRowElement).cells[0];
							c.style.height = zk(c).revisedHeight(i ? diff : total) + 'px';
							d.style.height = '';
						} else {
							d.style.height = zk(d).revisedHeight(i ? diff : total) + 'px';
						}
					}
					total -= diff;
				} else {
					var diff = d.offsetWidth;
					//!sizes  B50-ZK-887: hbox's widths properties specified in Chrome is not precise
					//if user set the widths , we freeze the with directly
					if (!sizes && d.id && !d.id.endsWith('-chdex2')) //TD
						d.style.width = zk(d).revisedWidth(i ? diff : total) + 'px';
					total -= diff;
				}
		}
	}

	/**
	 * Fixes the sizes of the cells when this box (or an ancestor) is hidden, the
	 * same as {@link onSize}.
	 */
	onHide(): void {
		this.onSize();
	}

	/**
	 * Returns `undefined`: a box is laid out by tables and does not use CSS flex.
	 * @protected
	 */
	override getFlexContainer_(): HTMLElement | undefined {
		return undefined;
	}

	/** @internal */
	static _toValign(v?: string): string | undefined {
		return v ? 'start' == v ? 'top' : 'center' == v ? 'middle' :
			'end' == v ? 'bottom' : v : undefined;
	}

	/** @internal */
	static _toHalign(v?: string): string | undefined {
		return v ? 'start' == v ? 'left' : 'end' == v ? 'right' : v : undefined;
	}
}
