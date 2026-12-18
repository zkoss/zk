/* Groupbox.ts

	Purpose:

	Description:

	History:
		Sun Nov 16 12:39:24     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * Groups a set of child elements to have a visual effect.
 * @defaultValue {@link getZclass}: "z-groupbox". If {@link getMold} is 3d,
 * "z-groupbox-3d" is assumed.
 *
 * Events: `onOpen` is sent when the user opens or closes the groupbox.
 */
@zk.WrapClass('zul.wgt.Groupbox')
export class Groupbox extends zul.ContainerWidget {
	/** @internal */
	_open = true;
	/** @internal */
	_closable = true;
	/** @internal */
	_nativebar = true;
	/** @internal */
	_contentStyle?: string;
	/** @internal */
	_contentSclass?: string;
	/** @internal */
	_title?: string;
	caption?: zul.wgt.Caption;

	/**
	 * Opens or closes this groupbox.
	 *
	 * Nothing is shown or hidden if the groupbox is not closable ({@link isClosable}),
	 * though the state is kept; the content is animated unless animation is off.
	 * @param open - `true` to open, `false` to close
	 * @param fromServer - whether the call comes from the server; if not, `onOpen` is
	 * sent to the server
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see isOpen
	 */
	setOpen(open: boolean, fromServer?: boolean, opts?: Record<string, boolean>): this {
		const o = this._open;
		this._open = open;

		if (o !== open || opts?.force) {
			var node = this.$n();
			if (node && this._closable) {
				var caveNode = this.getCaveNode()!;
				if (open) {
					jq(node).removeClass(this.$s('collapsed'));
					zk(this).redoCSS(-1, {'fixFontIcon': true});
				}
				if (zk(this).getAnimationSpeed() === 0) {
					jq(caveNode)[open ? 'show' : 'hide']();
					this._afterOpen(open);
				} else
					zk(caveNode)[open ? 'slideDown' : 'slideUp'](this);

				if (!fromServer) this.fire('onOpen', {open: open});
			}
		}

		return this;
	}

	/**
	 * Returns whether this groupbox is open.
	 * @returns whether this groupbox is open
	 * @defaultValue `true`.
	 */
	isOpen(): boolean {
		return this._open;
	}

	/**
	 * Returns whether user can open or close the group box.
	 * In other words, if false, users are no longer allowed to
	 * change the open status (by clicking on the title).
	 * @returns whether user can open or close the group box
	 * @defaultValue `true`.
	 */
	isClosable(): boolean {
		return this._closable;
	}

	/**
	 * Sets whether user can open or close the group box. The groupbox is rerendered.
	 * @param closable - whether user can open or close the group box
	 * @param opts - set `force` to `true` to rerender even if the value is
	 * unchanged
	 * @returns this widget
	 * @see isClosable
	 */
	setClosable(closable: boolean, opts?: Record<string, boolean>): this {
		const o = this._closable;
		this._closable = closable;

		if (o !== closable || opts?.force) {
			this._updDomOuter();
		}

		return this;
	}

	/**
	 * Returns the CSS style for the content block of the groupbox.
	 * Used only if {@link getMold} is not default.
	 * @returns the style, or `undefined` if it is not set
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getContentStyle(): string | undefined {
		return this._contentStyle;
	}

	/**
	 * Sets the CSS style for the content block of the groupbox.
	 * Used only if {@link getMold} is not default. The groupbox is rerendered.
	 * @param contentStyle - the CSS style
	 * @param opts - set `force` to `true` to rerender even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getContentStyle
	 */
	setContentStyle(contentStyle: string, opts?: Record<string, boolean>): this {
		const o = this._contentStyle;
		this._contentStyle = contentStyle;

		if (o !== contentStyle || opts?.force) {
			this._updDomOuter();
		}

		return this;
	}

	/**
	 * Returns the style class used for the content block of the groupbox.
	 * Used only if {@link getMold} is not default.
	 * @returns the style class, or `undefined` if it is not set
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getContentSclass(): string | undefined {
		return this._contentSclass;
	}

	/**
	 * Sets the style class used for the content block. The groupbox is rerendered.
	 * @param contentSclass - the style class
	 * @param opts - set `force` to `true` to rerender even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getContentSclass
	 */
	setContentSclass(contentSclass: string, opts?: Record<string, boolean>): this {
		const o = this._contentSclass;
		this._contentSclass = contentSclass;

		if (o !== contentSclass || opts?.force) {
			this._updDomOuter();
		}

		return this;
	}

