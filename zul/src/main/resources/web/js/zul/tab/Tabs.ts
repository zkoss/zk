/* Tabs.ts

{{IS_NOTE
	Purpose:

	Description:

	History:
		Fri Jan 23 10:32:43 TST 2009, Created by Flyworld
}}IS_NOTE

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
/**
 * The container of the tabs ({@link Tab}) of a {@link Tabbox}. Its parent must be a
 * {@link Tabbox}, and its children must be {@link Tab}. It also scrolls the tabs
 * when they do not fit in the tab bar ({@link Tabbox.isTabscroll}).
 *
 * The default {@link getZclass} is `z-tabs`.
 */
@zk.WrapClass('zul.tab.Tabs')
export class Tabs extends zul.Widget {
	override parent!: zul.tab.Tabbox | undefined;

	/** @internal */
	_tabsScrollLeft = 0;
	/** @internal */
	_tabsScrollTop = 0;
	/** @internal */
	_shallCheck?: boolean;
	/** @internal */
	_doingScroll?: Record<string, number>;
	/** @internal */
	_pendingScrollcheck?: string;
	/** @internal */
	_checkedTabsSize?: number;
	/** @internal */
	_checkedToolbarWidth?: number;

	/**
	 * Returns the tabbox that owns this component, i.e., its parent.
	 * @returns the tabbox, or `undefined` if there is no parent
	 */
	getTabbox(): zul.tab.Tabbox | undefined {
		return this.parent;
	}

	/**
	 * Returns the width. If no width is set and the tabbox is vertical,
	 * it returns `"50px"`.
	 * @returns the width, or `undefined` if none
	 */
	override getWidth(): string | undefined {
		var wd = this._width;
		if (!wd) {
			if (this.getTabbox()?.isVertical())
				return '50px';
		}
		return wd;
	}

	/**
	 * Fixes the size of the tabs, and checks again whether the tabs need scrolling.
	 */
	override onSize(): void {
		this._fixSize();

		// Bug Z35-tabbox-004.zul, we need to check again.
		this._scrollcheck('init');
	}

	/** @internal */
	_onFontsLoaded(): void {
		const vertical = this.getTabbox()!.isVertical();
		// ZK-6216: a font that resizes neither the tabs nor the toolbar must not move a strip the user has scrolled
		if (this._tabsSize(vertical) == this._checkedTabsSize
				&& (vertical || this._toolbarWidth() == this._checkedToolbarWidth))
			return;
		this._fixSize();

		// 'sel', not 'init', also scrolls when the strip starts to overflow;
		// _doScroll drops a scroll while another one is running
		const way = vertical ? 'vsel' : 'sel';
		if (this._doingScroll && Object.keys(this._doingScroll).length)
			this._pendingScrollcheck = way;
		else
			this._scrollcheck(way);
	}

	/** @internal */
	_fixSize(): void {
		this._fixWidth(true); //ZK-2810: set height to tabbox when onSize (maybe setHeight or setWidth)

		// ZK-5429, ZK-5433: reset the cache when onSize
		const tabs = this.$n_();
		this._tabsScrollLeft = tabs.scrollLeft;
		this._tabsScrollTop = tabs.scrollTop;
	}

	/** @internal */
	_tabsSize(vertical: boolean): number {
		let size = 0;
		jq(this.$n('cave')).children().each(function () {
			size += vertical ? this.offsetHeight : this.offsetWidth;
		});
		return size;
	}

	/** @internal */
	_toolbarWidth(): number {
		const toolbar = this.getTabbox()!.toolbar;
		return toolbar && toolbar.desktop ? toolbar.$n_().offsetWidth : 0;
	}

	/**
	 * Clears the fixed width of the tabs before they are resized, if the tabbox is
	 * a horizontal one that is sized by its content or a percentage.
	 */
	beforeSize(): void {
		var tabbox = this.getTabbox()!,
			width = tabbox.getWidth(),
			style = this.$n_().style;
		if ((!width || width.endsWith('%') || width == 'auto') && !tabbox.inAccordionMold() && !tabbox.isVertical()) {
			this.$n_('cave').style.width = '';
			if (style.width) {
				style.width = '';
				if (!tabbox.isTabscroll())
					tabbox.$n_().style.width = '';
			}
		}
	}

