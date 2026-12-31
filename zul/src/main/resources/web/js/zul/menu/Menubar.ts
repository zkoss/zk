/* Menubar.ts

	Purpose:

	Description:

	History:
		Thu Jan 15 09:02:32     2009, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * The menu related widgets, such as menubar and menuitem.
 * @internal
 */
function _closeOnOut(menubar: zul.menu.Menubar): void {
	//1) _noFloatUp: Bug 1852304: Safari/Chrome unable to popup with menuitem
	//   because popup causes mouseout, and mouseout casues onfloatup
	//2) _bOver: indicates whether it is over some part of menubar
	//3) Test also Bug 3052208
	if (!menubar._noFloatUp && !menubar._bOver && zul.menu._nOpen)
		zWatch.fire('onFloatUp', menubar);
}

/**
 * A container that usually contains menu elements.
 *
 * The corresponding Java class is `org.zkoss.zul.Menubar`.
 * The default ZCSS class is `z-menubar`.
 */
@zk.WrapClass('zul.menu.Menubar')
export class Menubar extends zul.Widget {
	override firstChild!: zul.menu.Menu | undefined;
	override lastChild!: zul.menu.Menu | undefined;
	/** @internal */
	_orient = 'horizontal';
	/** @internal */
	_bodyScrollLeft = 0;
	/** @internal */
	_lastTarget?: zul.menu.Menu;
	/** @internal */
	_noFloatUp?: boolean;
	/** @internal */
	_bOver?: boolean;
	/** @internal */
	_autodrop?: boolean;
	/** @internal */
	_scrollable: boolean | undefined; // eslint-disable-line zk/preferStrictBooleanType
	/** @internal */
	_scrolling?: boolean;
	/** @internal */
	_checkedMenusWidth?: number;
	/** @internal */
	_runId?: number;
	/** @internal */
	_pendingScrollcheck?: boolean;

	/**
	 * Returns the orient.
	 * @returns either `horizontal` or `vertical`
	 * @defaultValue `"horizontal"`
	 * @see {@link setOrient}
	 */
	getOrient(): string {
		return this._orient;
	}

	/**
	 * Sets the orient, and re-renders the menubar if it is changed.
	 * @param orient - either `horizontal` or `vertical`
	 * @param opts - `force` to re-render even if the value is unchanged.
	 * @see {@link getOrient}
	 */
	setOrient(orient: string, opts?: Record<string, boolean>): this {
		const o = this._orient;
		this._orient = orient;

		if (o !== orient || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns whether the menubar scrolling is enabled.
	 * @returns `true` if the scrolling is enabled; it only takes effect on a
	 * horizontal menubar, see {@link checkScrollable}.
	 * @defaultValue `false`
	 * @see {@link setScrollable}
	 */
	isScrollable(): boolean {
		return !!this._scrollable;
	}

	/**
	 * Sets whether to enable the menubar scrolling, with which the menus that do not
	 * fit in the width are reached by the scroll buttons. The menubar is re-rendered if
	 * the scrolling is in effect after the change (see {@link checkScrollable}).
	 * @param scrollable - whether to enable the scrolling
	 * @param opts - `force` to re-render even if the value is unchanged.
	 * @see {@link isScrollable}
	 */
	setScrollable(scrollable: boolean, opts?: Record<string, boolean>): this {
		const o = this._scrollable;
		this._scrollable = scrollable;

		if (o !== scrollable || opts?.force) {
			if (this.checkScrollable())
				this.rerender();
		}

		return this;
	}

	/**
	 * Returns whether to automatically drop down menus if user moves mouse over it.
	 * @returns `true` if the menus are dropped down automatically.
	 * @defaultValue `false`
	 * @see {@link setAutodrop}
	 */
	isAutodrop(): boolean {
		return !!this._autodrop;
	}

	/**
	 * Sets whether to automatically drop down menus if user moves mouse over it. The
	 * menus are also closed automatically a moment after the mouse leaves the menubar.
	 * @param autodrop - whether to drop down automatically
	 * @see {@link isAutodrop}
	 */
	setAutodrop(autodrop: boolean): this {
		this._autodrop = autodrop;
		return this;
	}

	/**
	 * Sets the width, and then checks whether the scrolling is required.
	 * @param width - the width, such as `100px`; `undefined` to clear it
	 * @returns this menubar
	 */
	override setWidth(width?: string): this {
		super.setWidth(width);
		this._checkScrolling();
		return this;
	}

	/**
	 * Returns the CSS class names; it also adds the one of the orient (`horizontal` or
	 * `vertical`) unless `no.zclass` is set.
	 * @param no - the parts to exclude
	 * @returns the CSS class names
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		var /*safe*/ sc = super.domClass_(no);
		if (!no || !no.zclass) {
			sc += ' ' + this.$s(this.isVertical() ? 'vertical' : 'horizontal');
		}
		return sc;
	}

	/**
	 * Unbinds the widget; it also removes the listeners of the mouse and the scroll
	 * buttons.
	 * @see {@link zk.Widget.unbind_}
	 */
	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		// a scroll still running would go on moving a body that is gone
		if (this._runId)
			this._afterMove();
		this._pendingScrollcheck = undefined;
		if (this.checkScrollable()) {
			var left = this.$n('left'),
				right = this.$n('right');
			if (left && right) {
				this.domUnlisten_(left, 'onClick', '_doScroll')
					.domUnlisten_(right, 'onClick', '_doScroll');
			}
			zWatch.unlisten({ onSize: this, _onFontsLoaded: this });
		}
		var n = this.$n_();
		n.removeEventListener('mouseleave', this.proxy(this._doMouseLeave));
		n.removeEventListener('mouseenter', this.proxy(this._doMouseEnter));

		this._lastTarget = undefined;
		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Binds the widget; it also listens to the mouse entering and leaving, and to the
	 * scroll buttons if the scrolling is in effect.
	 * @see {@link zk.Widget.bind_}
	 */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		var n = this.$n_();
		n.addEventListener('mouseenter', this.proxy(this._doMouseEnter));
		n.addEventListener('mouseleave', this.proxy(this._doMouseLeave));
		if (this.checkScrollable()) {
			var left = this.$n('left'),
				right = this.$n('right');
			if (left && right) {
				this.domListen_(left, 'onClick', '_doScroll')
					.domListen_(right, 'onClick', '_doScroll');
			}
			zWatch.listen({ onSize: this, _onFontsLoaded: this });
		}
	}

