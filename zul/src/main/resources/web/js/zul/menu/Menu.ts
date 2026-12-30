/* Menu.ts

	Purpose:

	Description:

	History:
		Thu Jan 15 09:02:33     2009, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
function _toggleClickableCSS(wgt: zul.menu.Menu, remove?: boolean): void {
	if (wgt.isListen('onClick')) {
		jq(wgt.$n_())[remove ? 'removeClass' : 'addClass'](wgt.$s('hover'));
	}
}
function _doClick(wgt: zul.menu.Menu, evt: zk.Event): void {
	var byKeyboard = evt.name == 'onKeyDown',
		n = wgt.$n_();
	if (wgt.isListen('onClick')) {
		var clk = jq(n).find('.' + wgt.$s('separator')),
			zclk = zk(clk),
			offsetX = zclk.revisedOffset()[0];

		//Bug ZK-1357: minus 10px for easily open menupopup when click near arrow icon
		if (jq(n).hasClass('z-menu-clickable') && evt.pageX > offsetX) {
			jq(n).addClass(wgt.$s('selected'));
			wgt.menupopup!._shallClose = false;
			wgt._togglePopup(byKeyboard);
			evt.stop();
		} else
			wgt.fireX(new zk.Event(wgt, 'onClick', evt.data));

	} else {
		jq(n).addClass(wgt.isTopmost() ? wgt.$s('selected') : wgt.$s('hover'));
		wgt.menupopup!._shallClose = false;
		wgt._togglePopup(byKeyboard);
	}
}

function _isActiveItem(wgt: zul.menu.Menu): boolean {
	return wgt.isVisible() && wgt instanceof zul.menu.Menu && !wgt.isDisabled();
}
function _nextVisibleMenu(menu: zul.menu.Menu): zul.menu.Menu {
	for (var m: zul.menu.Menu | undefined = menu; m; m = m.nextSibling) {
		if (_isActiveItem(m))
			return m;
	}
	var mb = menu.parent!;
	if (mb.firstChild == menu)
		return menu;
	return _nextVisibleMenu(mb.firstChild!);
}

function _prevVisibleMenu(menu: zul.menu.Menu): zul.menu.Menu {
	for (var m: zul.menu.Menu | undefined = menu; m; m = m.previousSibling) {
		if (_isActiveItem(m))
			return m;
	}
	var mb = menu.parent!;
	if (mb.lastChild == menu)
		return menu;
	return _prevVisibleMenu(mb.lastChild!);
}
/**
 * An element, much like a button, that is placed on a menu bar.
 * When the user clicks the menu element, the child {@link Menupopup}
 * of the menu will be displayed.
 * This element is also used to create submenus (of {@link Menupopup}).
 *
 * The corresponding Java class is `org.zkoss.zul.Menu`.
 * The default ZCSS class is `z-menu`.
 */
@zk.WrapClass('zul.menu.Menu')
export class Menu extends zul.LabelImageWidget implements zul.LabelImageWidgetWithDisable {
	// parent could be null as asserted in getMenubar
	override parent!: zul.menu.Menubar | undefined;
	override nextSibling!: zul.menu.Menu | undefined;
	override previousSibling!: zul.menu.Menu | undefined;
	/** The {@link Menupopup} this menu owns; `undefined` if none. It is set when the
	 * child is added.
	 */
	menupopup?: zul.menu.Menupopup | undefined;
	/** @internal */
	_content?: string;
	/** @internal */
	_contentHandler?: zul.menu.ContentHandler | zkex.inp.ContentHandler;
	/** @internal */
	_ignoreActive?: boolean;
	/** @internal */
	_topmost = false;
	/** @internal */
	_disabled = false;
	/** @internal */
	_autodisable?: string;

	/**
	 * Returns the embedded content (i.e., HTML tags) that is shown as part of the
	 * description. It is useful to show the description in a more versatile way.
	 * @returns the content; `undefined` if not set.
	 * @defaultValue `undefined` (no content; the server's empty string)
	 * @see {@link setContent}
	 */
	getContent(): string | undefined {
		return this._content;
	}

