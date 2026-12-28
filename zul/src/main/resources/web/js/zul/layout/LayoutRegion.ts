/* LayoutRegion.ts

	Purpose:

	Description:

	History:
		Wed Jan  7 12:15:02     2009, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
function _setFirstChildFlex(wgt: LayoutRegion, flex: boolean, ignoreMin?: boolean): void {
	var cwgt = wgt.getFirstChild();
	if (cwgt) {
		if (flex) {
			wgt._fcvflex = cwgt.getVflex();
			wgt._fchflex = cwgt.getHflex();
			if (!ignoreMin || cwgt._vflex != 'min') // B50-ZK-237
				cwgt.setVflex('true');
			if (!ignoreMin || cwgt._hflex != 'min') // B50-ZK-237
				cwgt.setHflex('true');
		} else {
			cwgt.setVflex(wgt._fcvflex);
			cwgt.setHflex(wgt._fchflex);
			delete wgt._fcvflex;
			delete wgt._fchflex;
		}
	}
}

export interface LayoutRegionAmbit {
	x: number;
	y: number;
	w: number;
	h: number;
	ts?: number;
}

/**
 * The base widget of the regions of a {@link Borderlayout}: {@link North},
 * {@link South}, {@link East}, {@link West} and {@link Center}. Its parent must be a
 * {@link Borderlayout}, and it holds at most one child widget.
 *
 * A region except the center can be resized with a splitter ({@link setSplittable}),
 * collapsed by the user ({@link setCollapsible}) and, while collapsed, slid out to
 * preview it ({@link setSlidable}).
 *
 * Events:<br/> `onOpen` when the user collapses or opens the region, `onSize` when
 * the user resizes it with the splitter, and `onSlide` when the user slides it
 * out or back.
 */
@zk.WrapClass('zul.layout.LayoutRegion')
export class LayoutRegion extends zul.Widget {
	override parent?: zul.layout.Borderlayout;
	override previousSibling?: zul.layout.LayoutRegion;
	override nextSibling?: zul.layout.LayoutRegion;

	/** @internal */
	_open = true;
	/** @internal */
	_border = 'normal';
	/** @internal */
	_maxsize = 2000;
	/** @internal */
	_minsize = 0;
	/** @internal */
	_scrollbar?: zul.Scrollbar;
	/** @internal */
	_slidable = true;
	/** @internal */
	_closable = true;
	/** @internal */
	_nativebar = true;
	/** @internal */
	_margins = [0, 0, 0, 0];
	/** @internal */
	_cmargins = [3, 3, 3, 3]; //center
	/**
	 * The side the region slides from, set by the subclass: `"t"` (north), `"b"`
	 * (south), `"l"` (west) or `"r"` (east). It is `undefined` for the center.
	 */
	sanchor?: string;

	/** @internal */
	_collapsible = false;
	/** @internal */
	_splittable = false;
	/** @internal */
	_flex = false;
	/** @internal */
	_autoscroll = false;
	/**
	 * Whether bind_ shall listen to onResponse again after a redraw. setAutoscroll sets
	 * it; unbind_ stops listening and keeps it, so it does not tell the current state.
	 * @internal
	 */
	_shallWatchResponse?: boolean;
	/** @internal */
	_slide = false;
	/** @internal */
	_isSlide = false;
	/** @internal */
	_original?: [string, string];
	/** @internal */
	_fixBarHeight?: boolean;
	/** @internal */
	_title?: string;
	/** @internal */
	_fcvflex?: string | boolean | undefined;
	/** @internal */
	_fchflex?: string | boolean | undefined;

