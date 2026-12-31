/* Toolbar.ts

	Purpose:

	Description:

	History:
		Sat Dec 24 12:58:43	 2008, Created by Flyworld

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/

/**
 * The interface {@link zul.wgt.ToolbarChild} deduced from `za11y/zul/wgt-a11y.ts`.
 * Children of {@link zul.wgt.Toolbar} are mainly {@link zul.wgt.Toolbarbutton}, but
 * {@link zul.wgt.Button} and {@link zul.wgt.Space} are also possible.
 */
export interface ToolbarChild extends zul.Widget {
	previousSibling?: ToolbarChild;
	nextSibling?: ToolbarChild;
	/** @internal */
	_disabled?: boolean;
}
/**
 * A toolbar.
 *
 * Mold:
 * - `default`
 * - `panel`: this mold is used for {@link zul.wnd.Panel} component as its
 *   foot toolbar.
 * @defaultValue {@link getZclass}: z-toolbar
 */
@zk.WrapClass('zul.wgt.Toolbar')
export class Toolbar extends zul.Widget {
	override firstChild?: ToolbarChild;
	override lastChild?: ToolbarChild;
	/** @internal */
	_orient = 'horizontal';
	/** @internal */
	_align = 'start';
	/** @internal */
	_overflowPopupIconSclass = 'z-icon-ellipsis-h';
	/** @internal */
	_overflowPopup?: boolean;
	/** @internal */
	_open?: boolean;
	/** @internal */
	_checkedChildrenWidth?: number;

	/**
	 * Returns the alignment of any children added to this toolbar. Valid values
	 * are "start", "end" and "center".
	 * @returns the alignment
	 * @defaultValue `"start"`.
	 */
	getAlign(): string {
		return this._align;
	}

