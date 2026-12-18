/* Tabbox.ts

{{IS_NOTE
	Purpose:

	Description:

	History:
		Fri Jan 23 10:32:34 TST 2009, Created by Flyworld
}}IS_NOTE

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
/** The tabbox related widgets, such as tabbox and tabpanel.
 */

// TabboxSkipper is only used in this file. No need to export TabboxSkipper.
class TabboxSkipper extends zk.Skipper {
	skipper?: zk.Skipper;
	constructor(skipper?: zk.Skipper) {
		super();
		this.skipper = skipper;
	}
	override skipped(wgt: Tabbox, child: zk.Widget): boolean {
		return (wgt.toolbar === child && wgt.getMold() !== 'default') || !!this.skipper?.skipped(wgt, child);
	}
}

/**
 * A tabbox: a set of {@link Tab}s ({@link Tabs}) and the {@link Tabpanel}s
 * ({@link Tabpanels}) they show. The n-th tab is linked to the n-th tab panel.
 *
 * Events: `onSelect` is sent when the user selects a tab; the tabbox receives the
 * `onSelect` events of its tabs.
 *
 * Molds:
 * - `default`: the tabs are placed on one side of the panels ({@link setOrient}).
 * - `accordion` (and `accordion-lite`): each tab is placed above its panel, like
 *   an accordion. Only the horizontal orient is supported.
 *
 * A {@link zul.wgt.Toolbar} only works in the horizontal default mold and
 * the {@link isTabscroll} to be true.
 *
 * The default {@link getZclass} is `z-tabbox`.
 */
@zk.WrapClass('zul.tab.Tabbox')
export class Tabbox extends zul.Widget {
	/** @internal */
	_orient = 'top';
	/** @internal */
	_tabscroll = true;
	/** @internal */
	_maximalHeight = false;

	/* ZK-1441
	 * Reference: doClick_() in Tab.js, _sel() in Tabpanel.js
	 */
	/** @internal */
	_animating?: boolean = false;
	/** @internal */
	_nativebar = true;
	/** @internal */
	_panelSpacing?: string;
	/** The tabs of this tabbox, or `undefined` if there is none. */
	tabs?: zul.tab.Tabs;
	/** The tab panels of this tabbox, or `undefined` if there is none. */
	tabpanels?: zul.tab.Tabpanels;
	/** The auxiliary toolbar of this tabbox, or `undefined` if there is none. */
	toolbar?: zul.wgt.Toolbar;
	/** @internal */
	_selTab?: zul.tab.Tab;
	/** @internal */
	_scrolling?: boolean;
	/** @internal */
	_toolbarWidth?: number;
	/** @internal */
	_shallSize?: boolean;

	/**
	 * Returns whether the tab scrolling is enabled: when the tabs do not fit in the
	 * tab bar, scroll buttons are shown.
	 * @returns whether the tab scrolling is enabled
	 * @defaultValue `true`
	 */
	isTabscroll(): boolean {
		return this._tabscroll;
	}