	/**
	 * Inserts the HTML of the tab after the previous tab, or before the given tab,
	 * or at the start of the tab bar if there is no tab yet.
	 * @protected
	 */
	override insertChildHTML_(child: zk.Widget, before?: zk.Widget, desktop?: zk.Desktop): void {
		var last = child.previousSibling,
			outHTML;
		if (before)
			jq(before).before(outHTML = child.redrawHTML_());
		else if (last)
			jq(last).after(outHTML = child.redrawHTML_());
		else {
			var edge = this.$n('edge');
			if (edge)
				jq(edge).before(outHTML = child.redrawHTML_());
			else
				jq(this.getCaveNode()).append(outHTML = child.redrawHTML_());
		}
		// ZK-5009, if out is empty, ignore for bind()
		if (outHTML) {
			child.bind(desktop);
		}
	}

	/**
	 * Sets the vertical flex. Tabs supports only `"min"`: any other value cancels
	 * the flex.
	 * @param vflex - `"min"`, or anything else to cancel the flex
	 * @returns this widget
	 */
	//bug #3014664
	override setVflex(vflex: boolean | string | undefined): this {
		if (vflex != 'min') vflex = false;
		return super.setVflex(vflex);
	}

	/**
	 * Sets the horizontal flex. Tabs supports only `"min"`: any other value cancels
	 * the flex.
	 * @param hflex - `"min"`, or anything else to cancel the flex
	 * @returns this widget
	 */
	//bug #3014664
	override setHflex(hflex: boolean | string | undefined): this {
		if (hflex != 'min') hflex = false;
		return super.setHflex(hflex);
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		zWatch.listen({onSize: this, onResponse: this, beforeSize: this, _onFontsLoaded: this});
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		zWatch.unlisten({onSize: this, onResponse: this, beforeSize: this, _onFontsLoaded: this});
		this._pendingScrollcheck = undefined;
		super.unbind_(skipper, after, keepRod);
	}