	/**
	 * Sets the alignment of any children added to this toolbar. Valid values
	 * are "start", "end" and "center". The toolbar is rerendered.
	 * @param align - the alignment; the server treats `null` as "start", this widget
	 * keeps it as is
	 * @param opts - set `force` to `true` to rerender even if the value is unchanged
	 * @returns this widget
	 * @see getAlign
	 */
	setAlign(align: string, opts?: Record<string, boolean>): this {
		const o = this._align;
		this._align = align;

		if (o !== align || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns the orientation of the toolbar.
	 * @returns the orient, either `"horizontal"` or `"vertical"`
	 * @defaultValue `"horizontal"`.
	 */
	getOrient(): string {
		return this._orient;
	}

	/**
	 * Sets the orientation of the toolbar. The toolbar is rerendered.
	 * @param orient - either `"horizontal"` or `"vertical"`
	 * @param opts - set `force` to `true` to rerender even if the value is unchanged
	 * @returns this widget
	 * @see getOrient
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
	 * Returns whether toolbar has a button that shows a popup
	 * which contains those content weren't able to fit in the toolbar.
	 * If overflowPopup is false, toolbar will display multiple rows when content is
	 * wider than toolbar.
	 * @returns whether the toolbar has the overflow popup
	 * @defaultValue `false`.
	 * @since 8.6.0
	 */
	isOverflowPopup(): boolean {
		return !!this._overflowPopup;
	}

	/**
	 * Set whether toolbar has a button that shows a popup
	 * which contains those content weren't able to fit in the toolbar.
	 * If overflowPopup is false, toolbar will display multiple rows when content is
	 * wider than toolbar. The toolbar is rerendered.
	 * @param overflowPopup - whether toolbar has a button that shows a popup
	 * @param opts - set `force` to `true` to rerender even if the value is unchanged
	 * @returns this widget
	 * @see isOverflowPopup
	 * @since 8.6.0
	 */
	setOverflowPopup(overflowPopup: boolean, opts?: Record<string, boolean>): this {
		const o = this._overflowPopup;
		this._overflowPopup = overflowPopup;

		if (o !== overflowPopup || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns the overflow sclass name of overflow popup icon of this toolbar.
	 * @returns the style class of the icon
	 * @defaultValue `"z-icon-ellipsis-h"`.
	 * @since 9.6.0
	 */
	getOverflowPopupIconSclass(): string {
		return this._overflowPopupIconSclass;
	}

	/**
	 * Sets the overflow sclass name of overflow popup icon of this toolbar.
	 * When overflowPopup is true, toolbar has a button that shows a popup
	 * users can customize the overflow popup icon.
	 * @param overflowPopupIconSclass - the overflow sclass name of overflow popup icon
	 * of this toolbar
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getOverflowPopupIconSclass
	 * @since 9.6.0
	 */
	setOverflowPopupIconSclass(overflowPopupIconSclass: string, opts?: Record<string, boolean>): this {
		const o = this._overflowPopupIconSclass;
		this._overflowPopupIconSclass = overflowPopupIconSclass;

		if (o !== overflowPopupIconSclass || opts?.force) {
			const icon = this.$n('overflowpopup-button');
			if (this.desktop && icon)
				icon.className = this._getOverflowPopupBtnClass();
		}

		return this;
	}

	/**
	 * Listens to the overflow button if {@link isOverflowPopup}.
	 * @protected
	 */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		if (this.isOverflowPopup()) {
			zWatch.listen({ onFloatUp: this, onCommandReady: this, onSize: this, _onFontsLoaded: this });
			this.domListen_(this.$n_('overflowpopup-button'), 'onClick', '_openPopup');
		}
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		const popup = this.$n('pp');
		if (popup) {
			this.domUnlisten_(this.$n_('overflowpopup-button'), 'onClick', '_openPopup');
			zWatch.unlisten({ onFloatUp: this, onCommandReady: this, onSize: this, _onFontsLoaded: this });
		}
		super.unbind_(skipper, after, keepRod);
	}

	/** @internal */
	_getOverflowPopupBtnClass(): string {
		return this.$s('overflowpopup-button') + ' ' + this.getOverflowPopupIconSclass() + ' z-icon-fw';
	}

	/** @internal */
	_openPopup(evt?: zk.Event): void {
		if (this._open)
			return;

		this._open = true;
		const popup = this.$n_('pp');
		this.setFloating_(true, { node: popup });
		zWatch.fire('onFloatUp', this);
		const topZIndex = this.setTopmost();
		popup.style.zIndex = String(topZIndex > 0 ? topZIndex : 1);
		this._reparentPopup(() => {
			jq(popup).removeClass(this.$s('popup-close')).addClass(this.$s('popup-open')).zk.makeVParent();
		});
		this._syncPopupPosition();
	}

	/** @internal */
	_syncPopupPosition(): void {
		zk(this.$n('pp')).position(this.$n_(), 'after_end');
	}

	/**
	 * Closes the overflow popup when the user clicks outside the toolbar; it is called
	 * by the `onFloatUp` watch.
	 * @param ctl - the controller of the watch
	 */
	onFloatUp(ctl: zk.ZWatchController): void {
		if (!zUtl.isAncestor(this, ctl.origin))
			this._closePopup();
	}

	/** @internal */
	_closePopup(): void {
		if (!this._open)
			return;

		this._open = false;
		const jqPopup = jq(this.$n_('pp'));
		this._reparentPopup(() => {
			jqPopup.removeClass(this.$s('popup-open')).addClass(this.$s('popup-close')).zk.undoVParent();
		});
		this.setFloating_(false);
	}

	/**
	 * Moves the children that do not fit into the overflow popup, if
	 * {@link isOverflowPopup}; it is called by the `onCommandReady` watch.
	 */
	onCommandReady(): void {
		if (this.desktop && this.isOverflowPopup())
			this._adjustContent();
	}

	/**
	 * Moves the children that do not fit into the overflow popup (and back), if
	 * {@link isOverflowPopup}; it is called when the size changes.
	 */
	override onSize(): void {
		super.onSize();
		this._refit();
	}

	/** @internal */
	_onFontsLoaded(): void {
		// ZK-6424: refitting is not idempotent, so a font that does not resize the children must not refit
		if (this.desktop && this.isOverflowPopup() && this._childrenWidth() != this._checkedChildrenWidth)
			this._refit();
	}

	/** @internal */
	_childrenWidth(): number {
		let width = 0;
		jq([this.$n_('cave'), this.$n_('pp')]).children().each(function () {
			width += jq(this).outerWidth(true)!;
		});
		return width;
	}

	/** @internal */
	_reparentPopup(reparent: () => void): void {
		// ZK-6424: moving the popup can restyle its children; a change not yet refitted stays unrecorded
		const checked = this._childrenWidth() == this._checkedChildrenWidth;
		reparent();
		if (checked)
			this._checkedChildrenWidth = this._childrenWidth();
	}

	/** @internal */
	_refit(): void {
		if (this.desktop && this.isOverflowPopup()) {
			this._adjustContent();
			if (this._open)
				this._syncPopupPosition();
		}
	}

	/** @internal */
	_adjustContent(): void {
		if (zUtl.isImageLoading()) {
			setTimeout(this.proxy(this._adjustContent), 20);
			return;
		}

		const jqToolbar = jq(this),
			contentWidth = jqToolbar.width()! - jq(this.$n_('overflowpopup-button')).width()!,
			popup = this.$n_('pp'),
			cave = this.$n_('cave'),
			oldToolbarChildren = jq(cave).children().toArray(),
			oldPopupChildren = jq(popup).children().toArray(),
			children = oldToolbarChildren.concat(oldPopupChildren),
			childrenAmount = children.length;
		let tempChildrenWidth = 0,
			newPopupChildrenAmount = 0;

		// Calculate width to decide how many children should be displayed on popup.
		for (let i = 0; i < childrenAmount; i++) {
			tempChildrenWidth += jq(children[i]).outerWidth(true)!;
			if (tempChildrenWidth >= contentWidth) {
				newPopupChildrenAmount = childrenAmount - i;
				break;
			}
		}

		const popupChildrenDiff = newPopupChildrenAmount - oldPopupChildren.length;
		if (!popupChildrenDiff) {
			this._checkedChildrenWidth = this._childrenWidth();
			return;
		}

		const overflowpopupOn = this.$s('overflowpopup-on'),
			overflowpopupOff = this.$s('overflowpopup-off');
		if (newPopupChildrenAmount) {
			jqToolbar.removeClass(overflowpopupOff).addClass(overflowpopupOn);
			if (popupChildrenDiff > 0) {
				for (let i = 0; i < popupChildrenDiff; i++)
					popup.insertBefore(oldToolbarChildren.pop()!, popup.children[0]);
			} else {
				for (let i = 0; i < -popupChildrenDiff; i++)
					cave.appendChild(oldPopupChildren.shift()!);
			}
		} else {
			jqToolbar.removeClass(overflowpopupOn).addClass(overflowpopupOff);
			if (this._open)
				this._closePopup();
			while (oldPopupChildren.length)
				cave.appendChild(oldPopupChildren.shift()!);
		}
		// after the moves: a child's margin depends on where it sits
		this._checkedChildrenWidth = this._childrenWidth();
	}

	/**
	 * Adds the style classes of the `panel` mold, the vertical orientation, the tabs
	 * parent and the overflow popup.
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		let /*safe*/ sc = super.domClass_(no);
		if (!no?.zclass) {
			const tabs = this.parent && zk.isLoaded('zul.tab') && this.parent instanceof zul.tab.Tabbox ? this.$s('tabs') : '';

			if (tabs)
				sc += ' ' + tabs;
			if (this.inPanelMold())
				sc += ' ' + this.$s('panel');
			if ('vertical' == this.getOrient())
				sc += ' ' + this.$s('vertical');
			if (this.isOverflowPopup())
				sc += ' ' + this.$s('overflowpopup') + ' ' + this.$s('overflowpopup-off');
		}
		return sc;
	}

	// Bug ZK-1706 issue: we have to expand the width of the content div when
	// align="left", others won't support
	override setFlexSizeW_(flexSizeW: HTMLElement, zkn: zk.JQZK, width: number, isFlexMin?: boolean): void {
		super.setFlexSizeW_(flexSizeW, zkn, width, isFlexMin);
		if (!isFlexMin && this.getAlign() == 'start') {
			const cave = this.$n('cave');
			if (cave)
				cave.style.width = jq.px0(zk(this.$n()).contentWidth());
		}
	}

	/**
	 * Returns whether it is in the `panel` mold.
	 * @returns whether is in panel mold or not
	 */
	inPanelMold(): boolean {
		return this._mold == 'panel';
	}

	/**
	 * Appends a child; a child appended while the overflow popup is in use goes into
	 * the popup. This override always returns `false`.
	 * @param child - the child to append
	 * @param ignoreDom - whether to skip the DOM update
	 * @returns the value of this override (`false`), not the base class's result
	 */
	override appendChild(child: zk.Widget, ignoreDom?: boolean): boolean {
		super.appendChild(child, ignoreDom);
		const popup = this.$n('pp');
		if (popup && popup.children.length > 0)
			popup.appendChild(child.$n_());
		return false;
	}

	/**
	 * Removes a child; the overflow popup is closed if the child is the last one in
	 * it. This override always returns `false`.
	 * @param child - the child to remove
	 * @param ignoreDom - whether to skip the DOM update
	 * @returns the value of this override (`false`), not the base class's result
	 */
	override removeChild(child: zk.Widget, ignoreDom?: boolean): boolean {
		const popupNode = this.$n('pp'),
			childNode = child.$n();
		if (popupNode && childNode) {
			const childOnPopup = childNode.parentNode == popupNode;
			if (childOnPopup && popupNode.children.length == 1) {
				jq(this.$n_()).removeClass(this.$s('overflowpopup-on')).addClass(this.$s('overflowpopup-off'));
				this._closePopup(); // should close popup if overflowpopup turns off
			}
		}
		super.removeChild(child, ignoreDom);
		return false;
	}

	/**
	 * Rerenders the toolbar in the `panel` mold.
	 * @protected
	 */
	override onChildAdded_(child: zk.Widget): void {
		super.onChildAdded_(child);
		if (this.inPanelMold())
			this.rerender();
	}

	override onChildRemoved_(child: zk.Widget): void {
		super.onChildRemoved_(child);
		if (!this.childReplacing_ && this.inPanelMold())
			this.rerender();
	}
}