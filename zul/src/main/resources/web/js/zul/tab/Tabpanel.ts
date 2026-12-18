/* Tabpanel.ts

{{IS_NOTE
	Purpose:

	Description:

	History:
		Fri Jan 23 10:33:02 TST 2009, Created by Flyworld
}}IS_NOTE

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
/**
 * The content of a tab in a {@link Tabbox}. Its parent must be a {@link Tabpanels};
 * the n-th tab panel belongs to the n-th {@link Tab} ({@link getLinkedTab}), and
 * it is shown only while that tab is selected.
 *
 * The default {@link getZclass} is `z-tabpanel`.
 */
@zk.WrapClass('zul.tab.Tabpanel')
export class Tabpanel extends zul.ContainerWidget {
	override parent!: zul.tab.Tabpanels | undefined;
	/** @internal */
	_lastScrollTop?: number | undefined;

	/**
	 * Returns the tabbox that owns this component.
	 * @returns the tabbox, or `undefined` if this panel is not in one
	 */
	getTabbox(): zul.tab.Tabbox | undefined {
		return this.parent ? this.parent.parent : undefined;
	}

	/**
	 * Returns whether this tab panel is visible: it must be visible itself and
	 * selected ({@link isSelected}).
	 * @param strict - ignored: the base class is always asked without it
	 * @returns `true` if it is visible and selected
	 */
	override isVisible(strict?: boolean): boolean {
		return super.isVisible() && this.isSelected();
	}

	/**
	 * Sets whether this tab panel is visible. A tab panel that is not selected stays
	 * hidden.
	 * @param visible - whether it is visible
	 * @returns this widget
	 */
	override setVisible(visible: boolean): this {
		super.setVisible(visible);
		if (this.desktop && !this.isSelected()) //Bug ZK-1618: not show if current tabpanel is not selected
			this.$n_().style.display = 'none';
		return this;
	}