	/**
	 * Sets the embedded content (i.e., HTML tags) that is
	 * shown as part of the description.
	 *
	 * The content is sanitized with DOMPurify and is popped up when the user clicks the
	 * menu, if the menu has no {@link menupopup}. An empty content does not update
	 * the content already shown. The menu is also re-rendered if the content popup is not
	 * rendered yet. With the PE or EE edition, `#color=#RRGGBB` creates a
	 * {@link zkex.inp.Colorbox} automatically.
	 * @example
	 * ```ts
	 * menu.setContent('#color=#FFFFFF');
	 * ```
	 * @param content - the embedded content
	 * @param opts - `force` to update even if the content is unchanged.
	 * @see {@link getContent}
	 */
	setContent(content: string, opts?: Record<string, boolean>): this {
		const o = this._content;
		this._content = content;

		if (o !== content || opts?.force) {
			if (!content || content.length == 0)
				return this;

			if (!this._contentHandler) {
				if (zk.feature.pe) {
					var self = this;
					zk.load('zkex.inp', undefined, function () {
						self._contentHandler = new zkex.inp.ContentHandler(self, content);
					});
					return this;
				}
				this._contentHandler = new zul.menu.ContentHandler(this, content);
			} else
				this._contentHandler.setContent(content);
		}

		return this;
	}

	/**
	 * Returns whether it is disabled.
	 * @returns `true` if it is disabled.
	 * @defaultValue `false`
	 * @see {@link setDisabled}
	 * @since 8.0.3
	 */
	isDisabled(): boolean {
		return this._disabled;
	}

	/**
	 * Sets whether it is disabled.
	 *
	 * If the menu is bound, the `disabled` and `tabindex` attributes of the anchor are
	 * updated. A disabled menu ignores clicks and the mouse entering.
	 * @param disabled - whether it is disabled
	 * @param opts - `force` to update the DOM even if the value is unchanged.
	 * @see {@link isDisabled}
	 * @since 8.0.3
	 */
	setDisabled(disabled: boolean, opts?: Record<string, boolean>): this {
		const o = this._disabled;
		this._disabled = disabled;

		if (o !== disabled || opts?.force) {
			if (!this.desktop)
				return this;
			if (disabled) {
				jq(this.$n_('a'))
					.attr('disabled', 'disabled')
					.attr('tabindex', '-1');
			} else {
				jq(this.$n_('a'))
					.removeAttr('disabled')
					.removeAttr('tabindex');
			}
		}

		return this;
	}

	/**
	 * Returns the image URI.
	 * @returns the image URI; `undefined` if not set.
	 * @see {@link setImage}
	 */
	override getImage(): string | undefined {
		return this._image;
	}

	/**
	 * Sets the image URI, and re-renders the menu if it is changed.
	 * @param image - the URI of the image
	 * @param opts - `force` to update even if the image is unchanged.
	 * @see {@link getImage}
	 */
	override setImage(image: string, opts?: Record<string, boolean>): this {
		const o = this._image;
		this._image = image;

		if (o !== image || opts?.force) {
			if (image && this._preloadImage) zUtl.loadImage(image);
			this.rerender();
		}

		return this;
	}

	/**
	 * Opens the menupopup that belongs to the menu.
	 *
	 * This function is only applied when it is the topmost menu, i.e. the parent of the
	 * menu is {@link Menubar}; it does nothing otherwise.
	 * @since 6.0.0
	 */
	open(): void {
		if (this.desktop && this.isTopmost()) {
			jq(this.$n_()).addClass(this.$s('selected'));
			var mb = this.getMenubar()!;
			if (mb._lastTarget)
				(this.$class as typeof Menu)._rmActive(mb._lastTarget);
			mb._lastTarget = this;
			this.menupopup!._shallClose = false;
			this._togglePopup();
		}
	}