	/**
	 * Sets whether to enable the tab scrolling. The tabbox is redrawn if it changed.
	 * @param tabscroll - whether to enable the tab scrolling
	 * @param opts - set `force` to `true` to redraw even if the value is unchanged
	 * @returns this widget
	 * @see isTabscroll
	 */
	setTabscroll(tabscroll: boolean, opts?: Record<string, boolean>): this {
		const o = this._tabscroll;
		this._tabscroll = tabscroll;

		if (o !== tabscroll || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns the side of the panels where the tabs are placed: `"top"`, `"bottom"`,
	 * `"left"` or `"right"`.
	 *
	 * Note: only the default mold supports it (not supported if accordion).
	 * @returns the orient
	 * @defaultValue `"top"`
	 */
	getOrient(): string {
		return this._orient;
	}

	/**
	 * Sets the side of the panels where the tabs are placed. The tabbox is redrawn if
	 * it changed. Unlike the server, the client does not validate it.
	 *
	 * Since 7.0.0, `"horizontal"` is stored as `"top"` and `"vertical"` as `"left"`.
	 * @param orient - `"top"`, `"left"`, `"bottom"` or `"right"` (`"horizontal"`
	 * and `"vertical"` are also accepted)
	 * @param opts - set `force` to `true` to redraw even if the value is unchanged
	 * @returns this widget
	 * @see getOrient
	 * @since 7.0.0
	 */
	setOrient(orient: string, opts?: Record<string, boolean>): this {
		const o = this._orient;
		this._orient = orient;

		if (o !== orient || opts?.force) {
			if (orient == 'horizontal')
				this._orient = 'top';
			else if (orient == 'vertical')
				this._orient = 'left';
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns whether every tab panel gets the height of the tallest one when the
	 * tabbox is first shown, so the tabbox keeps its height when the selection
	 * changes.
	 * @returns whether every tab panel gets the height of the tallest one
	 * @defaultValue `false`
	 * @since 7.0.0
	 */
	isMaximalHeight(): boolean {
		return this._maximalHeight;
	}

	/**
	 * Sets whether every tab panel gets the height of the tallest one. The tabbox is
	 * redrawn if it changed.
	 *
	 * The Client ROD feature will be disabled if it is set to `true`.
	 * @param maximalHeight - whether every tab panel gets the height of the tallest one
	 * @param opts - set `force` to `true` to redraw even if the value is unchanged
	 * @returns this widget
	 * @see isMaximalHeight
	 * @since 7.0.0
	 */
	setMaximalHeight(maximalHeight: boolean, opts?: Record<string, boolean>): this {
		const o = this._maximalHeight;
		this._maximalHeight = maximalHeight;

		if (o !== maximalHeight || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns the spacing between {@link Tabpanel}s. The molds of this release do
	 * not use it.
	 * @returns the spacing, or `undefined` if there is none
	 * @defaultValue `undefined` (the server's `null`; no spacing)
	 */
	getPanelSpacing(): string | undefined {
		return this._panelSpacing;
	}

	/**
	 * Sets the spacing between {@link Tabpanel}s. The tabbox is redrawn if it
	 * changed.
	 * @param panelSpacing - the spacing
	 * @param opts - set `force` to `true` to redraw even if the value is unchanged
	 * @returns this widget
	 * @see getPanelSpacing
	 */
	setPanelSpacing(panelSpacing: string, opts?: Record<string, boolean>): this {
		const o = this._panelSpacing;
		this._panelSpacing = panelSpacing;

		if (o !== panelSpacing || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns the tabs that this tabbox owns.
	 * @returns the tabs, or `undefined` if there is none
	 */
	getTabs(): zul.tab.Tabs | undefined {
		return this.tabs;
	}

	/**
	 * Returns the tabpanels that this tabbox owns.
	 * @returns the tabpanels, or `undefined` if there is none
	 */
	getTabpanels(): zul.tab.Tabpanels | undefined {
		return this.tabpanels;
	}

	/**
	 * Returns the auxiliary toolbar that this tabbox owns.
	 * @returns the toolbar, or `undefined` if there is none
	 */
	getToolbar(): zul.wgt.Toolbar | undefined {
		return this.toolbar;
	}

	/**
	 * Adds the style class of the orient (such as `z-tabbox-top`), or
	 * `z-tabbox-accordion` for an accordion mold.
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		let scHTML = super.domClass_(no);
		if (!no || !no.zclass) {
			var cls = this.inAccordionMold() ?
					this.$s('accordion') : this.$s(this.getOrient());
			scHTML += ' ' + /*safe*/ cls;
		}
		return scHTML;
	}

	/**
	 * Returns whether it is a horizontal tabbox: the orient is `"top"` or `"bottom"`
	 * (or the legacy `"horizontal"`).
	 * @returns `true` if it is a horizontal tabbox
	 */
	isHorizontal(): boolean {
		var orient = this.getOrient();
		return 'horizontal' == orient || 'top' == orient || 'bottom' == orient;
	}

	/**
	 * Returns whether it is the top orientation.
	 * @returns `true` if the orient is `"top"` (or the legacy `"horizontal"`)
	 */
	isTop(): boolean {
		var orient = this.getOrient();
		return 'horizontal' == orient || 'top' == orient;
	}

	/**
	 * Returns whether it is the bottom orientation.
	 * @returns `true` if the orient is `"bottom"`
	 */
	isBottom(): boolean {
		return 'bottom' == this.getOrient();
	}

	/**
	 * Returns whether it is a vertical tabbox: the orient is `"left"` or `"right"`
	 * (or the legacy `"vertical"`).
	 * @returns `true` if it is a vertical tabbox
	 */
	isVertical(): boolean {
		var orient = this.getOrient();
		return 'vertical' == orient || 'left' == orient || 'right' == orient;
	}

	/**
	 * Returns whether it is the right orientation.
	 * @returns `true` if the orient is `"right"`
	 */
	isRight(): boolean {
		return 'right' == this.getOrient();
	}

	/**
	 * Returns whether it is the left orientation.
	 * @returns `true` if the orient is `"left"` (or the legacy `"vertical"`)
	 */
	isLeft(): boolean {
		var orient = this.getOrient();
		return 'vertical' == orient || 'left' == orient;
	}

	/**
	 * Returns whether it is in an accordion mold (`accordion` or `accordion-lite`).
	 * @returns `true` if the mold contains `accordion`
	 */
	inAccordionMold(): boolean {
		return this.getMold().includes('accordion');
	}

	/**
	 * Returns the index of the selected tab.
	 * @returns the index of the selected tab, or -1 if none
	 * @see setSelectedIndex
	 */
	getSelectedIndex(): number {
		return this._selTab ? this._selTab.getIndex() : -1;
	}

	/**
	 * Selects the tab at the given index, as {@link setSelectedTab} does. It does
	 * nothing if the tabbox has no tabs. The index is not validated.
	 * @param selectedIndex - the index of the tab
	 * @returns this widget
	 * @see getSelectedIndex
	 */
	setSelectedIndex(selectedIndex: number): this {
		if (this.tabs)
			this.setSelectedTab(this.tabs.getChildAt<zul.tab.Tab>(selectedIndex));
		return this;
	}

	/**
	 * Returns the tab panel of the selected tab.
	 * @returns the tab panel, or `undefined` if no tab is selected
	 */
	getSelectedPanel(): zul.tab.Tabpanel | undefined {
		return this._selTab ? this._selTab.getLinkedPanel() : undefined;
	}

	/**
	 * Selects the tab linked to the given tab panel, as {@link setSelectedTab} does.
	 * It does nothing if the panel does not belong to this tabbox or has no linked
	 * tab.
	 * @param selectedPanel - the tab panel
	 * @returns this widget
	 * @see getSelectedPanel
	 */
	setSelectedPanel(selectedPanel: zul.tab.Tabpanel | undefined): this {
		if (selectedPanel && selectedPanel.getTabbox() != this)
			return this;
		var tab = selectedPanel?.getLinkedTab();
		if (tab)
			this.setSelectedTab(tab);
		return this;
	}

	/**
	 * Returns the selected tab.
	 * @returns the selected tab, or `undefined` if no tab is selected
	 * @see setSelectedTab
	 */
	getSelectedTab(): zul.tab.Tab | undefined {
		return this._selTab;
	}

	/**
	 * Selects the given tab and deselects the previously selected one. The `onSelect`
	 * event is fired unless `fromServer` is `true` (it reaches the server only if
	 * listened, and only when bound and not animating). An out-of-range or
	 * `undefined` tab clears the selection without deselecting the old tab.
	 * @param selectedTab - the tab
	 * @param fromServer - `true` if the call comes from the server, so that no
	 * `onSelect` event is sent back
	 * @returns this widget
	 * @see getSelectedTab
	 */
	setSelectedTab(selectedTab: zul.tab.Tab | undefined, fromServer?: boolean): this {
		if (this._selTab != selectedTab) {
			this._setSel(selectedTab, !fromServer);
			this._selTab = selectedTab;
		}
		return this;
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, new TabboxSkipper(skipper), after); // F61-ZK-970.zul

		// used in Tabs.js
		this._scrolling = false;
		var toolbar = this.getToolbar();

		if (this.inAccordionMold())
			zWatch.listen({onResponse: this});
		else if (toolbar && this.getTabs()) {
			zWatch.listen({onResponse: this});
			this._toolbarWidth = jq(toolbar.$n_()).width();
		}

		for (var key = ['right', 'left', 'down', 'up'], le = key.length; le--;) {
			const btn = this.$n(key[le]);
			if (btn)
				this.domListen_(btn, 'onClick', '_doClick', key[le]);
		}
		this._fixMaxHeight();

		zk.afterMount(() => {
			const tabs = this.tabs,
				seltab = this._selTab;
			if (seltab && tabs) {
				if (this.isVertical())
					tabs._scrollcheck('vsel', seltab);
				else if (!this.inAccordionMold())
					tabs._scrollcheck('sel', seltab);
			}
		});
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		zWatch.unlisten({onResponse: this});
		for (var key = ['right', 'left', 'down', 'up'], le = key.length; le--;) {
			const btn = this.$n(key[le]);
			if (btn)
				this.domUnlisten_(btn, 'onClick', '_doClick', key[le]);
		}
		this._toolbarWidth = undefined;
		super.unbind_(skipper, after, keepRod);
	}

	/** @internal */
	_doClick(evt: zk.Event, direction: string): void {
		if (!this.tabs || !this.tabs.nChildren) return;

		var cave = this.tabs.$n_('cave'),
			allTab = jq(cave).children(),
			move = 0,
			head = this.tabs.$n_(),
			isVert = this.isVertical(),
			scrollLength = isVert ? this.tabs._tabsScrollTop : this.tabs._tabsScrollLeft,
			offsetLength = isVert ? head.offsetHeight : head.offsetWidth,
			plus = scrollLength + offsetLength;
		//Scroll to next right tab
		switch (direction) {
		case 'right':
			for (var i = 0, count = allTab.length; i < count; i++) {
				if (allTab[i].offsetLeft + allTab[i].offsetWidth > plus) {
					move = allTab[i].offsetLeft + allTab[i].offsetWidth - scrollLength - offsetLength;
					if (!move || isNaN(move))
						return;
					this.tabs._doScroll('right', move);
					return;
				}
			}
			break;
		case 'left':
			for (var i = 0, count = allTab.length; i < count; i++) {
				if (allTab[i].offsetLeft >= scrollLength) {
					var tabli = jq(allTab[i]).prev('li')[0];
					if (!tabli) return;
					move = scrollLength - tabli.offsetLeft;
					if (isNaN(move)) return;
					this.tabs._doScroll('left', move);
					return;
				}
			}
			move = scrollLength - allTab[allTab.length - 1].offsetLeft;
			if (isNaN(move)) return;
			this.tabs._doScroll('left', move);
			break;
		case 'up':
			for (var i = 0, count = allTab.length; i < count; i++) {
				if (allTab[i].offsetTop >= scrollLength) {
					var preli = jq(allTab[i]).prev('li')[0];
					if (!preli) return;
					move = scrollLength - preli.offsetTop;
					this.tabs._doScroll('up', move);
					return;
				}
			}
			var preli = allTab[allTab.length - 1];
			if (!preli) return;
			move = scrollLength - preli.offsetTop;
			this.tabs._doScroll('up', move);
			break;
		case 'down':
			for (var i = 0, count = allTab.length; i < count; i++) {
				if (allTab[i].offsetTop + allTab[i].offsetHeight > plus) {
					move = allTab[i].offsetTop + allTab[i].offsetHeight - scrollLength - offsetLength;
					if (!move || isNaN(move)) return;
					this.tabs._doScroll('down', move);
					return;
				}
			}
			break;
		}
	}

	/**
	 * Synchronizes the size immediately, by firing a size event.
	 * This method is called automatically if the widget is created
	 * at the server (i.e., {@link inServer} is true).
	 * You have to invoke this method only if you create this widget
	 * at client and add or remove children from this widget.
	 * @since 5.0.8
	 */
	syncSize(): void {
		this._shallSize = false;
		if (this.desktop)
			zUtl.fireSized(this, -1); //no beforeSize
	}

	/**
	 * Synchronizes the size after a response in an accordion mold if it is needed,
	 * or re-sizes the tabs if the width of the toolbar changed.
	 */
	onResponse(): void {
		if (this.inAccordionMold()) {
			if (this._shallSize)
				this.syncSize();
		} else if (this._toolbarWidth) { // accordion mold not support toolbar
			var toolbarWidth = jq(this.getToolbar()!.$n_()).width();
			if (toolbarWidth != this._toolbarWidth) {
				this._toolbarWidth = toolbarWidth;
				this.getTabs()!.onSize();
			}
		}
	}

	/** @internal */
	_syncSize(): void {
		if (this.desktop)
			this._shallSize = true;
	}

	/**
	 * Selects, in the new tabs, the tab at the index of the selected one of the old
	 * tabs.
	 * @param oldTabs - the tabs to be replaced
	 * @param newTabs - the new tabs
	 * @protected
	 */
	override beforeChildReplaced_(oldTabs: zul.tab.Tabs, newTabs: zul.tab.Tabs): void {
		// NOTE: At this point, `this.tabs === oldTabs`. Thus, `this.setSelectedIndex()` will set for `oldTabs` not `newTabs`.
		newTabs.getChildAt<zul.tab.Tab>(this.getSelectedIndex())!.setSelected(true);
	}
	/**
	 * Remembers the child as the toolbar, the tabs or the tab panels, and redraws
	 * the tabbox.
	 * @protected
	 */
	override onChildAdded_(child: zk.Widget): void {
		super.onChildAdded_(child);
		if (child instanceof zul.wgt.Toolbar)
			this.toolbar = child;
		else if (child instanceof zul.tab.Tabs)
			this.tabs = child;
		else if (child instanceof zul.tab.Tabpanels) {
			this.tabpanels = child;
		}
		this.rerender();
	}

	/**
	 * Forgets the removed toolbar, tabs or tab panels, and redraws the tabbox unless
	 * the child is being replaced.
	 * @protected
	 */
	override onChildRemoved_(child: zk.Widget): void {
		super.onChildRemoved_(child);
		if (child == this.toolbar)
			this.toolbar = undefined;
		else if (child == this.tabs)
			this.tabs = undefined;
		else if (child == this.tabpanels)
			this.tabpanels = undefined;
		if (!this.childReplacing_)
			this.rerender();
	}

	/**
	 * Sets the width, and fires a size event if bound.
	 * @param width - the width, such as `"100%"` or `"300px"`
	 * @returns this widget
	 */
	override setWidth(width?: string): this {
		super.setWidth(width);
		if (this.desktop)
			zUtl.fireSized(this, -1); //no beforeSize
		return this;
	}

	/**
	 * Sets the height, and fires a size event if bound.
	 * @param height - the height, such as `"100%"` or `"300px"`
	 * @returns this widget
	 */
	override setHeight(height?: string): this {
		super.setHeight(height);
		if (this.desktop)
			zUtl.fireSized(this, -1); //no beforeSize
		return this;
	}

	/** @internal */
	_fixMaxHeight(): void {
		if (this._maximalHeight) {
			var max = 0,
				pnls = this.getTabpanels()!,
				fc = pnls.firstChild;

			for (var c = fc; c; c = c.nextSibling) {
				var panel = c ? c.getCaveNode() : undefined;
				if (!panel)
					return;
				else {
					var hgh = jq(panel).outerHeight()!;
					if (hgh > max)
						max = hgh;
				}
			}

			for (var c = fc; c; c = c.nextSibling) {
				var panel = c.getCaveNode();
				if (panel)
					panel.style.height = jq.px0(max);
			}
		}
	}

	/** @internal */
	_setSel(newtab: zul.tab.Tab | undefined, notify: boolean): void {
		if (newtab) {
			var oldtab = this._selTab;
			if (oldtab != newtab) {
				if (oldtab && this.inAccordionMold()) {
					var p = newtab.getLinkedPanel();
					if (p) p._changeSel(oldtab.getLinkedPanel());
				}
				if (oldtab && oldtab != newtab)
					oldtab._sel(false, false);
				newtab._sel(true, notify);
			}
		}
	}
}