	/**
	 * Returns whether the menubar scrolling is in effect.
	 * @returns `true` if the scrolling is enabled and the menubar is horizontal.
	 */
	checkScrollable(): boolean {
		return !!this._scrollable && !this.isVertical();
	}

	/**
	 * Checks whether the scrolling is required, when the size is changed. It is called by
	 * the `onSize` watch.
	 */
	override onSize(): void {
		this._checkScrolling();
	}

	/**
	 * Checks whether the scrolling is required, after a menu is added.
	 * @param child - the added child
	 */
	override onChildAdded_(child: zul.menu.Menu): void {
		super.onChildAdded_(child);
		this._checkScrolling();
	}

	/**
	 * Checks whether the scrolling is required, after a menu is removed (unless it is
	 * replaced).
	 * @param child - the removed child
	 */
	override onChildRemoved_(child: zul.menu.Menu): void {
		super.onChildRemoved_(child);
		if (!this.childReplacing_)
			this._checkScrolling();
	}

	/** @internal */
	_onFontsLoaded(): void {
		// ZK-6424: a font that does not resize the menus must not check the scrolling again
		if (this.checkScrollable() && this._menusWidth() != this._checkedMenusWidth)
			this._checkScrolling();
	}

	/** @internal */
	_menusWidth(): number {
		let width = 0;
		jq(this.$n_('cave')).children().filter(':visible').each(function () {
			width += jq(this).outerWidth(true)!; //ZK-3095
		});
		return width;
	}

	/** @internal */
	_checkScrolling(): void {
		if (!this.checkScrollable()) return;
		// ZK-6424: the running arrow scroll would move the menus back after a check reset them
		if (this._runId) {
			this._pendingScrollcheck = true;
			return;
		}

		var node = this.$n();
		if (!node) return;
		jq(node).addClass(this.$s('scroll'));

		var nodeWidth = zk(node).contentWidth(),
			body = this.$n_('body'),
			children = jq(this.$n_('cave')).children().filter(':visible'),
			totalWidth = this._checkedMenusWidth = this._menusWidth();

		if (totalWidth >= nodeWidth)
			this._scrolling = true;
		else {
			this._scrolling = false;
			this._fixBodyScrollLeft(0);
			//ZK-3094: Scrollable menubar body is not properly resized after container resizing.
			body.style.width = '';
		}
		this._fixButtonPos(node);

		var fixedSize = nodeWidth - zk(this.$n('left')).offsetWidth() - zk(this.$n('right')).offsetWidth();
		if (this._scrolling) {
			body.style.width = jq.px0(fixedSize);
			this._fixScrollPos(children.last()[0]);
		}
	}