	/** @internal */
	_scrollcheck(way: string, tb?: zul.tab.Tab): void {
		this._shallCheck = false;
		var tabbox = this.getTabbox()!;
		if (!this.desktop
			|| (tabbox && (!tabbox.isRealVisible() || !tabbox.isTabscroll())))
			return;

		var tabs = this.$n(),
			tbx = tabbox.$n();

		if (!tabs || !tbx)
			return;	// tabbox is delete , no need to check scroll

		if (tabbox.isVertical()) {
			var tabsOffsetHeight = tabs.offsetHeight,
				tabsScrollTop = tabs.scrollTop,
				childHeight = this._tabsSize(true);
			this._checkedTabsSize = childHeight;

			if (tabbox._scrolling) {
				var btnsize = this._getArrowSize();
				if (tabs.offsetHeight <= btnsize) return;

				var sel = tabbox.getSelectedTab(),
					node = tb ? tb.$n() : (sel ? sel.$n() : undefined),
					nodeOffsetTop = node ? node.offsetTop : 0,
					nodeOffsetHeight = node ? node.offsetHeight : 0;

				if (childHeight <= tabsOffsetHeight + btnsize) {
					tabbox._scrolling = false;
					this._showbutton(false);
					tabs.style.height = jq.px0(tbx.offsetHeight - 2);
					tabs.scrollTop = 0;
				}
				switch (way) {
				case 'end':
					var d = childHeight - tabsOffsetHeight - tabsScrollTop;
					this._doScroll(d >= 0 ? 'down' : 'up', d >= 0 ? d : Math.abs(d));
					break;
				case 'init':
				case 'vsel':
					if (nodeOffsetTop < tabsScrollTop) {
						this._doScroll('up', tabsScrollTop - nodeOffsetTop);
					} else if (nodeOffsetTop + nodeOffsetHeight > tabsScrollTop + tabsOffsetHeight) {
						this._doScroll('down', nodeOffsetTop + nodeOffsetHeight - tabsScrollTop - tabsOffsetHeight);
					}
					break;
				}
			} else { // not enough tab to scroll
				if (childHeight - tabsOffsetHeight > 0) {
					tabbox._scrolling = true;
					this._showbutton(true);
					var btnsize = this._getArrowSize(),
						temp = tbx.offsetHeight - btnsize;
					tabs.style.height = temp > 0 ? temp + 'px' : '';
					if (way == 'end') {
						var d = childHeight - tabsOffsetHeight - tabsScrollTop + 2;
						if (d >= 0)
							this._doScroll(this.uuid, d);
					}
				} else {
					this._showbutton(false);
				}
			}
		} else if (!tabbox.inAccordionMold()) {
			var sel = tabbox.getSelectedTab(),
				node = tb ? tb.$n() : (sel ? sel.$n() : undefined),
				nodeOffsetLeft = node ? node.offsetLeft : 0,
				nodeOffsetWidth = node ? node.offsetWidth : 0,
				tabsOffsetWidth = tabs.offsetWidth,
				tabsScrollLeft = this._tabsScrollLeft,
				childWidth = this._tabsSize(false),
				toolbarWidth = this._toolbarWidth();
			this._checkedTabsSize = childWidth;
			this._checkedToolbarWidth = toolbarWidth;

			if (tabbox._scrolling) {
				var btnsize = this._getArrowSize();
				tabbox.$n_('right').style.right = toolbarWidth + 'px';

				if (childWidth <= tabsOffsetWidth + btnsize) {
					tabbox._scrolling = false;
					this._showbutton(false);
					tabs.style.width = jq.px0(tbx.offsetWidth - toolbarWidth);
					this._fixTabsScrollLeft(0);
				}
				switch (way) {
				case 'end':
					var d = childWidth - tabsOffsetWidth - tabsScrollLeft;
					this._doScroll(d >= 0 ? 'right' : 'left', d >= 0 ? d : Math.abs(d));
					break;
				case 'init':
				case 'sel':
					if (nodeOffsetLeft == tabsScrollLeft)
						break;

					if (nodeOffsetLeft < tabsScrollLeft) {
						this._doScroll('left', tabsScrollLeft - nodeOffsetLeft);
					} else if (nodeOffsetLeft + nodeOffsetWidth > tabsScrollLeft + tabsOffsetWidth) {
						this._doScroll('right', nodeOffsetLeft + nodeOffsetWidth - tabsScrollLeft - tabsOffsetWidth);
					}
					break;
				}
			} else { // not enough tab to scroll
				if (childWidth - tabsOffsetWidth > 0) {
					tabbox._scrolling = true;
					this._showbutton(true);
					var btnsize = this._getArrowSize(),
						temp = tbx.offsetWidth - toolbarWidth - btnsize;//coz show button then getsize again
					tabs.style.width = temp > 0 ? temp + 'px' : '';
					tabbox.$n_('right').style.right = toolbarWidth + 'px';
					tabsOffsetWidth = tabs.offsetWidth;

					if (way == 'sel') {
						if (nodeOffsetLeft < tabsScrollLeft) {
							this._doScroll('left', tabsScrollLeft - nodeOffsetLeft);
						} else if (nodeOffsetLeft + nodeOffsetWidth > tabsScrollLeft + tabsOffsetWidth) {
							this._doScroll('right', nodeOffsetLeft + nodeOffsetWidth - tabsScrollLeft - tabsOffsetWidth);
						}
					}
				} else {
					this._showbutton(false);
				}
			}
		}
	}

	/** @internal */
	_doScroll(to: string, move: number): void {
		if (!this._doingScroll)
			this._doingScroll = {};
		if (move <= 0 || this._doingScroll[to])
			return;
		var step: number,
			self = this,
			tabs = this.$n();

		this._doingScroll[to] = move;
		//the tab bigger , the scroll speed faster
		step = move <= 60 ? 5 : (5 * (zk.parseInt(move / 60) + 1));
		var goscroll = function (tabs, to: string, step: number): void {
			switch (to) {
			case 'right':
				self._fixTabsScrollLeft(self._tabsScrollLeft + step);
				break;
			case 'left':
				self._fixTabsScrollLeft(self._tabsScrollLeft - step);
				break;
			case 'up':
				self._fixTabsScrollTop(self._tabsScrollTop - step);
				break;
			default:
				self._fixTabsScrollTop(self._tabsScrollTop + step);
			}
			var tabsScrollLeft = self._tabsScrollLeft,
				tabsScrollTop = self._tabsScrollTop;
			self._fixTabsScrollLeft(tabsScrollLeft <= 0 ? 0 : tabsScrollLeft);
			self._fixTabsScrollTop(tabsScrollTop <= 0 ? 0 : tabsScrollTop);
		},
		run = setInterval(function () {
			if (!move || !self.desktop) {
				delete self._doingScroll![to];
				clearInterval(run);
				const way = self._pendingScrollcheck;
				if (way && self.desktop && !Object.keys(self._doingScroll!).length) {
					self._pendingScrollcheck = undefined;
					self._scrollcheck(way);
				}
				return;
			} else {
				//high speed scroll, need break
				if (move < step)
					goscroll(tabs, to, move);
				else
					goscroll(tabs, to, step);
				move -= step;
				move = move < 0 ? 0 : move;
			}
		}, 10);
	}