	// since ZK 6.5.0 internal use only.
	/**
	 * Returns the anchor element of the menu.
	 * @internal
	 */
	getAnchor_(): HTMLAnchorElement | undefined {
		return this.$n('a');
	}

	/**
	 * Returns the HTML content of the menu: the image (or an empty placeholder), the
	 * icon, the label, the separator and the arrow icon. The arrow points down for a
	 * topmost menu of a horizontal menubar, and right otherwise.
	 */
	override domContent_(): string {
		var label = '<span class="' + this.$s('text') + '">'
					+ (zUtl.encodeXML(this.getLabel())) + '</span>',
		img = this.getImage(),
		icon = '<i class="' + this.$s('icon') + ' z-icon-caret-'
				+ (this.isTopmost() && !this.isVertical_() ? 'down' : 'right') + '" aria-hidden="true"></i>',
		separator = '<div class="' + this.$s('separator') + '" aria-hidden="true"></div>',
		/*safe*/ iconSclass = this.domIcon_();

		if (img)
			/*safe*/ img = '<img id="' + this.uuid + '-img" src="' + /*safe*/ zUtl.encodeXMLAttribute(img) + '" class="' + this.$s('image') + '" align="absmiddle" alt="" aria-hidden="true" />'
				+ (iconSclass ? ' ' + /*safe*/ iconSclass : '');
		else {
			if (iconSclass) {
				img = iconSclass;
			} else {
				/*safe*/ img = '<img id="' + this.uuid + '-img" ' + (this.isTopmost() ? 'style="display:none"' : '')
					+ ' src="data:image/png;base64,R0lGODlhAQABAIAAAAAAAAAAACH5BAEAAAAALAAAAAABAAEAAAICRAEAOw==" class="'
					+ this.$s('image') + '" align="absmiddle" alt="" aria-hidden="true" />';
			}
		}
		return img + label + separator + icon;
	}

	/**
	 * Returns whether this is a top-level menu, i.e., not owned by another
	 * {@link Menupopup}.
	 * @returns `true` if the parent is not a menupopup.
	 */
	isTopmost(): boolean {
		return this._topmost;
	}

	/**
	 * Records whether it is a top-level menu: the new parent is not a {@link Menupopup}.
	 */
	override beforeParentChanged_(newParent: zk.Widget | undefined): void {
		this._topmost = !!newParent && !(newParent instanceof zul.menu.Menupopup);
		super.beforeParentChanged_(newParent);
	}

	/**
	 * Remembers the child {@link Menupopup}, and drops the content handler of
	 * {@link setContent}, which is only for a menu without a menupopup; the menu is
	 * re-rendered without the content popup.
	 */
	override onChildAdded_(child: zk.Widget): void {
		super.onChildAdded_(child);
		if (child instanceof zul.menu.Menupopup) {
			this.menupopup = child;

			if (this._contentHandler)
				this._contentHandler.destroy();
		}
	}

	/**
	 * Forgets the removed {@link Menupopup}, and resumes the content handler, if any.
	 */
	override onChildRemoved_(child: zk.Widget): void {
		super.onChildRemoved_(child);
		if (child == this.menupopup) {
			this.menupopup = undefined;

			if (this._contentHandler)
				this._contentHandler.setContent(this._content);
		}
	}

	/**
	 * Returns the {@link Menubar} that contains this menu.
	 * @returns the menubar; `undefined` if not available.
	 */
	getMenubar(): zul.menu.Menubar | undefined {
		for (var p: zk.Widget | undefined = this.parent; p; p = p.parent) {
			if (p instanceof zul.menu.Menubar)
				return p;

			if (!(p instanceof zul.menu.Menupopup || p instanceof zul.menu.Menu))
				break;
		}
		return undefined;
	}

	/**
	 * Shows the content popup of {@link setContent}, if any. It is called when the user
	 * clicks a menu that has no menupopup.
	 * @see {@link setContent}
	 */
	onShow(): void {
		if (this._contentHandler)
			this._contentHandler.onShow();
	}