	/**
	 * Sets whether the child grows and shrinks vertically and horizontally to fit
	 * the space of the region, so called flexibility. The region is redrawn if it
	 * changed.
	 * @param flex - `true` to let the first child fill the region
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see isFlex
	 */
	setFlex(flex: boolean, opts?: Record<string, boolean>): this {
		const o = this._flex;
		this._flex = flex;

		if (o !== flex || opts?.force) {
			_setFirstChildFlex(this, flex);
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns whether the child grows and shrinks vertically and horizontally to fit
	 * the space of the region, so called flexibility. It is turned on
	 * automatically when a {@link Borderlayout} is added as a child (a nested layout),
	 * and off when it is removed.
	 * @returns `true` if the first child fills the region
	 * @defaultValue `false`
	 */
	isFlex(): boolean {
		return this._flex;
	}

	/**
	 * Sets the border (either `none` or `normal`). The style class of the region is
	 * updated at once.
	 * @param border - the border. If null or `"0"`, `"none"` is assumed. Other values
	 * are not validated.
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getBorder
	 */
	setBorder(border: string, opts?: Record<string, boolean>): this {
		const o = this._border;
		this._border = border;

		if (o !== border || opts?.force) {
			if (!border || '0' == border)
				this._border = 'none';

			if (this.desktop) {
				const n = this.$n('real');
				if (n)
					n._lastSize = undefined;
			}

			this.updateDomClass_();
		}

		return this;
	}

	/**
	 * Returns the border: `"normal"` or `"none"`.
	 *
	 * The border actually controls what CSS class to use: anything but `"normal"`
	 * adds the `noborder` style class.
	 *
	 * If you also specify the CSS class ({@link setSclass}), it overwrites
	 * whatever border you specify here.
	 * @returns the border
	 * @defaultValue `"normal"`
	 */
	getBorder(): string {
		return this._border;
	}

	/**
	 * Sets the title shown in the header of the region, and in the bar of the
	 * collapsed region. The region is redrawn if it changed.
	 * @param title - the title, or `undefined` or empty for none
	 * @param opts - set `force` to `true` to redraw even if the value is unchanged
	 * @returns this widget
	 * @see getTitle
	 */
	setTitle(title: string, opts?: Record<string, boolean>): this {
		const o = this._title;
		this._title = title;

		if (o !== title || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns the title shown in the header of the region, and in the bar of the
	 * collapsed region.
	 * @returns the title, or `undefined` for none
	 * @defaultValue `undefined` (the server's `null`; no header)
	 */
	getTitle(): string | undefined {
		return this._title;
	}

	/**
	 * Sets whether the region shows a splitter that lets the user resize it. The
	 * layout is re-sized at once.
	 * @param splittable - `true` to show a splitter
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see isSplittable
	 */
	setSplittable(splittable: boolean, opts?: Record<string, boolean>): this {
		const o = this._splittable;
		this._splittable = splittable;

		if (o !== splittable || opts?.force) {
			if (this.parent && this.desktop)
				this.parent.resize();
		}

		return this;
	}

	/**
	 * Returns whether the region shows a splitter that lets the user resize it.
	 * @returns `true` if the region shows a splitter
	 * @defaultValue `false`
	 */
	isSplittable(): boolean {
		return this._splittable;
	}

	/**
	 * Sets the maximum size, in pixels, the user can resize the region to with the
	 * splitter.
	 * @param maxsize - the maximum size in pixels
	 * @returns this widget
	 * @see getMaxsize
	 */
	setMaxsize(maxsize: number): this {
		this._maxsize = maxsize;
		return this;
	}

	/**
	 * Returns the maximum size, in pixels, the user can resize the region to with
	 * the splitter.
	 * @returns the maximum size in pixels
	 * @defaultValue `2000`
	 */
	getMaxsize(): number {
		return this._maxsize;
	}

	/**
	 * Sets the minimum size, in pixels, the user can resize the region to with the
	 * splitter.
	 * @param minsize - the minimum size in pixels
	 * @returns this widget
	 * @see getMinsize
	 */
	setMinsize(minsize: number): this {
		this._minsize = minsize;
		return this;
	}

	/**
	 * Returns the minimum size, in pixels, the user can resize the region to with
	 * the splitter.
	 * @returns the minimum size in pixels
	 * @defaultValue `0`
	 */
	getMinsize(): number {
		return this._minsize;
	}

	/**
	 * Sets whether the user can collapse and open the region, with the button in its
	 * header (shown only if it has a title) or on its splitter. The button of the
	 * header is shown or hidden at once.
	 * To collapse the region initially, use {@link setOpen} with `false`.
	 * @param collapsible - `true` to let the user collapse and open the region
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see isCollapsible
	 */
	setCollapsible(collapsible: boolean, opts?: Record<string, boolean>): this {
		const o = this._collapsible;
		this._collapsible = collapsible;

		if (o !== collapsible || opts?.force) {
			var btn = this.$n(this._open ? 'btn' : 'btned');
			if (btn && (!collapsible || this._closable))
				btn.style.display = collapsible ? '' : 'none';
		}

		return this;
	}

	/**
	 * Returns whether the user can collapse and open the region, with the button in
	 * its header (shown only if it has a title) or on its splitter.
	 * @returns `true` if the user can collapse and open the region
	 * @defaultValue `false`
	 */
	isCollapsible(): boolean {
		return this._collapsible;
	}

	/**
	 * Sets whether the region shows scrollbars when its content overflows. If
	 * `false`, the overflowing content is hidden.
	 * @param autoscroll - `true` to show scrollbars when the content overflows
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see isAutoscroll
	 */
	setAutoscroll(autoscroll: boolean, opts?: Record<string, boolean>): this {
		const o = this._autoscroll;
		this._autoscroll = autoscroll;

		if (o !== autoscroll || opts?.force) {
			var cave = this.$n('cave');
			if (cave) {
				var bodyEl = this.isFlex() && this.getFirstChild() ?
					this.getFirstChild()!.$n_() : cave;
				if (autoscroll) {
					if (this._nativebar) {
						bodyEl.style.overflow = 'auto';
						bodyEl.style.position = 'relative';
						this.domListen_(bodyEl, 'onScroll');
						zWatch.listen({ onResponse: this });
						this._shallWatchResponse = true;
					} else {
						zWatch.listen({ onSize: this });
					}
				} else {
					if (this._nativebar) {
						bodyEl.style.overflow = 'hidden';
						bodyEl.style.position = '';
						this.domUnlisten_(bodyEl, 'onScroll');
						zWatch.unlisten({ onResponse: this });
						this._shallWatchResponse = false;
					} else {
						zWatch.unlisten({ onSize: this });
					}
				}
				this._fireSizedIfChildFlex();
			}
		}

		return this;
	}

	/**
	 * Returns whether the region shows scrollbars when its content overflows.
	 * @returns `true` if scrollbars are shown when the content overflows
	 * @defaultValue `false`
	 */
	isAutoscroll(): boolean {
		return this._autoscroll;
	}

	/**
	 * Opens or collapses the region, with an animation unless it is disabled
	 * ({@link Borderlayout.isAnimationDisabled}). Meaningful only if
	 * {@link isCollapsible} is `true`; otherwise only the state is stored.
	 * The layout is re-sized once the change is done.
	 *
	 * When called by the application (not by the server), the user must also be
	 * allowed to close the region ({@link isClosable}), and the `onOpen` event is
	 * fired once the change is done.
	 * @param open - `true` to open the region, `false` to collapse it
	 * @param fromServer - the options; the server passes `true` (no `onOpen` is
	 * fired then), and `force` applies it even if the value is unchanged
	 * @param nonAnima - `true` to skip the animation
	 * @returns this widget
	 * @see isOpen
	 */
	setOpen(open: boolean, fromServer?: Record<string, boolean>, nonAnima?: boolean): this {
		const o = this._open;
		this._open = open;

		if (o !== open || fromServer?.force) {
			if (!this.$n() || !this.isCollapsible() || !this.parent || (!fromServer && !this._closable)) {
				return this;
			}

			nonAnima = this.parent._animationDisabled || nonAnima;

			var colled = this.$n('colled'),
				real = this.$n_('real');
			if (open) {
				// Bug 2994592
				if (fromServer) {

					// Bug 2995770
					if (!zk(this.$n()).isRealVisible()) {
						if (colled) {
							jq(real).show();
							jq(colled).hide();
						}
						return this;
					}
					var s = real.style;
					s.visibility = 'hidden';
					s.display = '';
					this._syncSize(true);
					s.visibility = '';
					s.display = 'none';
					this._open = true;
				}
				if (colled) {
					if (!nonAnima)
						zk(colled).slideOut(this, {
							anchor: this.sanchor,
							duration: 200,
							afterAnima: fromServer ? LayoutRegion.afterSlideOut :
								LayoutRegion._afterSlideOutX
						});
					else {
						jq(real).show();
						jq(colled).hide();
						zUtl.fireShown(this);
					}
				}
			} else {
				if (colled && !nonAnima)
					zk(real).slideOut(this, {
						anchor: this.sanchor,
						beforeAnima: LayoutRegion.beforeSlideOut,
						afterAnima: fromServer ? LayoutRegion.afterSlideOut :
							LayoutRegion._afterSlideOutX
					});
				else {
					if (colled)
						jq(colled).show();
					jq(real).hide();
				}
			}
			if (nonAnima) this.parent.resize();
			if (!fromServer && nonAnima) // B50-ZK-301: onOpen is fire after animation
				this.fire('onOpen', { open: open });
		}

		return this;
	}

	/**
	 * Returns whether it is open (i.e., not collapsed). Meaningful only if
	 * {@link isCollapsible} is `true`.
	 * @returns `true` if the region is open, `false` if it is collapsed
	 * @defaultValue `true`
	 */
	isOpen(): boolean {
		return this._open;
	}

	/**
	 * Slides the collapsed region out (previews it) or back, with an animation.
	 * Meaningful only if {@link isCollapsible} is `true` and {@link isOpen} is
	 * `false`. The `onSlide` event is fired unless the call comes from the server.
	 * @param slide - `true` to slide it out, `false` to slide it back; the direction
	 * actually follows the current state, so a call toggles it
	 * @param fromServer - the options; the server passes `true` (no `onSlide` is
	 * fired then), and `force` applies it even if the value is unchanged
	 * @param nonAnima - `true` to slide back without the animation
	 * @returns this widget
	 * @see isSlide
	 * @since 8.0.2
	 */
	setSlide(slide: boolean, fromServer?: Record<string, boolean>, nonAnima?: boolean): this {
		const o = this._slide;
		this._slide = slide;

		if (o !== slide || fromServer?.force) {
			if (!this._isSlide) {
				this._isSlide = true;
				var real = this.$n_('real'),
					s = real.style;
				s.visibility = 'hidden';
				s.display = '';
				this._syncSize();
				this._original = [s.left, s.top];
				this._alignTo();
				s.zIndex = '100';

				if (this.$n('btn'))
					this.$n_('btn').style.display = 'none';
				s.visibility = '';
				s.display = 'none';
				jq(this.$n()).addClass(this.$s('slide'));
				zk(real).slideDown(this, {
					anchor: this.sanchor,
					afterAnima: LayoutRegion.afterSlideDown
				});
			} else {
				if (nonAnima) LayoutRegion.afterSlideUp.call(this, this.$n_('real'));
				else {
					zk(this.$n('real')).slideUp(this, {
						anchor: this.sanchor,
						afterAnima: LayoutRegion.afterSlideUp
					});
				}
			}
			if (!fromServer) this.fire('onSlide', { slide: slide });
		}

		return this;
	}

	/**
	 * Returns whether the collapsed region is slid out (previewed).
	 * @returns `true` if the collapsed region is slid out
	 * @defaultValue `false`
	 * @since 8.0.2
	 */
	isSlide(): boolean {
		return this._slide;
	}

	/**
	 * Sets whether users can slide (preview) the region when clicked on a collapsed region.
	 * Meaningful only if {@link isCollapsible} is `true` and {@link isOpen} is `false`.
	 *
	 * @param slidable - whether users can slide (preview) the region
	 * @returns this widget
	 * @see isSlidable
	 * @since 8.5.2
	 */
	setSlidable(slidable: boolean): this {
		this._slidable = slidable;
		return this;
	}

	/**
	 * Returns whether users can slide (preview) the region when clicked on a
	 * collapsed region.
	 * In other words, if `false`, clicking on a collapsed region will open it
	 * instead of sliding.
	 * @returns `true` if users can slide (preview) the region
	 * @defaultValue `true`
	 * @since 8.5.2
	 */
	isSlidable(): boolean {
		return this._slidable;
	}

	/**
	 * Sets whether users can open or close the region. The buttons of the region
	 * are shown or hidden at once.
	 * Meaningful only if {@link isCollapsible} is `true`.
	 *
	 * @param closable - whether users can open or close the region
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see isClosable
	 * @since 8.5.2
	 */
	setClosable(closable: boolean, opts?: Record<string, boolean>): this {
		const o = this._closable;
		this._closable = closable;

		if (o !== closable || opts?.force) {
			if (this.desktop && this._collapsible) {
				jq(this.$n('btn')).toggle(closable);
				jq(this.$n('btned')).toggle(closable);
				jq(this.$n('splitbtn')).toggleClass(this.$s('splitter-button-disabled'), !closable);
			}
		}

		return this;
	}

	/**
	 * Returns whether users can open or close the region.
	 * In other words, if `false`, users are no longer allowed to
	 * change the open status (by clicking the button on the bar).
	 * @returns `true` if users can open or close the region
	 * @defaultValue `true`
	 * @since 8.5.2
	 */
	isClosable(): boolean {
		return this._closable;
	}

	/**
	 * Sets the vertical flex. A region supports only `"min"`: any other value is
	 * turned into `"false"`.
	 * @param vflex - `"min"`, or anything else to cancel the flex
	 * @returns this widget
	 */
	//bug #3014664
	override setVflex(vflex?: string): this {
		if (vflex != 'min') vflex = 'false';
		return super.setVflex(vflex);
	}

	/**
	 * Sets the horizontal flex. A region supports only `"min"`: any other value is
	 * turned into `"false"`.
	 * @param hflex - `"min"`, or anything else to cancel the flex
	 * @returns this widget
	 */
	//bug #3014664
	override setHflex(hflex?: string): this {
		if (hflex != 'min') hflex = 'false';
		return super.setHflex(hflex);
	}

	/**
	 * Returns the margins in pixels around the collapsed region, as four numbers
	 * separated by commas, in the order `top,left,right,bottom`. While the region is
	 * open, it returns the margins of the open region ({@link getMargins}) instead.
	 *
	 * The collapsed margins default to `3,3,3,3` for the center and `0,0,0,0` for the
	 * other regions, but the getter returns {@link getMargins} while the region is
	 * open.
	 * @returns the margins, such as `"3,3,3,3"`
	 */
	getCmargins(): string {
		return zUtl.intsToString(this._open ? this._margins : this._cmargins);
	}

	/**
	 * Sets the margins in pixels around the collapsed region. The layout is
	 * re-sized at once if the value differs from {@link getCmargins}.
	 * @param cmargins - four numbers separated by commas, in the order
	 * `top,left,right,bottom`, such as `"0,1,2,3"`. An empty number between commas
	 * is 0.
	 * @returns this widget
	 * @see getCmargins
	 */
	setCmargins(cmargins: string): this {
		if (this.getCmargins() != cmargins) {
			this._cmargins = zUtl.stringToInts(cmargins, 0)!;
			if (this.parent && this.desktop)
				this.parent.resize();
		}
		return this;
	}

	/**
	 * Returns the margins of the region as it is now: the margins if it is open, or
	 * the collapsed margins otherwise.
	 * @returns the margins as `top`, `left`, `width` (left plus right) and `height`
	 * (top plus bottom)
	 * @internal
	 */
	getCurrentMargins_(): zk.Dimension {
		return LayoutRegion._aryToObject(this._open ? this._margins : this._cmargins);
	}

	/**
	 * Returns the margins in pixels around the open region, as four numbers separated
	 * by commas, in the order `top,left,right,bottom`.
	 * @returns the margins, such as `"0,0,0,0"`
	 * @defaultValue `"0,0,0,0"`
	 */
	getMargins(): string {
		return zUtl.intsToString(this._margins);
	}

	/**
	 * Sets the margins in pixels around the open region. The layout is re-sized at
	 * once if it changed.
	 * @param margins - four numbers separated by commas, in the order
	 * `top,left,right,bottom`, such as `"0,1,2,3"`. An empty number between commas
	 * is 0.
	 * @returns this widget
	 * @see getMargins
	 */
	setMargins(margins: string): this {
		if (this.getMargins() != margins) {
			this._margins = zUtl.stringToInts(margins, 0)!;
			if (this.parent && this.desktop)
				this.parent.resize();
		}
		return this;
	}

	/**
	 * Adds the style class `noborder` unless the border is `"normal"`.
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		var /*safe*/ scls = super.domClass_(no);
		if (!no || !no.zclass) {
			var added = 'normal' == this.getBorder() ? '' : this.$s('noborder');
			if (added) scls += (scls ? ' ' : '') + added;
		}
		return scls;
	}

	override getZclass(): string {
		return this._zclass == null ? 'z-' + this.getPosition() : this._zclass;
	}

	/**
	 * Returns the margin of the region, measured on its `real` element.
	 * @protected
	 */
	override getMarginSize_(attr: string): number {
		return zk(this.$n('real')).sumStyles(attr == 'h' ? 'tb' : 'lr', jq.margins);
	}

	/**
	 * Sets the width of the region and re-sizes the layout. A subclass that spans
	 * the whole width of the layout ({@link North}, {@link South} and {@link Center})
	 * ignores it.
	 * @param width - the width, such as `"100px"` or `"20%"`
	 * @returns this widget
	 */
	override setWidth(width: string): this {
		this._width = width;
		var real = this.$n('real');
		if (real) {
			real.style.width = width ? width : '';
			real._lastSize = undefined;
			this.parent!.resize();
		}
		return this;
	}

	/**
	 * Sets the height of the region and re-sizes the layout. A subclass that spans
	 * the whole height of the layout ({@link East}, {@link West} and {@link Center})
	 * ignores it.
	 * @param height - the height, such as `"100px"` or `"20%"`
	 * @returns this widget
	 */
	override setHeight(height: string): this {
		this._height = height;
		var real = this.$n('real');
		if (real) {
			real.style.height = height ? height : '';
			real._lastSize = undefined;
			this.parent!.resize();
		}
		return this;
	}

	/**
	 * Shows or hides the region, together with its bar when it is collapsed, and
	 * re-sizes the layout. The {@link Center} region ignores it.
	 * @param visible - `true` to show it, `false` to hide it
	 * @returns this widget
	 */
	override setVisible(visible: boolean): this {
		if (this._visible != visible) {
			super.setVisible(visible);
			var real = this.$n('real'),
				colled = this.$n('colled');
			if (real) {
				if (this._visible) {
					if (this._open) {
						jq(real).show();
						if (colled)
							jq(colled).hide();
					} else {
						jq(real).hide();
						if (colled)
							jq(colled).show();
					}
				} else {
					jq(real).hide();
					if (colled)
						jq(colled).hide();
				}
				this.parent!.resize();
			}
		}
		return this;
	}

	/**
	 * Applies the flex size to the `real` element of the region, rather than to its
	 * root element.
	 * @protected
	 */
	override setFlexSize_(flexSize: { width?: string | number; height?: string | number }, isFlexMin?: boolean): void {
		if (this._cssflex && this.parent!.getFlexContainer_() != null && !isFlexMin)
			return;
		var n = this.$n_('real'),
			ns = n.style;
		if (flexSize.height !== undefined) {
			if (flexSize.height == 'auto')
				ns.height = '';
			else if (flexSize.height == '')
				ns.height = this._height ? this._height : '';
			else {
				var cave = this.$n('cave'),
					cap = this.$n('cap'),
					hgh = cave && this._vflex != 'min' ? (cave.offsetHeight + cave.offsetTop)
						: +flexSize.height - zk(n).marginHeight();
				if (cap) // B50-ZK-236: add header height
					hgh += cap.offsetHeight;
				ns.height = jq.px0(hgh);
			}
		}
		if (flexSize.width !== undefined) {
			if (flexSize.width == 'auto')
				n.style.width = '';
			else if (flexSize.width == '')
				n.style.width = this._width ? this._width : '';
			else {
				n.style.width = jq.px0(+flexSize.width - zk(n).marginWidth());
			}
		}
	}

	/**
	 * Updates the style class of the `real` element, and re-sizes the layout.
	 * @protected
	 */
	override updateDomClass_(): void {
		if (this.desktop) {
			var real = this.$n('real');
			if (real) {
				/*safe*/ real.className = this.domClass_();
				if (this.parent)
					this.parent.resize();
			}
		}
	}

	/**
	 * Updates the style of the `real` element, and re-sizes the layout.
	 * @protected
	 */
	override updateDomStyle_(): void {
		if (this.desktop) {
			var real = this.$n('real');
			if (real) {
				zk(real).clearStyles().jq.css(jq.parseStyle(this.domStyle_()));
				if (this.parent)
					this.parent.resize();
			}
		}
	}

	/**
	 * Turns the flex on if the child is a {@link Borderlayout}, re-applies the
	 * flex to the first child, and re-sizes the layout.
	 * @protected
	 */
	override onChildAdded_(child: zk.Widget): void {
		super.onChildAdded_(child);
		if (child instanceof zul.layout.Borderlayout) {
			this._flex = true;
			jq(this.$n()).addClass(this.$s('nested'));
		}

		// Bug for B36-2841185.zul, resync flex="true"
		if (this.isFlex())
			_setFirstChildFlex(this, true, true);

		const n = this.$n('real');
		if (n)
			n._lastSize = undefined;
		if (this.parent && this.desktop) {
			// B65-ZK-1076 for tabpanel, should fix in isRealVisible() when zk 7
			if (this.parent.isRealVisible({ dom: true }))
				this.parent.resize();
		}
	}

	/**
	 * Turns the flex off if the child is a {@link Borderlayout}, and re-sizes the
	 * layout unless the child is being replaced.
	 * @protected
	 */
	override onChildRemoved_(child: zk.Widget): void {
		super.onChildRemoved_(child);

		// check before "if (child.$instanceof(zul.layout.Borderlayout)) {"
		if (this.isFlex())
			_setFirstChildFlex(this, false);

		if (child instanceof zul.layout.Borderlayout) {
			this._flex = false;
			jq(this.$n_()).removeClass(this.$s('nested'));
		}

		const n = this.$n('real');
		if (n)
			n._lastSize = undefined;
		if (this.parent && this.desktop && !this.childReplacing_) {
			// B65-ZK-1076 for tabpanel, should fix in isRealVisible() when zk 7
			if (this.parent.isRealVisible({ dom: true }))
				this.parent.resize();
		}
	}

	/**
	 * Redraws the region and re-sizes the layout.
	 * @param skipper - the skipper, or the timeout in milliseconds
	 * @returns this widget
	 */
	override rerender(skipper?: zk.Skipper | number): this {
		super.rerender(skipper);
		if (this.parent) {
			this.parent.resize();
		}
		return this;
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		if (this.getPosition() != zul.layout.Borderlayout.CENTER) {
			var split = this.$n('split');
			if (split) {
				this._fixSplit();
				var vert = this._isVertical(),
					LR = LayoutRegion;

				this._drag = new zk.Draggable(this, split, {
					constraint: vert ? 'vertical' : 'horizontal',
					ghosting: LR._ghosting,
					snap: LR._snap,
					zIndex: '12000',
					overlay: true,
					initSensitivity: 0,
					ignoredrag: LR._ignoredrag,
					endeffect: LR._endeffect
				});

				if (!this._open) {
					var colled = this.$n('colled'),
						real = this.$n('real');
					if (colled)
						jq(colled).show();
					jq(real).hide();
				}

				if (!this._visible) {
					var colled = this.$n('colled'),
						real = this.$n('real');
					jq(real).hide();
					if (colled)
						jq(colled).hide();
				}
			}
		}

		if (this._open && !this.isVisible()) this.$n_().style.display = 'none';

		if (this.isAutoscroll()) {
			if (this._nativebar) {
				var bodyEl = this.isFlex() && this.getFirstChild() ?
					this.getFirstChild()!.$n() : this.$n('cave');
				this.domListen_(bodyEl!, 'onScroll');
				// unbind_ stopped listening but kept the flag
				if (this._shallWatchResponse)
					zWatch.listen({ onResponse: this });
			} else {
				zWatch.listen({ onSize: this });
			}
		}

		if (this.isFlex())
			_setFirstChildFlex(this, true, true);

		// unbind_ stopped listening; a region redrawn while slid out is still marked as slid
		if (this._isSlide)
			jq(document).on('click', this.proxy(this._docClick));
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		if (this.isAutoscroll()) {
			if (this._nativebar) {
				var bodyEl = this.isFlex() && this.getFirstChild() ?
					this.getFirstChild()!.$n() : this.$n('cave');
				this.domUnlisten_(bodyEl!, 'onScroll');
				zWatch.unlisten({ onResponse: this });
			} else {
				zWatch.unlisten({ onSize: this });
			}
		}

		if (this._isSlide)
			jq(document).off('click', this.proxy(this._docClick));

		this.destroyBar_();

		if (this.$n('split')) {
			if (this._drag) {
				this._drag.destroy();
				this._drag = undefined;
			}
		}

		if (this.isFlex())
			_setFirstChildFlex(this, false);

		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Clears the size of the region and re-sizes the layout when the `min` flex of
	 * a child changed.
	 * @protected
	 */
	override afterChildMinFlexChanged_(wgt: zk.Widget, o: string): void {
		if (this.desktop) {
			var cave = this.$n('cave'),
				real = this.$n('real');
			if (cave)
				cave.style[o == 'h' ? 'height' : 'width'] = '';
			if (real)
				real.style[o == 'h' ? 'height' : 'width'] = '';
			this.parent!.resize();
		}
	}

	/**
	 * Refreshes the scrollbar after the region is resized.
	 */
	override onSize(): void {
		// Bug ZK-2784 we should reset the height of the target before doing children's onSize
		if (this._fixBarHeight && this.firstChild) {
			var child = this.firstChild.$n();
			if (child)
				child.style.height = '';
		}

		setTimeout(() => {
			if (this.desktop) {
				// ZK-2217: should init scrollbar if the cave first child exists
				var cave = this.$n('cave');
				if (!this._scrollbar && !this._nativebar && cave && cave.firstChild)
					this._scrollbar = this.initScrollbar_();
				this.refreshBar_();
			}
		}, 200);
	}

	/**
	 * Creates the scrollbar of the region when it does not use the native one
	 * (`_nativebar` is `false`) and shows scrollbars ({@link isAutoscroll}).
	 * Override it to create another kind of scrollbar.
	 * @returns the scrollbar
	 * @protected
	 */
	initScrollbar_(): zul.Scrollbar | undefined {
		var embed = jq(this.$n_('real')).data('embedscrollbar') !== false, // change default value to true since 7.0.2
			cave = this.$n_('cave');
		return new zul.Scrollbar(cave, cave.firstChild as HTMLElement, {
			embed: embed,
			onScrollEnd: () => {
				this._doScroll();
			}
		});
	}

	/**
	 * Refreshes the size of the scrollbar to its content, if the region has one and is
	 * open.
	 * @param showBar - whether to show the scrollbar
	 * @param scrollToTop - whether to scroll to the top
	 * @protected
	 */
	refreshBar_(showBar?: boolean, scrollToTop?: boolean): void {
		var bar = this._scrollbar;
		if (bar && this._open) {
			var p = this.$n_('cave'),
				fc = this.firstChild,
				fch = fc ? fc.getHeight() : '',
				c = p.firstChild,
				ph = p.offsetHeight;

			while (c && c.nodeType == 3)
				c = c.nextSibling;
			if (c) {
				var cs = (c as HTMLElement).style;

				if (!fch || !fch.indexOf('px')) { // only recalculate size if no fixed height
					// force to recalculate size
					cs.height = '';
					if ((c as HTMLElement).offsetHeight) {
						// empty to force recalculate size
					}

					cs.height = jq.px((c as HTMLElement).scrollHeight >= ph ? (c as HTMLElement).scrollHeight : ph);
					this._fixBarHeight = true;
				} else {
					this._fixBarHeight = false;
				}
				bar.scroller = c as HTMLElement;
				bar.syncSize(showBar);
				if (scrollToTop)
					bar.scrollTo(0, 0);
			}
		}
	}

	/**
	 * Destroys the scrollbar of the region, if any.
	 * @internal
	 */
	destroyBar_(): void {
		var bar = this._scrollbar;
		if (bar) {
			bar.destroy();
			delete this._scrollbar;
		}
	}

	override doResizeScroll_(): void {
		super.doResizeScroll_();
		this.refreshBar_(true);
	}

	/**
	 * Fires a size event if a child has a flex, after a response was processed.
	 */
	onResponse(): void {
		this._fireSizedIfChildFlex();
	}

	/** @internal */
	_fireSizedIfChildFlex(): void {
		for (var w = this.firstChild; w; w = w.nextSibling) {
			if ((w._nvflex && w._nvflex > 0) || (w._nhflex && w._nhflex > 0)) {
				zUtl.fireSized(this);
				break;
			}
		}
	}

	/**
	 * Handles a click on the bar or the title of a collapsed region (to slide it, or
	 * to open it if it is not slidable), or on one of its buttons (to open or collapse
	 * it), then lets the base class handle the event.
	 * @param evt - the click event
	 * @param popupOnly - whether to handle only the `popup` of the widget
	 * @protected
	 */
	override doClick_(evt: zk.Event, popupOnly?: boolean): void {
		var target = evt.domTarget;
		if (!target.id)
			target = target.parentNode as HTMLElement;
		switch (target) {
			case this.$n('colled'):
			case this.$n('title'):
				if (this._slidable) {
					this.setSlide(!this._isSlide);
					break;
				}
			// fall through if not sildable
			case this.$n('btn'):
			case this.$n('btned'):
			case this.$n('splitbtn'):
				if (!this.isCollapsible() || this._isSlide || zk.animating() || !this._closable)
					return;
				if (!this._open) {
					var s = this.$n_('real').style;
					s.visibility = 'hidden';
					s.display = '';
					this._syncSize(true);
					s.visibility = '';
					s.display = 'none';
				}
				this.setOpen(!this._open);
				break;
		}
		super.doClick_(evt, popupOnly);
	}

	/** @internal */
	_docClick(evt: JQuery.TriggeredEvent): void {
		var target = evt.target as HTMLElement;
		if (this._isSlide && !jq.isAncestor(this.$n('real'), target)) {
			var btned = this.$n('btned');
			if (this._closable && (btned == target || btned == target.parentNode)) {
				this.setSlide(false, undefined, true);
				this.setOpen(true, undefined, true);
				this.$n_('real').style.zIndex = '';
			} else if ((LayoutRegion.uuid(target) != this.uuid) || !zk.animating()) {
				this.setSlide(false);
			}
		}
	}

	/** @internal */
	_syncSize(inclusive?: boolean): void {
		var layout = this.parent!,
			el = layout.$n_(),
			width = el.offsetWidth,
			height = el.offsetHeight,
			center = {
				x: 0,
				y: 0,
				w: width,
				h: height
			};

		this._open = true;

		for (var region: LayoutRegion | undefined, rs = ['north', 'south', 'west', 'east'],
			j = 0, k = rs.length; j < k; ++j) {
			region = layout[rs[j]] as LayoutRegion | undefined;
			if (region && (zk(region.$n()).isVisible()
				|| zk(region.$n('colled')).isVisible())) {
				var ignoreSplit = region == this,
					ambit = region._ambit(ignoreSplit),
					LR = LayoutRegion;
				switch (rs[j]) {
					case 'north':
					case 'south':
						ambit.w = width - ambit.w;
						if (rs[j] == 'north')
							center.y = ambit.ts!;
						else
							ambit.y = height - ambit.y;
						center.h -= ambit.ts!;
						if (ignoreSplit) {
							ambit.w = this.$n_('colled').offsetWidth;
							if (inclusive) {
								var cmars = LR._aryToObject(this._cmargins);
								ambit.w += cmars.width;
							}
							layout._resizeWgt(region, ambit, true);
							this._open = false;
							return;
						}
						break;
					default:
						ambit.y += center.y;
						ambit.h = center.h - ambit.h;
						if (rs[j] == 'east')
							ambit.x = width - ambit.x;
						else center.x += ambit.ts!;
						center.w -= ambit.ts!;
						if (ignoreSplit) {
							ambit.h = this.$n_('colled').offsetHeight;
							if (inclusive) {
								var cmars = LR._aryToObject(this._cmargins);
								ambit.h += cmars.height;
							}
							layout._resizeWgt(region, ambit, true);
							this._open = false;
							return;
						}
						break;
				}
			}
		}
	}

	/** @internal */
	_alignTo(): void {
		var from = this.$n_('colled'),
			to = this.$n_('real'),
			ts = to.style,
			BL = zul.layout.Borderlayout;
		switch (this.getPosition()) {
			case BL.NORTH:
				ts.top = jq.px(from.offsetTop + from.offsetHeight);
				ts.left = jq.px(from.offsetLeft);
				break;
			case BL.SOUTH:
				ts.top = jq.px(from.offsetTop - to.offsetHeight);
				ts.left = jq.px(from.offsetLeft);
				break;
			case BL.WEST:
				ts.left = jq.px(from.offsetLeft + from.offsetWidth);
				ts.top = jq.px(from.offsetTop);
				break;
			case BL.EAST:
				ts.left = jq.px(from.offsetLeft - to.offsetWidth);
				ts.top = jq.px(from.offsetTop);
				break;
		}
	}

	/** @internal */
	_doScroll(): void {
		zWatch.fireDown('onScroll', this);
		zWatch.fire('_onSyncScroll', this); // ZK-4408: for Popup only
	}

	/** @internal */
	_fixSplit(): void {
		var split = this.$n('split');
		if (split)
			split.style.display = this._splittable ? 'block' : 'none';
	}

	/** @internal */
	_fixFontIcon(): void {
		zk(this).redoCSS(-1, {
			'fixFontIcon': true,
			'selector': '.z-borderlayout-icon'
		});
	}

	/** @internal */
	_isVertical(): boolean {
		var BL = zul.layout.Borderlayout;
		return this.getPosition() != BL.WEST
			&& this.getPosition() != BL.EAST;
	}

	/** @internal */
	_ambit(ignoreSplit?: boolean): LayoutRegionAmbit {
		var ambit: LayoutRegionAmbit, mars = this.getCurrentMargins_(),
			region = this.getPosition();
		if (region && !this._open) {
			var colled = this.$n('colled');
			ambit = {
				x: mars.left,
				y: mars.top,
				w: colled ? colled.offsetWidth : 0,
				h: colled ? colled.offsetHeight : 0
			};
			ignoreSplit = true;
		} else {
			var pn = this.parent!.$n_(),
				w = this.getWidth() ?? '',
				h = this.getHeight() ?? '',
				pert: number;
			ambit = {
				x: mars.left,
				y: mars.top,
				w: (pert = w.indexOf('%')) > 0 ?
					Math.max(
						Math.floor(pn.offsetWidth * zk.parseInt(w.substring(0, pert)) / 100),
						0) : this.$n_('real').offsetWidth,
				h: (pert = h.indexOf('%')) > 0 ?
					Math.max(
						Math.floor(pn.offsetHeight * zk.parseInt(h.substring(0, pert)) / 100),
						0) : this.$n_('real').offsetHeight
			};
		}
		var split = ignoreSplit ? {
			offsetHeight: 0,
			offsetWidth: 0
		} : this.$n('split') ?? { offsetHeight: 0, offsetWidth: 0 };
		if (!ignoreSplit) this._fixSplit();

		this._ambit2(ambit, mars, split);
		return ambit;
	}

	/** @internal */
	_ambit2(ambit: LayoutRegionAmbit, mars: zk.Dimension, split: { offsetWidth; offsetHeight }): void {
		// empty
	}

	/**
	 * Centers the button of the splitter in the splitter.
	 * @param btnPos - the size of the region
	 * @param ver - `true` if the splitter is horizontal (the region is north or south)
	 * @protected
	 */
	setBtnPos_(btnPos: LayoutRegionAmbit, ver: boolean): void {
		var sbtn = this.$n_('splitbtn');
		if (ver)
			sbtn.style.marginLeft = jq.px0((btnPos.w - sbtn.offsetWidth) / 2);
		else
			sbtn.style.marginTop = jq.px0((btnPos.h - sbtn.offsetHeight) / 2);
	}

	/** @internal */
	_reszSplt(ambit: LayoutRegionAmbit): LayoutRegionAmbit {
		var split = this.$n_('split'),
			sbtn = this.$n('splitbtn');
		if (zk(split).isVisible()) {
			if (zk(sbtn).isVisible()) {
				this.setBtnPos_(ambit, this._isVertical());
			}
			zk.copy(split.style, this._reszSp2(ambit, {
				w: split.offsetWidth,
				h: split.offsetHeight
			}));
		}
		return ambit;
	}

	/** @internal */
	_reszSp2(ambit: LayoutRegionAmbit, split: { w; h }): Partial<{ left; top; width; height }> {
		return {};
	}

	/**
	 * Returns the style class of the icon of the collapse button.
	 * @param collapsed - `true` for the button of the collapsed bar
	 * @returns the icon class, according to {@link getPosition}
	 * @internal
	 */
	getIconClass_(collapsed?: boolean): string {
		var BL = zul.layout.Borderlayout;
		switch (this.getPosition()) {
			case BL.NORTH:
				return collapsed ? 'z-icon-angle-double-down' : 'z-icon-angle-double-up';
			case BL.SOUTH:
				return collapsed ? 'z-icon-angle-double-up' : 'z-icon-angle-double-down';
			case BL.WEST:
				return collapsed ? 'z-icon-angle-double-right' : 'z-icon-angle-double-left';
			case BL.EAST:
				return collapsed ? 'z-icon-angle-double-left' : 'z-icon-angle-double-right';
		}
		return '';
	}

	/**
	 * Draws the header of the region, with its collapse button and the title. It does
	 * nothing if there is no title. It is called by the `layoutregion` mold.
	 * Override it to draw another header.
	 * @param out - an array to append the HTML to
	 * @protected
	 */
	titleRenderer_(out: string[]): void {
		if (this._title) {
			const uuidHTML = this.uuid,
				pos = this.getPosition(),
				noCenter = pos != zul.layout.Borderlayout.CENTER,
				parent = this.parent!;

			out.push('<div id="', uuidHTML, '-cap" class="', this.$s('header'), '">');
			if (noCenter) {
				out.push('<i id="', uuidHTML, '-btn" class="', parent.$s('icon'),
					' ', /*safe*/ this.getIconClass_(), '"');
				if (!this._collapsible || !this._closable)
					out.push(' style="display:none;"');
				out.push('></i>');
			}
			out.push(zUtl.encodeXML(this._title), '</div>');
		}
	}

	/**
	 * Returns the position of this region: `"north"`, `"south"`, `"east"`, `"west"`
	 * or `"center"`. It is overridden by each subclass.
	 * @returns the position, or an empty string for this base class
	 * @see Borderlayout.NORTH
	 * @see Borderlayout.SOUTH
	 * @see Borderlayout.EAST
	 * @see Borderlayout.WEST
	 * @see Borderlayout.CENTER
	 */
	getPosition(): string {
		return '';
	}

	/**
	 * Returns the first child, i.e., the content of the region.
	 * @returns the first child, or `undefined` if none
	 */
	getFirstChild(): zk.Widget | undefined {
		return this.firstChild;
	}

	/** @internal */
	static _aryToObject(array: number[]): zk.Dimension {
		return {
			top: array[0],
			left: array[1],
			width: array[1] + array[2],
			height: array[0] + array[3]
		};
	}

	/**
	 * The animation callback that runs before a region slides out: it shows its
	 * collapsed bar (hidden for now) and re-sizes the layout.
	 * @param _n - the animated element
	 */
	static beforeSlideOut(this: LayoutRegion, _n: zk.JQZK): void {
		var s = this.$n_('colled').style;
		s.display = '';
		s.visibility = 'hidden';
		s.zIndex = '1';
		this.parent!.resize();
	}

	/** @internal */
	static _afterSlideOutX(this: LayoutRegion, n: HTMLElement): void {
		// B50-ZK-301: fire onOpen after animation
		LayoutRegion.afterSlideOut.call(this, n, true);
		this._fixFontIcon();
	}

	/**
	 * The animation callback that runs after a region slid out: it slides in the
	 * open region, or the collapsed bar.
	 * @param n - the animated element
	 * @param fireOnOpen - whether to fire `onOpen` when the animation ends
	 */
	static afterSlideOut(this: LayoutRegion, n: HTMLElement, fireOnOpen?: unknown): void {
		if (this._open)
			zk(this.$n('real')).slideIn(this, {
				anchor: this.sanchor,
				afterAnima: fireOnOpen ? LayoutRegion._afterSlideInX : LayoutRegion.afterSlideIn
			});
		else {
			var colled = this.$n_('colled'),
				s = colled.style;
			s.zIndex = ''; // reset z-index refered to the beforeSlideOut()
			s.visibility = '';
			zk(colled).slideIn(this, {
				anchor: this.sanchor,
				duration: 200,
				// B50-ZK-301: fire onOpen after animation
				afterAnima: fireOnOpen ? function (this: zk.Widget & { _open: boolean }, _n: HTMLElement) {
					this.fire('onOpen', { open: this._open });
				} : zk.$void
			});
		}
		this._fixFontIcon();
	}

	/** @internal */
	static _afterSlideInX(this: LayoutRegion, n: HTMLElement): void {
		// B50-ZK-301: fire onOpen after animation
		LayoutRegion.afterSlideIn.call(this, n);
		this.fire('onOpen', { open: this._open });
		this._fixFontIcon();
	}

	/**
	 * The animation callback that runs after a region slid in: it re-sizes the whole
	 * border layout.
	 * @param _n - the animated element
	 */
	static afterSlideIn(this: LayoutRegion, _n: HTMLElement): void {
		this.parent!.resize();
		this._fixFontIcon();
	}

	/**
	 * The animation callback that runs after a collapsed region slid down (was
	 * previewed): it listens to a click on the document, which slides it back.
	 * @param _n - the animated element
	 */
	static afterSlideDown(this: LayoutRegion, _n: HTMLElement): void {
		jq(document).on('click', this.proxy(this._docClick));
		this._fixFontIcon();
	}

	/**
	 * The animation callback that runs after a previewed region slid back up: it
	 * restores its position and stops listening to the document.
	 * @param n - the animated element
	 */
	static afterSlideUp(this: LayoutRegion, n: HTMLElement): void {
		var s = n.style;
		s.left = this._original![0];
		s.top = this._original![1];
		n._lastSize = undefined;// reset size for Borderlayout
		s.zIndex = '';
		if (this.$n('btn'))
			this.$n_('btn').style.display = this._closable ? '' : 'none';
		jq(this.$n_()).removeClass(this.$s('slide'));
		jq(document).off('click', this.proxy(this._docClick));
		this._isSlide = false;
		this._fixFontIcon();
	}

	//drag
	/** @internal */
	static _ignoredrag(dg: zk.Draggable, _pointer: zk.Offset, evt: zk.Event): boolean {
		var target = evt.domTarget,
			wgt = dg.control as LayoutRegion,
			split = wgt.$n_('split');
		if (!target || (split != target && !jq.contains(split, target))) return true;
		if (wgt.isSplittable() && wgt._open) {
			var BL = zul.layout.Borderlayout,
				pos = wgt.getPosition(),
				maxs = wgt.getMaxsize(),
				mins = wgt.getMinsize(),
				ol = wgt.parent!,
				real = wgt.$n_('real'),
				mars = zul.layout.LayoutRegion._aryToObject(wgt._margins),
				pbw = zk(real).padBorderWidth(),
				lr = pbw + (pos == BL.WEST ? mars.left : (mars.width - mars.left)),
				tb = pbw + (pos == BL.NORTH ? mars.top : (mars.height - mars.top)),
				min = 0;
			switch (pos) {
				case BL.NORTH:
				case BL.SOUTH: {
					const r = ol.center ?? (pos == BL.NORTH ? ol.south : ol.north);
					if (r) {
						if (BL.CENTER == r.getPosition()) {
							maxs = Math.min(maxs, (real.offsetHeight + r.$n_('real').offsetHeight) - min);
						} else {
							maxs = Math.min(maxs, ol.$n_().offsetHeight
								- r.$n_('real').offsetHeight - r.$n_('split').offsetHeight
								- wgt.$n_('split').offsetHeight - min);
						}
					} else {
						maxs = ol.$n_().offsetHeight - wgt.$n_('split').offsetHeight;
					}
					break;
				}
				case BL.WEST:
				case BL.EAST: {
					const r = ol.center ?? (pos == BL.WEST ? ol.east : ol.west);
					if (r) {
						if (BL.CENTER == r.getPosition()) {
							maxs = Math.min(maxs, (real.offsetWidth
								+ r.$n_('real').offsetWidth) - min);
						} else {
							maxs = Math.min(maxs, ol.$n_().offsetWidth
								- r.$n_('real').offsetWidth - r.$n_('split').offsetWidth
								- wgt.$n_('split').offsetWidth - min);
						}
					} else {
						maxs = ol.$n_().offsetWidth - wgt.$n_('split').offsetWidth;
					}
					break;
				}
			}
			var ofs = zk(real).cmOffset();
			dg._rootoffs = {
				maxs: maxs,
				mins: mins,
				top: ofs[1] + tb,
				left: ofs[0] + lr,
				right: real.offsetWidth,
				bottom: real.offsetHeight
			};
			return false;
		}
		return true;
	}

	/** @internal */
	static _endeffect(dg: zk.Draggable, evt: zk.Event): void {
		var wgt = dg.control as LayoutRegion;
		if (wgt._isVertical())
			wgt.setHeight(`${dg._point![1]}px`);
		else
			wgt.setWidth(`${dg._point![0]}px`);

		// Bug #1939859
		wgt.$n_().style.zIndex = '';

		dg._rootoffs = dg._point = undefined;

		wgt.parent!.resize();
		wgt.fire('onSize', zk.copy({
			width: wgt.$n_('real').style.width,
			height: wgt.$n_('real').style.height
		}, evt.data));
	}

	/** @internal */
	static _snap(dg: zk.Draggable, pointer: zk.Offset): zk.Offset {
		var wgt = dg.control as LayoutRegion,
			x = pointer[0],
			y = pointer[1],
			BL = zul.layout.Borderlayout,
			split = wgt.$n_('split'),
			b = dg._rootoffs!, w, h;
		switch (wgt.getPosition()) {
			case BL.NORTH:
				if (y > b.maxs + b.top) y = b.maxs + b.top;
				if (y < b.mins + b.top) y = b.mins + b.top;
				w = x;
				h = y - b.top;
				break;
			case BL.SOUTH:
				if (b.top + b.bottom - y - split.offsetHeight > b.maxs) {
					y = b.top + b.bottom - b.maxs - split.offsetHeight;
					h = b.maxs;
				} else if (b.top + b.bottom - b.mins - split.offsetHeight <= y) {
					y = b.top + b.bottom - b.mins - split.offsetHeight;
					h = b.mins;
				} else h = b.top - y + b.bottom - split.offsetHeight;
				w = x;
				break;
			case BL.WEST:
				if (x > b.maxs + b.left) x = b.maxs + b.left;
				if (x < b.mins + b.left) x = b.mins + b.left;
				w = x - b.left;
				h = y;
				break;
			case BL.EAST:
				if (b.left + b.right - x - split.offsetWidth > b.maxs) {
					x = b.left + b.right - b.maxs - split.offsetWidth;
					w = b.maxs;
				} else if (b.left + b.right - b.mins - split.offsetWidth <= x) {
					x = b.left + b.right - b.mins - split.offsetWidth;
					w = b.mins;
				} else w = b.left - x + b.right - split.offsetWidth;
				h = y;
				break;
		}
		dg._point = [w, h];
		return [x, y];
	}

	/** @internal */
	static _ghosting(dg: zk.Draggable, ofs: zk.Offset, evt: zk.Event): HTMLElement {
		var el = dg.node!, $el = zk(el);
		jq(document.body).prepend(/*safe*/ '<div id="zk_layoutghost" class="z-splitter-ghost" style="font-size:0;line-height:0;background:#AAA;position:absolute;top:'
			+ jq.px(ofs[1]) + ';left:' + jq.px(ofs[0]) + ';width:'
			+ jq.px($el.offsetWidth()) + ';height:' + jq.px($el.offsetHeight())
			+ ';cursor:' + /*safe*/ el.style.cursor + ';"></div>');
		return jq('#zk_layoutghost')[0];
	}
}