	/** @internal */
	_fixScrollPos(lastChild?: HTMLElement): void {
		if (lastChild) {
			var offsetLeft = lastChild.offsetLeft;
			if (offsetLeft < this._bodyScrollLeft) {
				this._fixBodyScrollLeft(offsetLeft);
			}
		}
	}

	/** @internal */
	_fixButtonPos(node: HTMLElement): void {
		var body = this.$n_('body'),
			left = this.$n_('left'),
			right = this.$n_('right'),
			css = this._scrolling ? 'addClass' as const : 'removeClass' as const;

		left.style.display = right.style.display = this._scrolling ? 'block' : 'none';
		jq(node)[css](this.$s('scroll'));
		body.style.marginLeft = this._scrolling ? jq.px(left.offsetWidth) : '0';
		body.style.marginRight = this._scrolling ? jq.px(right.offsetWidth) : '0';
	}

	/** @internal */
	_forceStyle(node: HTMLElement, value: string): void {
		if (zk.parseInt(value) < 0)
			return;
		node.style.width = value;
	}

	/** @internal */
	_doMouseEnter(evt: MouseEvent): void {
		this._bOver = true;
		this._noFloatUp = false;
	}

	/** @internal */
	_doMouseLeave(evt: MouseEvent): void {
		this._bOver = false;
		this._closeOnOut();
	}

	/** @internal */
	_doScroll(evt: zk.Event): void {
		this._scroll(evt.domTarget == this.$n('left') || evt.domTarget.parentNode == this.$n('left') ? 'left' : 'right');
	}

	/** @internal */
	_fixBodyScrollLeft(scrollLeft: number): void {
		this.$n_('body').scrollLeft = this._bodyScrollLeft = scrollLeft;
	}

	/** @internal */
	_scroll(direction: string): void {
		if (!this.checkScrollable() || this._runId) return;
		var body = this.$n_('body'),
			currScrollLeft = this._bodyScrollLeft,
			children = jq(this.$n_('cave')).children().filter(':visible'),
			childrenLen = children.length,
			movePos = 0;

		if (!childrenLen) return;
		switch (direction) {
			case 'left':
				for (var i = 0; i < childrenLen; i++) {
					// B50-ZK-381: Menu scrolling bug
					// child width may be larger than body.offsetWidth
					if (children[i].offsetLeft >= currScrollLeft
						|| children[i].offsetLeft + (children[i].offsetWidth - body.offsetWidth) >= currScrollLeft) {
						var preChild = children[i].previousSibling;
						if (!preChild) return;
						movePos = (preChild as HTMLElement).offsetLeft;
						if (isNaN(movePos)) return;
						this._runId = setInterval(() => {
							if (!this._moveTo(body, movePos)) {
								this._finishMove();
							}
						}, 10);
						return;
					}
				}
				break;
			case 'right':
				var currRight = currScrollLeft + body.offsetWidth;
				for (var i = 0; i < childrenLen; i++) {
					var currChildRight = children[i].offsetLeft + children[i].offsetWidth;
					if (currChildRight > currRight) {
						movePos = currScrollLeft + (currChildRight - currRight);
						if (isNaN(movePos)) return;
						this._runId = setInterval(() => {
							if (!this._moveTo(body, movePos)) {
								this._finishMove();
							}
						}, 10);
						return;
					}
				}
				break;
		}
	}

	/** @internal */
	_moveTo(body: HTMLElement, moveDest: number): boolean {
		var currPos = this._bodyScrollLeft;
		if (currPos == moveDest)
			return false;

		var step = 5,
			delta = currPos > moveDest ? -step : step,
			setTo = currPos + delta;
		if ((setTo < moveDest && delta < 0) || (setTo > moveDest && delta > 0))
			setTo = moveDest;

		this._fixBodyScrollLeft(setTo);
		return true;
	}

	/** @internal */
	_finishMove(): void {
		this._afterMove();
		if (this._pendingScrollcheck) {
			this._pendingScrollcheck = false;
			this._checkScrolling();
		}
	}

	/** @internal */
	_afterMove(): void {
		clearInterval(this._runId);
		this._runId = undefined;
	}