	/**
	 * Hides the content popup of {@link setContent} unless the origin is inside this
	 * menu. It is called by the `onFloatUp` watch.
	 * @param ctl - the watch controller
	 */
	onFloatUp(ctl: zk.ZWatchController): void {
		if (this._contentHandler)
			this._contentHandler.onFloatUp(ctl);
	}

	/**
	 * Hides the content popup of {@link setContent}, if any. It is called by the
	 * `onHide` watch.
	 */
	onHide(): void {
		if (this._contentHandler)
			this._contentHandler.onHide();
	}

	/**
	 * Focuses the anchor of the menu, or falls back to the default.
	 * @param timeout - the delay, in milliseconds, before focusing
	 * @param ignoreActive - `true` to skip the active (focus) effect of the menu
	 * @returns `true` if the anchor is focused, or the result of the super method.
	 */
	override focus_(timeout?: number, ignoreActive?: boolean/* used for Menupopup.js*/): boolean {
		// No isTopmost() gate, as in Menuitem: the root <li> is role="none" with no tabindex,
		// so the Widget.focus_ fallback cannot focus a submenu row.
		if (zk(this.getAnchor_()).focus(timeout)) {
			// fixed for pressing TAB key from menupopup when the menupopup
			// is the last one, in IE it will delay to show the active effect.
			// We have to use the ignoreActive to avoid adding the active effect
			// to the menu widget.
			if (ignoreActive) {
				this._ignoreActive = true;
			}
			return true;
		}
		return super.focus_(timeout);
	}

	// used for Menupopup.js
	/**
	 * Returns the previous enabled and visible menu, wrapping around the menubar.
	 * @internal
	 */
	_getPrevVisibleMenu(): zul.menu.Menu {
		var prev = this.previousSibling;
		if (!prev) {
			var mb = this.getMenubar();
			if (mb)
				prev = mb.lastChild;
		}
		return prev ? _prevVisibleMenu(prev) : this;
	}

	// used for Menupopup.js
	/**
	 * Returns the next enabled and visible menu, wrapping around the menubar.
	 * @internal
	 */
	_getNextVisibleMenu(): zul.menu.Menu {
		var next = this.nextSibling;
		if (!next) {
			var mb = this.getMenubar();
			if (mb)
				next = mb.firstChild;
		}
		return next ? _nextVisibleMenu(next) : this;
	}

	/**
	 * Handles the keys of a topmost menu: Up closes the menupopup and gives the menu
	 * the focus effect, Down opens the menupopup and moves the focus into it, Enter and
	 * Space click the menu (`onClick` is fired if listened, otherwise the menupopup is
	 * toggled; the keys are rotated for a vertical menubar), and Tab removes the active
	 * effect. Then calls the super method.
	 * @param evt - the widget event
	 */
	override doKeyDown_(evt: zk.Event): void {

		if (this.isTopmost()) {
			var keyCode = evt.keyCode;

			if (this.isVertical_()) {
				switch (keyCode) {
				case 38: //UP
					keyCode = 37;
					break;
				case 40: //DOWN
					keyCode = 39;
					break;
				case 37: //LEFT
					keyCode = 38;
					break;
				case 39: //RIGHT
					keyCode = 40;
					break;
				}
			}
			switch (keyCode) {
			case 38: //UP
				// 1. close the menupopup if any.
				// 2. make the menu as focus effect
				var pp = this.menupopup;
				if (pp && pp.isOpen()) {
					jq(this.$n_()).removeClass(this.$s('hover')).removeClass(this.$s('selected'));
					pp.close();
				}
				(this.$class as typeof Menu)._addActive(this, 'focus');
				evt.stop();
				break;
			case 40: //DOWN
				// 1. open menupopup if any.
				// 2. pass the focus control to menupopup
				if (this.menupopup && !this._disabled) {
					jq(this.$n_()).addClass(this.$s('selected')).removeClass(this.$s('hover'));
					this.menupopup._shallClose = false;
					this.menupopup.open(undefined, undefined, undefined, {focusFirst: true, sendOnOpen: true, disableMask: true});
				}
				evt.stop();
				break;
			case 13: //ENTER
			case 32: //SPACE
				// 1. toggle the open/close status for the menupopup, if any.
				if (this.menupopup)
					_doClick(this, evt);
				evt.stop();
				break;
			case 9:
				// 1. deactive this menu, then it will jump to the next focus target.
				(this.$class as typeof Menu)._rmActive(this);
				break;
			}
		}
		super.doKeyDown_(evt);
	}