	/** @internal */
	_getArrowSize(): number {
		var tabbox = this.getTabbox()!,
			isVer = tabbox.isVertical(),
			btnA = isVer ? tabbox.$n('up') : tabbox.$n('left'),
			btnB = isVer ? tabbox.$n('down') : tabbox.$n('right'),
			size = 0;
		if (btnA && btnB) {
			size = isVer ? btnA.offsetHeight + btnB.offsetHeight : btnA.offsetWidth + btnB.offsetWidth;
		}
		return size;
	}

	/** @internal */
	_showbutton(show: boolean): void {
		var tabbox = this.getTabbox()!;
		if (tabbox.isTabscroll()) {
			var cls = tabbox.$s('scroll');
			jq(tabbox).removeClass(cls);
			if (show) {
				// ZK-1959: the height of arrow should not change when the tabbox add tab
				if (!tabbox.isVertical() && !tabbox.inAccordionMold()) {
					var tb = tabbox.toolbar;
					tabbox.$n_('left').style.height = tabbox.$n_('right').style.height = '';
					if (tb)
						tb.$n_().style.height = '';
				}

				jq(tabbox).addClass(cls);
			}
		}
	}

	/** @internal */
	_fixWidth(toSel: boolean): void {
		var tabs = this.$n_(),
			tabbox = this.getTabbox()!,
			tbx = tabbox.$n_(),
			btnsize = tabbox._scrolling ? this._getArrowSize() : 0;
		this._fixHgh(toSel); //ZK-2810: don't set height to tabbox when deselect
		if (tabbox.isVertical()) {
			//LI in IE doesn't have width...
			if (tabs.style.width) {
				tabs._width = tabs.style.width;
			} else {
				//vertical tabs have default width 50px
				tabs.style.width = tabs._width ?? '50px';
			}
		} else if (!tabbox.inAccordionMold()) {
			if (tbx.offsetWidth < btnsize)
				return;
			if (tabbox.isTabscroll()) {
				var toolbar: zul.wgt.Toolbar | HTMLElement | undefined = tabbox.toolbar;
				if (toolbar)
					toolbar = toolbar.$n();
				if (!tbx.style.width) {
					tbx.style.width = '100%';
					if (tabbox._scrolling)
						tabs.style.width = jq.px0(zk(tbx).contentWidth() - (toolbar ? toolbar.offsetWidth : 0) - btnsize);
					else
						tabs.style.width = jq.px0(zk(tbx).contentWidth() - (toolbar ? toolbar.offsetWidth : 0));
				} else {
					if (tabbox._scrolling)
						tabs.style.width = jq.px0(zk(tbx).contentWidth() - (toolbar ? toolbar.offsetWidth : 0) - btnsize);
					else
						tabs.style.width = jq.px0(zk(tbx).contentWidth() - (toolbar ? toolbar.offsetWidth : 0));
				}
				if (toolbar && tabbox._scrolling)
					tabbox.$n_('right').style.right = toolbar.offsetWidth + 'px';

			} else {
				if (!tbx.style.width) {
					if (tbx.offsetWidth) {
						tbx.style.width = jq.px0(tbx.offsetWidth);
						tabs.style.width = jq.px0(zk(tbx).contentWidth() - zk(tabs).marginWidth());
					}
				} else {
					tabs.style.width = jq.px0(zk(tbx).contentWidth() - zk(tabs).marginWidth());
				}
			}
		}
	}