	/**
	 * Inserts the HTML of the child into the cave, and binds the child.
	 * @param child - the child to insert
	 * @param before - the child that the new one is inserted before; appended if omitted
	 * @param desktop - the desktop
	 */
	override insertChildHTML_(child: zul.menu.Menu, before?: zk.Widget, desktop?: zk.Desktop): void {
		var vert = this.isVertical();
		if (before)
			jq(before.$n_()).before(/*safe*/
				this.encloseChildHTML_({ child: child, vertical: vert })!);
		else
			jq(this.$n_('cave')).append(/*safe*/
				this.encloseChildHTML_({ child: child, vertical: vert })!);

		child.bind(desktop);
	}

	/**
	 * Removes the DOM of the child.
	 * @param child - the child to remove
	 * @param ignoreDom - whether to skip removing the DOM
	 */
	override removeChildHTML_(child: zul.menu.Menu, ignoreDom?: boolean): void {
		super.removeChildHTML_(child, ignoreDom);
	}

	/**
	 * Renders the HTML of a child.
	 * @param opts - `child` is the child to render, `vertical` tells whether the menubar
	 * is vertical (it is not used by this implementation), and `out` is the array to push
	 * the HTML into
	 * @returns the HTML if `out` is not specified.
	 * @internal
	 */
	encloseChildHTML_(opts: { child: zk.Widget; vertical: boolean; out?: string[] }): string | undefined {
		var out = opts.out ?? new zk.Buffer(),
			child = opts.child;
		child.redraw(out);
		if (!opts.out) return out.join('');
		return undefined;
	}

	/** @internal */
	_closeOnOut(): void {
		if (this._autodrop && !zul.Widget.getOpenTooltip()) //dirty fix: don't auto close if tooltip shown
			setTimeout(() => _closeOnOut(this), 200);
	}

	/**
	 * Returns whether it is a vertical menubar.
	 * @returns `true` if the orient is `vertical`.
	 * @see {@link getOrient}
	 * @since 9.5.0
	 */
	isVertical(): boolean {
		return 'vertical' == this.getOrient();
	}

	/**
	 * Moves the focus to the previous or next enabled menu with the arrow keys (left and
	 * right for a horizontal menubar, up and down for a vertical one); then calls the
	 * super method.
	 * @param evt - the widget event
	 */
	override doKeyDown_(evt: zk.Event): void {
		var direction = 0,
			isVertical = this.isVertical(),
			currentTarget = evt.target;
		switch (evt.key) {
			case 'ArrowLeft':
				if (!isVertical) direction = -1;
				break;
			case 'ArrowUp':
				if (isVertical) direction = -1;
				break;
			case 'ArrowRight':
				if (!isVertical) direction = 1;
				break;
			case 'ArrowDown':
				if (isVertical) direction = 1;
				break;
		}
		if (direction && currentTarget) {
			var target = direction < 0
				? this._getPrevVisibleMenuTarget(currentTarget)
				: this._getNextVisibleMenuTarget(currentTarget);
			if (target)
				target.focus();
			evt.stop();
		}
		super.doKeyDown_(evt);
	}

	/** @internal */
	_getPrevVisibleMenuTarget(currentTarget: zk.Widget): zk.Widget | undefined {
		var prev = currentTarget.previousSibling;
		if (!prev) {
			prev = this.lastChild;
		}
		return prev ? this._prevVisibleMenu(prev) : undefined;
	}

	/** @internal */
	_getNextVisibleMenuTarget(currentTarget: zk.Widget): zk.Widget | undefined {
		var next = currentTarget.nextSibling;
		if (!next) {
			next = this.firstChild;
		}
		return next ? this._nextVisibleMenu(next) : undefined;
	}

	/** @internal */
	_nextVisibleMenu(menu?: zk.Widget): zk.Widget | undefined {
		for (var m = menu; m; m = m.nextSibling) {
			if (Menubar._isActiveItem(m))
				return m;
		}
		if (this.firstChild == menu)
			return menu;
		return this._nextVisibleMenu(this.firstChild);
	}

	/** @internal */
	_prevVisibleMenu(menu?: zk.Widget): zk.Widget | undefined {
		for (var m = menu; m; m = m.previousSibling) {
			if ((this.$class as typeof Menubar)._isActiveItem(m))
				return m;
		}
		if (this.lastChild == menu)
			return menu;
		return this._prevVisibleMenu(this.lastChild);
	}

	/** @internal */
	static _isActiveItem(wgt: zk.Widget): boolean {
		return wgt.isVisible()
			&& (wgt instanceof zul.menu.Menu || wgt instanceof zul.menu.Menuitem)
			&& !wgt.isDisabled();
	}
}