	/**
	 * Does not handle the arrow keys, so they reach the menupopup, and handles the other
	 * keys as the super method does.
	 * @param evt - the widget event
	 * @param simulated - see the super method
	 * @returns `false` for an arrow key; the result of the super method otherwise.
	 */
	override afterKeyDown_(evt: zk.Event, simulated?: boolean): boolean {
		// ZK-5805, as in Menuitem: the arrows must reach the menupopup rather than be consumed
		// as an ancestor's CtrlKey.
		return evt.keyCode >= 37 && evt.keyCode <= 40 ? false : super.afterKeyDown_(evt, simulated);
	}

	/**
	 * Applies the focus effect to a topmost menu, removing that of the last target; then
	 * calls the super method.
	 * @param evt - the widget event
	 */
	override doFocus_(evt: zk.Event): void {
		if (this.isTopmost()) {
			var menubar = this.getMenubar(),
				$menu = this.$class as typeof Menu;

			if (menubar && menubar._lastTarget)
				$menu._rmActive(menubar._lastTarget);
			if (!this._ignoreActive)
				$menu._addActive(this, 'focus');
		}
		// delete the variable used for IE
		delete this._ignoreActive;
		super.doFocus_(evt);
	}

	/**
	 * Binds the widget; it also listens to the focus, blur and mouse enter and leave of
	 * the anchor, and binds the content handler.
	 * @see {@link zk.Widget.bind_}
	 */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);

		var anc = this.getAnchor_()!;

		this.domListen_(anc, 'onFocus', 'doFocus_') // used to handle keystroke
			.domListen_(anc, 'onBlur', 'doBlur_')
			.domListen_(anc, 'onMouseEnter')
			.domListen_(anc, 'onMouseLeave');


		if (this.isTopmost() && this.isListen('onClick')) {
			jq(this.$n_()).addClass(this.$s('clickable'));
		}

		if (this._contentHandler)
			this._contentHandler.bind();
	}

	/**
	 * Unbinds the widget; it also removes the listeners and the content handler.
	 * @see {@link zk.Widget.unbind_}
	 */
	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		if (this.menupopup?.isOpen())
			this.menupopup.close(); // ZK-6441: it needs the DOM of this menu, which is gone once it unbinds itself
		var anc = this.getAnchor_()!;
		this.domUnlisten_(anc, 'onFocus', 'doFocus_')
			.domUnlisten_(anc, 'onBlur', 'doBlur_')
			.domUnlisten_(anc, 'onMouseEnter')
			.domUnlisten_(anc, 'onMouseLeave');

		if (this._contentHandler)
			this._contentHandler.unbind();

		super.unbind_(skipper, after, keepRod);
	}

	// used for overriding from different theme
	/** @internal */
	_getArrowWidth(): number {
		return 20;
	}

	/** @internal */
	_showContentHandler(): void {
		var content = this._contentHandler;
		if (content && !content.isOpen())
			content.onShow();
	}

	/** @internal */
	_hideContentHandler(): void {
		var content = this._contentHandler;
		if (content && content.isOpen()) {
			content.onHide();
			if (this.isTopmost())
				this.focus();
			else
				this.parent!.focus();
		}
	}

	/**
	 * Opens or closes the menupopup, fires `onClick` (if listened) or shows the content,
	 * unless disabled. The event is always stopped, so the click is not propagated.
	 * @param evt - the widget event
	 * @param popupOnly - not used by this implementation.
	 */
	override doClick_(evt: zk.Event, popupOnly?: boolean): void {
		if (!this._disabled) {
			if (this.menupopup) {
				if (this.isTopmost())
					this.getMenubar()!._lastTarget = this;
				_doClick(this, evt);
			} else {
				this._showContentHandler();
			}
		}
		evt.stop();
	}

	/**
	 * Shows the content popup of a non-topmost menu; then calls the super method.
	 * @param evt - the widget event
	 */
	override doMouseOver_(evt: zk.Event): void {
		if (!this.isTopmost()) {
			this._showContentHandler();
		}
		super.doMouseOver_(evt);
	}

	/** @internal */
	_togglePopup(byKeyboard?: boolean): void {
		if (!this.menupopup && this._contentHandler) {
			this._showContentHandler();
		} else {
			if (!this.menupopup!.isOpen()) {
				if (this.isTopmost())
					_toggleClickableCSS(this);
				this.menupopup!.open(undefined, undefined, undefined, {focusFirst: byKeyboard, sendOnOpen: true, disableMask: true});
			} else if (this.isTopmost())
				this.menupopup!.close({sendOnOpen: true});
			else
				zk(this.menupopup!.$n('a')).focus();
		}
	}

	/** @internal */
	_doMouseEnter(evt: zk.Event): void {
		var menubar = this.getMenubar();
		if (menubar) {
			menubar._noFloatUp = false;
		}
		if (this._disabled) return;
		var	topmost = this.isTopmost();
		if (topmost)
			_toggleClickableCSS(this);

		if (this.menupopup)
			this.menupopup._shallClose = false;
		if (!topmost) {
			zWatch.fire('onFloatUp', this);
			if (this.menupopup && !this.menupopup.isOpen()) this.menupopup.open();
			// FIXME: Only Menupopup defines `removeActive_`, but shouldn't the parent be a Menubar?
			(this.parent as unknown as zul.menu.Menupopup).removeActive_();
		} else {
			// NOTE: It has always been the case that menubar is assumed to exist in this branch,
			// i.e., if `topmost` holds, but menubar is tested for nullity in the beginning of this
			// function, i.e., `if (menubar) { menubar._noFloatUp = false; }`. Is this intended?
			if (this.menupopup && menubar!._autodrop) {
				zWatch.fire('onFloatUp', this);
				if (!this.menupopup.isOpen()) this.menupopup.open();
			} else {
				var target = menubar!._lastTarget;
				if (target && target != this) {
					(this.$class as typeof Menu)._rmActive(target);
					if (target.menupopup && target.menupopup.isVisible()) {
						target.menupopup.close({sendOnOpen: true});
						if (this.menupopup) this.menupopup.open();
					}
				}
			}
		}
		(this.$class as typeof Menu)._addActive(this, 'hover');
	}

	/** @internal */
	_doMouseLeave(evt: zk.Widget): void { //not zk.Widget.doMouseOut_
		var menubar = this.getMenubar();
		this._updateHoverImage();
		if (this._disabled) return;
		var topmost = this.isTopmost(),
			menupopup = this.menupopup;
		if (topmost) { //implies menubar
			(this.$class as typeof Menu)._rmActive(this, true);
			if (menupopup && menubar!._autodrop) {
				if (menupopup.isOpen())
					menupopup._shallClose = true; //autodrop -> autoclose if mouseout
			}
		} else if (!menupopup || !menupopup.isOpen())
			(this.$class as typeof Menu)._rmActive(this);
	}

	/**
	 * Returns the DOM node of the image: the first child of the anchor.
	 * @returns the image node; `undefined` if there is no image or hover image, or the
	 * widget is not bound.
	 */
	override getImageNode(): HTMLImageElement | undefined {
		if (!this._eimg && (this._image || this._hoverImage)) {
			var n = this.$n();
			if (n)
				this._eimg = this.$n_('a').firstChild as HTMLImageElement | undefined;
		}
		return this._eimg;
	}

	/**
	 * Returns `true` for a descendant {@link Menupopup}, so an `onFloatUp` fired by this
	 * menu does not close its own menupopup.
	 * @param des - the descendant widget
	 * @returns `true` for a menupopup.
	 */
	override ignoreDescendantFloatUp_(des: zk.Widget): boolean {
		return des && des instanceof zul.menu.Menupopup;
	}

	/**
	 * Returns whether the menu is laid out vertically: it is topmost and its menubar is
	 * vertical.
	 * @internal
	 */
	isVertical_(): boolean {
		if (this.isTopmost()) {
			var bar = this.getMenubar();
			if (bar)
				return bar.isVertical();
		}
		return false;
	}

	/** @internal */
	static _isActive(wgt: zul.menu.Menu, type: string): boolean {
		var top = wgt.isTopmost(),
			n = wgt.$n_(),
			menupopup = wgt.menupopup,
			cls = top ? menupopup && menupopup.isOpen() ? wgt.$s('selected') : wgt.$s(type) : wgt.$s(type);
		return jq(n).hasClass(cls);
	}

	/** @internal */
	static _addActive(wgt: zul.menu.Menu, type: string): void {
		var top = wgt.isTopmost(),
			n = wgt.$n_(),
			menupopup = wgt.menupopup,
			cls = top ? menupopup && menupopup.isOpen() ? wgt.$s('selected') : wgt.$s(type) : wgt.$s(type);
		jq(n).addClass(cls);
		if (top) {
			var mb = wgt.getMenubar();
			if (mb)
				mb._lastTarget = wgt;
		} else if (wgt.parent instanceof zul.menu.Menupopup) {
			const parentMenupopup = wgt.parent;
			parentMenupopup.addActive_(wgt);
			if (parentMenupopup.parent instanceof zul.menu.Menu)
				this._addActive(parentMenupopup.parent, type);
		}
	}

	/** @internal */
	static _rmActive(wgt: zul.menu.Menu, ignoreSeld?: boolean/* used for mouseout when topmost*/): void {
		var top = wgt.isTopmost(),
			n = wgt.$n_(),
			menupopup = wgt.menupopup,
			anode = (top && !ignoreSeld && menupopup && menupopup.isOpen()) ? jq(n).removeClass(wgt.$s('selected')) : jq(n).removeClass(wgt.$s('hover')).removeClass(wgt.$s('focus'));
		if (top && !(anode.hasClass(wgt.$s('selected')) || (anode.hasClass(wgt.$s('hover')) || anode.hasClass(wgt.$s('focus')))))
			_toggleClickableCSS(wgt, true);
	}

	// Prior to TS migration, this method was accidentally declared in ContentHandler.
	/**
	 * Renders a placeholder, in the form of an empty `li`, for the deferred rendering.
	 * @param out - the array to push the HTML into
	 */
	override deferRedrawHTML_(out: string[]): void {
		out.push('<li', this.domAttrs_({domClass: true}), ' class="z-renderdefer"></li>');
	}
}