	/**
	 * Returns the title of the groupbox. It is shown if there is no caption.
	 * @returns the title, or `undefined` if it is not set
	 * @defaultValue `undefined` (the server's `null`).
	 * @since 6.0.0
	 */
	getTitle(): string | undefined {
		return this._title;
	}

	/**
	 * Sets the title of the groupbox. The groupbox is rerendered.
	 * @param title - the title
	 * @param opts - set `force` to `true` to rerender even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getTitle
	 * @since 6.0.0
	 */
	setTitle(title: string, opts?: Record<string, boolean>): this {
		const o = this._title;
		this._title = title;

		if (o !== title || opts?.force) {
			this._updDomOuter();
		}

		return this;
	}

	/** @internal */
	_isDefault(): boolean {
		return this._mold == 'default';
	}

	/** @internal */
	_updDomOuter(): void {
		this.rerender(zk.Skipper.nonCaptionSkipper);
	}

	/** @internal */
	_contentAttrs(): string {
		var html = ' class="', s = this._contentSclass;
		if (s)
			html += /*safe*/ s + ' ';
		html += this.$s('content') + '"';

		s = this._contentStyle;
		if (this.caption || this.getTitle()) // B60-ZK-987
			s = 'border-top:0;' + (zUtl.encodeXMLAttribute(s as never) || '');
		if (!this._open)
			s = 'display:none;' + (zUtl.encodeXMLAttribute(s as never) || '');
		if (s)
			html += ' style="' + zUtl.encodeXMLAttribute(s) + '"';
		return html;
	}

	/** @internal */
	_redrawCave(out: string[], skipper?: zk.Skipper): void { //reserve for customizing
		out.push('<div id="', this.uuid, '-cave"', /*safe*/ this._contentAttrs(), '>');

		if (!skipper)
			for (var w = this.firstChild, cap = this.caption; w; w = w.nextSibling)
				if (w != cap)
					w.redraw(out);

		out.push('</div>');
	}

	/**
	 * Sets the height, and fits the height of the content block if the groupbox is
	 * rendered.
	 * @param height - the height, a CSS length
	 * @returns this widget
	 */
	override setHeight(height?: string): this {
		super.setHeight(height);
		if (this.desktop) this._fixHgh();
		return this;
	}

	/** @internal */
	_fixHgh(): void {
		var n = this.$n_(),
			hgh: string | number = n.style.height;
		if (!hgh && this._cssflex && this._vflex) // due to css flex, need to use offsetHeight
			hgh = n.offsetHeight;
		if (hgh && hgh != 'auto' && this.isOpen()) {
			const n = this.$n('cave');
			if (n) {
				var $n = zk(n);
				// B50-ZK-487: height isuue in the groupbox (with specified caption)
				n.style.height = ($n.revisedHeight($n.vflexHeight(), true)
								- (this._isDefault() ? parseInt(jq(this).css('padding-top')) : 0)) + 'px';
					//if (zk.gecko) setTimeout(fix, 0);
					//Gecko bug: height is wrong if the browser visits the page first time
					//(reload won't reproduce the problem) test case: test/z5.zul
			}
		}
		if (this._isDefault()) {
			var title = this.$n('title'),
				cap = this.caption;
			if (cap)
				cap.$n_().style.top = jq.px(zk(cap.$n('cave')).offsetHeight() / 2 * -1);
			if (title)
				title.style.top = jq.px(zk(this.$n('title-cnt')).offsetHeight() / 2 * -1);
		}
	}

	// B60-ZK-562: Groupbox vflex=min is wrong
	// eslint-disable-next-line zk/javaStyleSetterSignature
	override setFlexSizeH_(flexSizeH: HTMLElement, zkn: zk.JQZK, height: number, isFlexMin?: boolean): void {
		if (isFlexMin && (this.caption || this._title)) {
			// B60-ZK-562
			height = this._isDefault() ? parseInt(jq(this).css('padding-top')) : 0;
			for (var c = flexSizeH.firstChild; c; c = c.nextSibling)
				height += jq(c).outerHeight()!;
		}

		super.setFlexSizeH_(flexSizeH, zkn, height, isFlexMin);
	}

