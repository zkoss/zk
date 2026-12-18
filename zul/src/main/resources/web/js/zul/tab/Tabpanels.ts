/* Tabpanels.ts

{{IS_NOTE
	Purpose:

	Description:

	History:
		Fri Jan 23 10:32:57 TST 2009, Created by Flyworld
}}IS_NOTE

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
function _syncSelectedPanels(panels: zul.tab.Tabpanels): void {
	//Note: _selTab is in tabbox, while _selPnl is in tabpanels
	const box = panels.getTabbox();
	if (panels.desktop && box) {
		var oldSel = panels._selPnl,
			sel = box._selTab?.getLinkedPanel();
		if (oldSel != sel) {
			if (oldSel?.desktop) oldSel._sel(false, true);
			if (sel) sel._sel(true, true);
			panels._selPnl = sel;
		}
	}
}

/**
 * The container of the tab panels ({@link Tabpanel}) of a {@link Tabbox}.
 * Its parent must be a {@link Tabbox}, and its children must be {@link Tabpanel}.
 *
 * The default {@link getZclass} is `z-tabpanels`.
 */
@zk.WrapClass('zul.tab.Tabpanels')
export class Tabpanels extends zul.Widget {
	override parent!: zul.tab.Tabbox | undefined;

	/** @internal */
	_selPnl?: zul.tab.Tabpanel;
	/** @internal */
	_shallSync?: boolean;

	/**
	 * Returns the tabbox that owns this component, i.e., its parent.
	 * @returns the tabbox, or `undefined` if there is no parent
	 */
	getTabbox(): zul.tab.Tabbox | undefined {
		return this.parent;
	}

	/**
	 * Sets the vertical flex. Tabpanels supports only `"min"`: any other value
	 * cancels the flex.
	 * @param vflex - `"min"`, or anything else to cancel the flex
	 * @returns this widget
	 */
	//bug #3014664
	override setVflex(vflex?: boolean | string): this {
		if (vflex != 'min') vflex = false;
		return super.setVflex(vflex);
	}

	/**
	 * Sets the horizontal flex. Tabpanels supports only `"min"`: any other value
	 * cancels the flex.
	 * @param hflex - `"min"`, or anything else to cancel the flex
	 * @returns this widget
	 */
	//bug #3014664
	override setHflex(hflex?: boolean | string): this {
		if (hflex != 'min') hflex = false;
		return super.setHflex(hflex);
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		zWatch.listen({onResponse: this});
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		zWatch.unlisten({onResponse: this});
		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Marks the selected panel to be synchronized after the response.
	 * @protected
	 */
	override onChildRemoved_(child: zk.Widget): void {
		super.onChildRemoved_(child);
		this._shallSync = true;
	}

	/**
	 * Marks the selected panel to be synchronized after the response, unless the
	 * tabbox is an accordion and the panel is collapsed.
	 * @protected
	 */
	override onChildAdded_(child: zk.Widget): void {
		super.onChildAdded_(child);
		// sync select status if tabbox not in accordion mold or
		// the child cave is already visible
		let tabbox = this.getTabbox(),
			cave: HTMLElement | undefined;
		if (tabbox && (!tabbox.inAccordionMold()
				|| (cave = child.$n('cave')) && cave.style.display != 'none'))
			this._shallSync = true;
	}

	/**
	 * Synchronizes the visibility of the panels with the selected tab, once after all
	 * the children added or removed in a response.
	 */
	onResponse(): void {
		//bug B65-ZK-1785 synchronize selection only once in the end after all removes have finished
		if (this._shallSync) {
			_syncSelectedPanels(this);
			this._shallSync = false;
		}
	}
}