@zk.WrapClass('zul.menu.ContentHandler')
export class ContentHandler extends zk.Object {
	/** @internal */
	_wgt: Menu;
	/** @internal */
	_content?: string;
	/** @internal */
	_shadow?: zk.eff.Shadow;
	/** @internal */
	_pp?: HTMLElement;

	/**
	 * Creates the content handler.
	 * @param wgt - the menu that owns the content
	 * @param content - the embedded content
	 */
	constructor(wgt: zul.menu.Menu, content: string) {
		super();
		this._wgt = wgt;
		this._content = content;
	}

	/**
	 * Sets the content, and re-renders the menu if it is changed.
	 * @param content - the embedded content
	 * @returns this handler
	 */
	setContent(content: string | undefined): this {
		if (this._content != content || !this._pp) {
			this._content = content;
			this._wgt.rerender();
		}
		return this;
	}

	/**
	 * Renders the content popup, with the content sanitized.
	 * @param out - the array to push the HTML into
	 */
	redraw(out: string[]): void {
		var wgt = this._wgt;

		out.push('<div id="', /*safe*/ wgt.uuid, '-cnt-pp" class="', wgt.$s('content-popup'),
			'" style=""><div class="', wgt.$s('content-body'), '">', DOMPurify.sanitize(this._content!), '</div></div>');
	}