	/**
	 * Fits the height of the content block; it is called when the size changes.
	 */
	override onSize(): void {
		this._fixHgh();
		// B50-ZK-487
		// classicblue is deprecated and
		// shadow not used in breeze, sapphire and silvertail,
	}

	override clearCachedSize_(): void {
		super.clearCachedSize_();
		this.$n_('cave').style.height = '';
	}

	override updateDomStyle_(): void {
		super.updateDomStyle_();
		if (this.desktop) this.onSize();
	}

	/**
	 * Focuses the first focusable child, else the caption.
	 * @protected
	 */
	override focus_(timeout?: number): boolean {
		var cap = this.caption;
		for (var w = this.firstChild; w; w = w.nextSibling)
			if (w.desktop && w != cap && w.focus_(timeout))
				return true;
		return !!cap?.focus_(timeout);
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		zWatch.listen({onSize: this});
		var tt: HTMLElement | undefined;
		if (this.getTitle() && (tt = this.$n('title')))
			this.domListen_(tt, 'onClick', '_doTitleClick');
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		zWatch.unlisten({onSize: this});
		const tt = this.$n('title');
		if (tt)
			this.domUnlisten_(tt, 'onClick', '_doTitleClick');
		super.unbind_(skipper, after, keepRod);
	}

	// will be called while click on title and title exists but no caption
	/** @internal */
	_doTitleClick(evt: zk.Event, popupOnly?: boolean): void {
		if (this._closable) this.setOpen(!this.isOpen());
		super.doClick_(evt, popupOnly);
	}

	override onChildAdded_(child: zk.Widget): void {
		super.onChildAdded_(child);
		if (child instanceof zul.wgt.Caption) {
			this.caption = child;
			this.rerender();
		}
	}

	override onChildRemoved_(child: zk.Widget): void {
		super.onChildRemoved_(child);
		if (child == this.caption) {
			this.caption = undefined;
			this.rerender();
		}
	}

	//@Override, Bug ZK-1524: caption children should not considered.
	override getChildMinSize_(attr: zk.FlexOrient, wgt: zk.Widget): number {
		if (!(wgt instanceof zul.wgt.Caption))
			return super.getChildMinSize_(attr, wgt);
		return 0; // FIXME: prior to TS migration, it returns nothing here.
	}

	/**
	 * Adds `3d` (unless the mold is `default`), `notitle` (no caption and no title) and
	 * `collapsed` (closed, `default` mold).
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		var clsHTML = super.domClass_(no);
		if (!this._isDefault()) {
			if (clsHTML) clsHTML += ' ';
			clsHTML += this.$s('3d');
		}

		if (!this.caption && !this.getTitle()) {
			if (clsHTML) clsHTML += ' ';
			clsHTML += ' ' + this.$s('notitle');
		}

		if (!this._open && this._isDefault()) {
			if (clsHTML) clsHTML += ' ';
			clsHTML += this.$s('collapsed');
		}
		return clsHTML;
	}

	override afterAnima_(visible: boolean): void {
		super.afterAnima_(visible);
		this._afterOpen(visible);
	}

	/** @internal */
	_afterOpen(visible: boolean): void {
		if (!visible && this._isDefault())
			jq(this.$n()).addClass(this.$s('collapsed'));

		var p = this.parent;
		if (p) {
			var parentHasFlex = (p.getHflex && p.getHflex() != 'min') || (p.getVflex && p.getVflex() != 'min');
			if (parentHasFlex) {
				// ZK-3248: parent should resize if parent itself has flex
				zUtl.fireSized(p);
			} else {
				// ZK-2138: parent should resize if parent has child with vflex
				for (var c = p.firstChild; c; c = c.nextSibling) {
					if (c == this)
						continue;
					var vflex = c.getVflex();
					if (vflex && vflex != 'min') {
						zUtl.fireSized(p);
						break;
					}
				}
			}
		}
		// ZK-2978: should appear zul.Scrollbar after setOpen
		this.doResizeScroll_();
	}
}