	/** @internal */
	_fixHgh(toSel: boolean): void {
		// ZK-5928: removed the early return guard added by ZK-3293.
		// When a vertical tabbox is in scrolling mode and the container is resized back,
		// skipping _fixHgh prevents tabs.style.height from being updated,
		// so _scrollcheck cannot detect that scrolling is no longer needed.
		// if (this.getTabbox()!._scrolling) return;
        
		var tabbox = this.getTabbox()!;
		//fix tabpanels's height if tabbox's height is specified
		//Ignore accordion since its height is controlled by each tabpanel
		if (tabbox.isVertical()) {
			const tabs = this.$n_(),
				tbx = tabbox.$n_(),
				u = tabbox.$n('up'),
				d = tabbox.$n('down'),
				cave = this.$n_('cave'),
				allTab = jq(cave).children();

			if (!tabbox.getHeight() && (!tabbox._vflex || tabbox._vflex == 'min')) { // B50-ZK-473: vflex 1
				if (!toSel) { //ZK-2810: clear height of tabbox when deselect
					jq(tbx).css('height', '');
				} else {
					var tabsHgh = allTab.length * allTab[0].offsetHeight, // default height
						seldPanel = tabbox.getSelectedPanel(),
						panelsHgh = seldPanel && seldPanel.getPanelContentHeight_() || 0,  //B60-ZK-965
					// NOTE: seldPanel.getPanelContentHeight_() could return NaN; the return value must
					// be validated before use.
					realHgh = Math.max(tabsHgh, panelsHgh);
					tbx.style.height = jq.px0(realHgh + zk(tbx).padBorderHeight());
				}
			}
			tabs.style.height = jq.px0(zk(tbx).contentHeight() - zk(tabs).marginHeight());

			if (u && d) {
				u.style.width = d.style.width = tabs.style.width;
			}
		} else {
			const r = tabbox.$n('right'),
				l = tabbox.$n('left'),
				tb = tabbox.toolbar?.$n(),
				tabs = this.$n(),
				hgh = jq.px0(tabs ? tabs.offsetHeight : 0);
			if (r && l) {
				r.style.height = l.style.height = hgh;
			}
			if (tb) {
				tb.style.height = hgh;
			}
			if (tabs)
				tabs.style.height = '';
		}
	}

	/**
	 * Checks whether the tabs need scrolling after a response, if a tab was added or
	 * removed.
	 */
	onResponse(): void {
		if (this._shallCheck) {
			this._scrollcheck('init');
		}
	}

	/**
	 * Selects the new tab if the old one is selected.
	 * @param oldTab - the tab to be replaced
	 * @param newTab - the new tab
	 * @protected
	 */
	override beforeChildReplaced_(oldTab: zul.tab.Tab, newTab: zul.tab.Tab): void {
		newTab.setSelected(oldTab.isSelected());
	}

	/**
	 * Forgets the selected tab if it is the removed child, and marks the tabs to be
	 * checked for scrolling.
	 * @protected
	 */
	override onChildRemoved_(child: zk.Widget): void {
		var p = this.parent;
		if (p && child == p._selTab) {
			p._selTab = undefined;
		}
		if (this.desktop)
			this._shallCheck = true;
		super.onChildRemoved_(child);
	}

	/**
	 * Marks the tabs to be checked for scrolling.
	 * @protected
	 */
	override onChildAdded_(child: zk.Widget): void {
		if (this.desktop)
			this._shallCheck = true;
		super.onChildAdded_(child);
	}

	/**
	 * Re-sizes an accordion tabbox that has a height, then lets the base class
	 * handle the change.
	 * @protected
	 */
	override onChildVisible_(child: zk.Widget): void {
		if (this.desktop) {
			var tabbox = this.getTabbox()!;
			if (tabbox.inAccordionMold() && tabbox.getHeight()) {
				tabbox.syncSize();
			}
		}
		super.onChildVisible_(child);
	}

	/**
	 * Returns whether to ignore the flex size in the direction `attr`: the height of a
	 * vertical tabbox, or the width of a horizontal one.
	 * @param attr - `"w"` for the width or `"h"` for the height
	 * @returns `true` to ignore the flex size in that direction
	 * @protected
	 */
	override ignoreFlexSize_(attr: zk.FlexOrient): boolean {
		var p = this.getTabbox()!;
		return (p.isVertical() && 'h' == attr)
			|| (p.isHorizontal() && 'w' == attr);
	}

	/** @internal */
	_fixTabsScrollLeft(scrollLeft: number): void {
		this.$n_().scrollLeft = this._tabsScrollLeft = scrollLeft;
	}

	/** @internal */
	_fixTabsScrollTop(scrollTop: number): void {
		this.$n_().scrollTop = this._tabsScrollTop = scrollTop;
	}
}