	/**
	 * Binds the content popup: listens to the click of the menu (if it has no menupopup)
	 * and to the mouse entering and leaving of the popup.
	 */
	bind(): void {
		var wgt = this._wgt;
		if (!wgt.menupopup) {
			wgt.domListen_(wgt.$n_(), 'onClick', 'onShow');
			zWatch.listen({onFloatUp: wgt, onHide: wgt});
		}

		this._pp = wgt.$n('cnt-pp');

		jq(this._pp, zk)
			.on('mouseenter', this.proxy(this._doMouseEnter))
			.on('mouseleave', this.proxy(this._doMouseLeave));
	}

	/** Unbinds the content popup and removes the listeners. */
	unbind(): void {
		var wgt = this._wgt;
		if (!wgt.menupopup) {
			if (this._shadow) {
				this._shadow.destroy();
				this._shadow = undefined;
			}
			wgt.domUnlisten_(wgt.$n_(), 'onClick', 'onShow');
			zWatch.unlisten({onFloatUp: wgt, onHide: wgt});
		}

		jq(this._pp, zk)
			.off('mouseenter', this.proxy(this._doMouseEnter))
			.off('mouseleave', this.proxy(this._doMouseLeave));
		this._pp = undefined;
	}

	/**
	 * Returns whether the content popup is visible.
	 * @returns `true` if it is visible.
	 */
	isOpen(): boolean {
		var pp = this._pp;
		return (!!pp && zk(pp).isVisible());
	}