	/**
	 * Adds the style class `z-tabpanel-content` in an accordion mold.
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		var /*safe*/ cls = super.domClass_(no),
			tabbox = this.getTabbox()!;
		if (tabbox.inAccordionMold())
			cls += ' ' + this.$s('content');
		return cls;
	}

	/**
	 * Returns the tab at the same index as this tab panel.
	 * @returns the linked tab, or `undefined` if there is none
	 */
	getLinkedTab(): zul.tab.Tab | undefined {
		var tabbox = this.getTabbox();
		if (!tabbox) return undefined;

		var tabs = tabbox.getTabs();
		return tabs ? tabs.getChildAt<zul.tab.Tab>(this.getIndex()) : undefined;
	}

	/**
	 * Returns the index of this panel.
	 * @returns the index of this panel among the tab panels, or 0 if it doesn't
	 * belong to any tabpanels
	 */
	getIndex(): number {
		return this.getChildIndex();
	}

	/**
	 * Returns whether the linked tab ({@link getLinkedTab}) is selected.
	 * @returns `true` if the linked tab exists and is selected
	 */
	isSelected(): boolean {
		return !!this.getLinkedTab()?.isSelected();
	}

	// Bug 3026669
	/** @internal */
	_changeSel(oldPanel: zul.tab.Tabpanel | undefined): void {
		if (oldPanel) {
			var cave = this.$n('cave'),
				panel: HTMLElement | undefined;
			if (cave && !cave.style.height && (panel = oldPanel.$n('cave')))
				cave.style.height = panel.style.height;
		}
	}

	/** @internal */
	_sel(toSel: boolean, animation?: boolean): void { //don't rename (zkmax counts on it)!!
		var tabbox = this.getTabbox();

		// B95-ZK-4695.zul, the Tabpanel is removed so that its desktop should be null.
		if (!tabbox || !this.desktop) return; //Bug ZK-1808 removed tabpanel is no longer in hierarchy, and cannot be removed
		var accd = tabbox.inAccordionMold();

		if (accd && animation) {
			var zkp = zk(this.$n('cave'));
			if (toSel) {
				/* ZK-1441
				 * When a tabpanel is animating, set tabbox.animating
				 * to block other tabpanels enter _sel().
				 * Reference: doClick_() in Tab.js
				 */
				tabbox._animating = true;
				zkp.slideDown(
					this,
					{'afterAnima': function () {delete tabbox!._animating;}}
				);
			} else {
				zkp.slideUp(this);
			}
		} else {
			var $pl = jq(accd ? this.$n_('cave') : this.$n_()),
				vis = $pl.zk.isVisible();
			if (toSel) {
				if (!vis) {
					$pl.show();
					// Bug ZK-1454: Scrollbar forgets its position when switching tabs in Tabbox
					if (zk.webkit)
						$pl.scrollTop(this._lastScrollTop!);
					zUtl.fireShown(this);
				}
			} else if (vis) {
				zWatch.fireDown('onHide', this);
				// Bug ZK-1454: Scrollbar forgets its position when switching tabs in Tabbox
				if (zk.webkit)
					this._lastScrollTop = $pl.scrollTop();
				$pl.hide();
			}
		}
	}

	/**
	 * Returns the height of the content of this panel, which the tabs use to fix
	 * their height. The result may be `NaN`, so validate it before using it.
	 * @returns the height in pixels
	 * @internal
	 */
	getPanelContentHeight_(): number {
		// NOTE: Adding undefined to a number results in NaN. If any argument of
		// Math.max is undefined, the result is NaN. Fortunately, zul.tab.Tabs.prototype._fixHgh
		// validates the return value of this function before using it.
		const node = this.$n(),
			tabpanelsNode = this.parent?.$n(),
			panelContentHeight = (tabpanelsNode?.scrollHeight!) + zk(tabpanelsNode).padBorderHeight();

		return Math.max(node?.offsetHeight!, panelContentHeight); // B50-ZK-298: concern panel height
	}

	/** @internal */
	_fixPanelHgh(): void {
		var tabbox = this.getTabbox()!,
			tbx = tabbox.$n_(),
			hgh: string | number = tbx.style.height;
		if (!hgh && tabbox._vflex)
			hgh = tbx.offsetHeight;

		if (hgh && hgh != 'auto') {
			if (!tabbox.inAccordionMold()) {
				const n = this.$n_(),
					extraHgh = zk(n.parentNode).padBorderHeight()
						+ (tabbox.isHorizontal() ? zk(tabbox.tabs).offsetHeight() : 0);
				// B50-ZK-473: Tabpanel in vertical Tabbox should always have full height
				n.style.height = jq.px0(zk(tabbox).contentHeight() - extraHgh);
				if (tabbox.isHorizontal()) {
					// ZK-6430: the sizes above are rounded, and a fraction too much raises a scrollbar
					if (n.style.maxHeight == '100%') n.style.maxHeight = '';
					if (jq(n).css('max-height') == 'none') n.style.maxHeight = '100%';
				}
			} else {
				const n = this.$n_();
				let hgh = tbx.offsetHeight - zk(n.parentNode).padBorderHeight();
				for (let e = n.parentNode!.firstChild; e; e = e.nextSibling)
					if (e != n)
						hgh -= (e as HTMLElement).offsetHeight;
				hgh -= (n.firstChild as HTMLElement).offsetHeight;
				this.$n_('cave').style.height = jq.px0(hgh);
			}
		}
	}

	/**
	 * Fixes the height of this panel when the panel is resized.
	 */
	override onSize(): void {
		var tabbox = this.getTabbox()!;
		if (tabbox.inAccordionMold() && !zk(this.$n('cave')).isVisible())
			return;
		this._fixPanelHgh();		//Bug 2104974
	}

	/**
	 * Sets the vertical flex. A tab panel supports only `"min"`: any other value
	 * cancels the flex.
	 * @param vflex - `"min"`, or anything else to cancel the flex
	 * @returns this widget
	 */
	//bug #3014664
	override setVflex(vflex: boolean | string | undefined): this {
		if (vflex != 'min') vflex = false;
		return super.setVflex(vflex);
	}

	/**
	 * Sets the horizontal flex. A tab panel supports only `"min"`: any other value
	 * cancels the flex.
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
		zWatch.listen({onSize: this});
		// B50-ZK-660: Dynamically generated accordion tabs cannot be closed
		var tab: zul.tab.Tab | undefined;
		if (this.getTabbox()!.inAccordionMold()
				&& (tab = this.getLinkedTab())) {

			if (!tab.$n())
				tab.unbind().bind(desktop);
			else if (!jq.isAncestor(this.$n(), tab.$n())) {
				// not display if got wrong tab,
				// it will fixed by Tabpanels#onChildAdded_ if tab add first
				// or by afterMount in tab#bind_ if panel add first
				var cave = this.$n('cave');
				if (cave) cave.style.display = 'none';
			}
		}
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		zWatch.unlisten({onSize: this});
		this._lastScrollTop = undefined;
		super.unbind_(skipper, after, keepRod);
	}
}