	/** @internal */
	_doMouseEnter(): void {
		var menubar = this._wgt.getMenubar();
		if (menubar) menubar._bOver = true;
	}

	/** @internal */
	_doMouseLeave(): void {
		var menubar = this._wgt.getMenubar();
		if (menubar) menubar._bOver = false;
	}

	/** Shows the content popup at the position of {@link getPosition}. */
	onShow(): void {
		var wgt = this._wgt,
			pp = this._pp;
		if (!pp) return;

		pp.style.display = 'block';

		jq(pp).zk.makeVParent();
		zWatch.fireDown('onVParent', this);

		zk(pp).position(wgt.$n_(), this.getPosition());
		this.syncShadow();
		}

	/** Hides the content popup. */
	onHide(): void {
		var pp = this._pp;
		if (!pp || !zk(pp).isVisible()) return;

		pp.style.display = 'none';
		jq(pp).zk.undoVParent();
		zWatch.fireDown('onVParent', this);

		this.hideShadow();
	}

	/**
	 * Hides the content popup unless the origin of the watch is inside the menu.
	 * @param ctl - the watch controller
	 */
	onFloatUp(ctl: zk.ZWatchController): void {
		if (!zUtl.isAncestor(this._wgt, ctl.origin))
			this.onHide();
	}

	/** Creates the shadow of the content popup if required, and synchronizes it. */
	syncShadow(): void {
		if (!this._shadow)
			this._shadow = new zk.eff.Shadow(this._wgt.$n_('cnt-pp'), {stackup: zk.useStackup as boolean});
		this._shadow.sync();
	}

	/** Hides the shadow of the content popup. */
	hideShadow(): void {
		if (this._shadow)
			this._shadow.hide();
	}

	/** Destroys the handler by re-rendering the menu without it. */
	destroy(): void {
		this._wgt.rerender();
	}

	/**
	 * Returns the position of the content popup against the menu.
	 * @returns `end_before` for a vertical menu; `after_start` otherwise.
	 */
	getPosition(): 'end_before' | 'after_start' {
		var wgt = this._wgt;
		return wgt.isVertical_() ? 'end_before' : 'after_start';
	}
}