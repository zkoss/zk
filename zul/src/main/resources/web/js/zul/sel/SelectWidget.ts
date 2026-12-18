/* SelectWidget.ts

	Purpose:

	Description:

	History:
		Thu Apr 30 22:13:24     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
function _beforeChildKey(wgt: SelectWidget, evt: zk.Event): boolean {
	return zAu.processing() || wgt._shallIgnore(evt);
}
function _afterChildKey(evt: zk.Event<zk.EventKeyData>): boolean {
	switch (evt.data!.keyCode) {
		case 33: //PgUp
		case 34: //PgDn
		case 38: //UP
		case 40: //DOWN
		case 37: //LEFT
		case 39: //RIGHT
		case 32: //SPACE
		case 36: //Home
		case 35: //End
			evt.stop();
			return false;
	}
	return true;
}
function _updHeaderCM(box: SelectWidget): void {
	if (box.$$selectAll != undefined)
		return; // update by server's state

	if (--box._nUpdHeaderCM! <= 0 && box.desktop && box._headercm && box._multiple) {
		var headerWgt = zk.Widget.$<zul.mesh.HeaderWidget>(box._headercm)!,
			/*safe*/ zcls = headerWgt.getZclass() + '-checked',
			$headercm = jq(box._headercm),
			isAllSelected = box._isAllSelected();
		$headercm[isAllSelected ? 'addClass' : 'removeClass'](zcls);
		headerWgt._checked = isAllSelected;
	}
}
function _isButton(evt: zk.Event): boolean {
	return evt.target.$button //for extension, it makes a widget as a button
		|| (zk.isLoaded('zul.wgt')
			&& (evt.target instanceof zul.wgt.Button || evt.target instanceof zul.wgt.Toolbarbutton));
}
function _isInputWidget(evt: zk.Event): boolean { // B50-ZK-460
	return evt.target.$inputWidget //for extension, it makes a widget as a input widget
		|| (zk.isLoaded('zul.inp') && evt.target instanceof zul.inp.InputWidget);
}
function _focusable(evt: zk.Event): boolean {
	return (jq.nodeName(evt.domTarget, 'input', 'textarea', 'button', 'select', 'option', 'a')
		&& !(evt.target instanceof zul.sel.SelectWidget))
		|| _isButton(evt) || _isInputWidget(evt);
}
function _fixReplace(w: zul.sel.ItemWidget | undefined): zul.sel.ItemWidget | undefined {
	return w?.uuid ? zk.Widget.$<zul.sel.ItemWidget>(w.uuid) : undefined;
}
function _isListgroup(w: zul.sel.ItemWidget): boolean {
	return zk.isLoaded('zkex.sel') && w instanceof zkex.sel.Listgroup;
}
function _isListgroupfoot(w: zul.sel.ItemWidget): boolean {
	return zk.isLoaded('zkex.sel') && w instanceof zkex.sel.Listgroupfoot;
}

/**
 * The base of the selectable mesh widgets, such as {@link Listbox} and {@link Tree}.
 *
 * It keeps the selected items, the focused item and the keyboard navigation, and
 * sends `onSelect` to the server when the user changes the selection.
 */
@zk.WrapClass('zul.sel.SelectWidget')
export abstract class SelectWidget extends zul.mesh.MeshWidget {
	override firstChild!: zul.sel.ItemWidget | undefined;
	override lastChild!: zul.sel.ItemWidget | undefined;
	/** The first loaded item, which is maintained by the subclass. */
	firstItem?: zul.sel.ItemWidget;
	/** The last loaded item, which is maintained by the subclass. */
	lastItem?: zul.sel.ItemWidget;
	/**
	 * Whether to change a list item selection on right click
	 * @defaultValue `true` (unless the server changes the setting)
	 * @since 5.0.5
	 */
	rightSelect = true;
	/** @internal */
	_anchorTop = 0;
	/** @internal */
	_anchorLeft = 0;
	/** @internal */
	_isSelecting = true;
	/** @internal */
	_startRow?: zul.sel.ItemWidget = undefined;
	/**
	 * A comma-separated list of HTML tag names that do not select an item when they
	 * are clicked. `'*'` means a click on any tag does not select; an empty string
	 * means a click on any tag selects.
	 * @defaultValue `undefined` (the server does not send it when it is `null`): the
	 * clicks on `input`, `textarea`, `button`, `select`, `option` and `a` elements and
	 * on button and input widgets do not select (a `SelectWidget` target excepted).
	 * @since 5.0.5
	 */
	nonselectableTags?: string;
	/** @internal */
	_checkmark?: boolean;
	/** @internal */
	_multiple?: boolean;
	/** @internal */
	_selItems: zul.sel.ItemWidget[];
	/** @internal */
	_focusItem?: zul.sel.ItemWidget;
	/** The hidden container of the form data that {@link updateFormData} builds. */
	efield?: HTMLElement;
	/** @internal */
	_selectedIndex?: number;
	/** @internal */
	_name?: string;
	/** @internal */
	_selectOnHighlightDisabled?: boolean;
	/** @internal */
	_checkmarkDeselectOther?: boolean;
	/** @internal */
	_cdo?: boolean;
	/**
	 * The state of "all selected" that the server reported when a model is used;
	 * `undefined` if the client evaluates it by itself.
	 */
	$$selectAll?: boolean;
	/** @internal */
	_oldCSS?: string;
	/** @internal */
	_lastSelectedItem?: zul.sel.ItemWidget;
	/** @internal */
	_nUpdHeaderCM?: number;
	/** @internal */
	_headercm?: HTMLElement;
	/** @internal */
	_$services?: Record<string, CallableFunction[] | undefined>;
	/**
	 * Whether the group rows (`Listgroup` and `Listgroupfoot`) are selectable.
	 * @defaultValue `undefined` (not selectable), set by the server only when it is
	 * enabled.
	 */
	groupSelect?: boolean;
	/** @internal */
	_shallSyncFocus?: boolean | zul.sel.ItemWidget;
	/** @internal */
	_shallSyncCM?: boolean;
	/** @internal */
	_itemForSelect?: zul.sel.ItemWidget;
	/** @internal */
	_disableSelection_?: boolean;
	declare static shallSyncSelInView?: Record<string, boolean>;

	/**
	 * @param opts - the options of the iterator, such as `skipHidden`
	 * @returns an iterator over the item widgets in the body of this widget.
	 */
	abstract override getBodyWidgetIterator(opts?: Record<string, unknown>): zul.mesh.ItemIterator<zul.sel.ItemWidget>;
	/**
	 * @param opts - the options of the iterator
	 * @returns an iterator over the items of this widget.
	 */
	abstract override itemIterator(opts?: Record<string, unknown>): zul.mesh.ItemIterator<zul.sel.ItemWidget>;

	constructor() {
		super(); // FIXME: params?
		this._selItems = [];
	}

	/**
	 * @returns whether the check mark shall be displayed in front of each item.
	 * @defaultValue `false`.
	 */
	isCheckmark(): boolean {
		return !!this._checkmark;
	}

	/**
	 * Sets whether the check mark shall be displayed in front of each item.
	 *
	 * The check mark is a checkbox if {@link isMultiple} returns true. It is a
	 * radio button if {@link isMultiple} returns false. The widget is re-rendered
	 * later if it is attached to a desktop and the value changes or `opts.force` is
	 * set.
	 * @param checkmark - whether to display the check mark
	 * @param opts - `force` to re-render even if the value is unchanged
	 * @see {@link isCheckmark}
	 */
	setCheckmark(checkmark: boolean, opts?: Record<string, boolean>): this {
		const o = this._checkmark;
		this._checkmark = checkmark;

		if (o !== checkmark || opts?.force) {
			if (this.desktop)
				this.rerenderLater_();
		}

		return this;
	}

	/**
	 * Returns whether multiple selections are allowed. It is changed by the server's
	 * `multiple` (or `seltype`) setting.
	 * @returns whether multiple selections are allowed.
	 * @defaultValue `false`.
	 */
	isMultiple(): boolean {
		return !!this._multiple;
	}

	/**
	 * Sets whether multiple selections are allowed. Turning it off while several
	 * items are selected keeps the first selected item and deselects the others
	 * without notifying the server.
	 * @param multiple - whether multiple selections are allowed
	 * @param opts - `force` to apply the change even if the value is unchanged
	 * @see {@link isMultiple}
	 */
	setMultiple(multiple: boolean, opts?: Record<string, boolean>): this {
		const o = this._multiple;
		this._multiple = multiple;

		if (o !== multiple || opts?.force) {
			if (!this._multiple && this._selItems.length) {
				var item = this.getSelectedItem()!;
				for (var it: zul.sel.ItemWidget | undefined; (it = this._selItems.pop());)
					if (it != item) {
						if (!this._checkmark)
							it._setSelectedDirectly(false);
						else it._selected = false;
					}

				this._selItems.push(item);
			}
			if (this._checkmark && this.desktop)
				this.rerenderLater_();
		}

		return this;
	}

	/**
	 * @returns the index of the selected item (-1 if no one is selected), or
	 * `undefined` if it has never been set. If several items are selected, it is the
	 * smallest index at the time they were selected; it is not recomputed when one
	 * is deselected.
	 */
	getSelectedIndex(): number | undefined {
		return this._selectedIndex;
	}

	/**
	 * Deselects all of the currently selected items and selects the item with
	 * the given index, which is then scrolled into view. A value less than `-1` or
	 * not a number is taken as `-1`, which only deselects all. It does not notify
	 * the server.
	 * @param selectedIndex - the index of the item to select
	 * @param opts - `force` to apply the change even if the value is unchanged
	 * @see {@link getSelectedIndex}
	 */
	setSelectedIndex(selectedIndex: number, opts?: Record<string, boolean>): this {
		const o = this._selectedIndex,
			v = selectedIndex;
		selectedIndex = v < -1 || (!v && v !== 0) ? -1 : v;
		this._selectedIndex = selectedIndex;

		if (o !== selectedIndex || opts?.force) {
			var selected = this._selectedIndex;
			this.clearSelection();
			this._selectedIndex = selected;
			if (selected > -1) {
				var w: zul.sel.ItemWidget | undefined;
				for (var it = this.getBodyWidgetIterator(); selected-- >= 0;)
					w = it.next();
				if (w) {
					var isMultiSelected = this._selItems.length > 1;
					this._selectOne(w, true);

					// refix ZK-1483: do not have to scroll selected item into view when multiple items are selected
					if (!isMultiSelected) {
						var bar = this._scrollbar;
						if (bar)
							bar.scrollToElement(w.$n_());
						else
							zk(w).scrollIntoView(this.ebody);
					}
				}
			}
		}

		return this;
	}

	/**
	 * Returns the name of this component.
	 *
	 * The name is used only to work with "legacy" Web application that handles
	 * user's request by servlets. It works only with HTTP/HTML-based browsers.
	 * It doesn't work with other kind of clients.
	 * Don't use this method if your application is purely based on ZK's
	 * event-driven model.
	 * @returns the name, or `undefined` if it is not set.
	 * @defaultValue `undefined` (the server's default is `null`).
	 */
	getName(): string | undefined {
		return this._name;
	}

	/**
	 * Sets the name of this component and, if the widget is attached to a desktop,
	 * rebuilds the hidden form data of the selected items (see {@link updateFormData}).
	 * @param name - the name of this component.
	 * @param opts - `force` to rebuild the form data even if the name is unchanged
	 * @see {@link getName}
	 */
	setName(name: string, opts?: Record<string, boolean>): this {
		const o = this._name;
		this._name = name;

		if (o !== name || opts?.force) {
			if (this.desktop) this.updateFormData();
		}

		return this;
	}

	/**
	 * Returns whether highlighting text with the mouse drag does not select an item.
	 * @returns whether the selection on highlighting is disabled.
	 * @defaultValue `false`.
	 */
	getSelectOnHighlightDisabled(): boolean {
		return !!this._selectOnHighlightDisabled;
	}

	/**
	 * Sets whether highlighting text with the mouse drag does not select an item.
	 * It only stores the value.
	 * @param selectOnHighlightDisabled - whether to disable the selection
	 * @see {@link getSelectOnHighlightDisabled}
	 */
	setSelectOnHighlightDisabled(selectOnHighlightDisabled: boolean): this {
		this._selectOnHighlightDisabled = selectOnHighlightDisabled;
		return this;
	}

	/**
	 * Returns whether clicking an item (not its check mark) in the checkmark mode
	 * deselects the other items.
	 * @returns whether the other items are deselected.
	 * @defaultValue `false`.
	 */
	getCheckmarkDeselectOther(): boolean {
		return !!this._checkmarkDeselectOther;
	}

	/**
	 * Sets whether clicking an item (not its check mark) in the checkmark mode
	 * deselects the other items.
	 * @param checkmarkDeselectOther - whether to deselect the other items
	 * @param opts - `force` to apply the change even if the value is unchanged
	 * @see {@link getCheckmarkDeselectOther}
	 */
	setCheckmarkDeselectOther(checkmarkDeselectOther: boolean, opts?: Record<string, boolean>): this {
		const o = this._checkmarkDeselectOther;
		this._checkmarkDeselectOther = checkmarkDeselectOther;

		if (o !== checkmarkDeselectOther || opts?.force) {
			this._cdo = checkmarkDeselectOther; // backward compatible
		}

		return this;
	}

	/**
	 * Synchronizes the selection with the server's: the items whose uuid is in the
	 * list become selected and all others deselected. It is called by the server
	 * only and does not fire `onSelect`.
	 * @param chgSel - the comma-separated uuids of the selected items
	 */
	setChgSel(chgSel: string): this { //called from the server
		var sels = {};
		for (var j = 0; ;) {
			var k = chgSel.indexOf(',', j),
				s = (k >= 0 ? chgSel.substring(j, k) : chgSel.substring(j)).trim();
			if (s) sels[s] = true;
			if (k < 0) break;
			j = k + 1;
		}

		this.$$selectAll = undefined;

		for (var it = this.getBodyWidgetIterator(), w: zul.sel.ItemWidget | undefined; (w = it.next());)
			this._changeSelect(w, sels[w.uuid] == true);
		return this;
	}

	/**
	 * Sets the focused item by its index, after the items are ready. It is called
	 * by the server only.
	 * @param focusIndex - the index of the item to focus; a negative value is ignored
	 */
	setFocusIndex(focusIndex: number): this { // called from server
		// F60-ZK-715
		if (focusIndex < 0)
			return this;
		setTimeout(() => { // items not ready yet
			var w: zul.sel.ItemWidget | undefined;
			for (var it = this.getBodyWidgetIterator(); (w = it.next()) && focusIndex--;)
				if (!it.hasNext())
					break;
			this._focusItem = w;
		});
		return this;
	}

	/**
	 * Rebuilds the hidden `input` elements (one per selected item, holding its value)
	 * for the HTML form if {@link getName} is set, or removes them if not.
	 */
	updateFormData(): void {
		if (this._name) {
			if (!this.efield)
				this.efield = jq(this.$n()).append(/*safe*/ '<div style="display:none;"></div>').find('> div:last-child')[0];

			jq(this.efield).children().remove();

			// don't use jq.newHidden() in this case, because the performance is not good.
			var data = '',
				tmp = '<input type="hidden" name="' + zUtl.encodeXML(this._name) + '" value="';
			for (var i = 0, j = this._selItems.length; i < j; i++)
				/*safe*/ data += tmp + zUtl.encodeXML(this._selItems[i].getValue()!) + '"/>';

			jq(this.efield).append(data);
		} else if (this.efield) {
			jq(this.efield).remove();
			this.efield = undefined;
		}
	}

	/**
	 * Deselects all of the currently selected items and selects the given item,
	 * which is then scrolled into view. It does not notify the server.
	 *
	 * It is the same as {@link selectItem}.
	 * @param selectedItem - the item to select; if omitted, all items are deselected
	 * @see {@link getSelectedItem}
	 */
	setSelectedItem(selectedItem?: zul.sel.ItemWidget): this {
		if (!selectedItem)
			this.clearSelection();
		else {
			var isMultiSelected = this._selItems.length > 1;
			this._selectOne(selectedItem, true);

			// refix ZK-1483: do not have to scroll selected item into view when multiple items are selected
			if (!isMultiSelected) {
				var bar = this._scrollbar;
				if (bar)
					bar.scrollToElement(selectedItem.$n_());
				if (this._nativebar)
					zk(selectedItem).scrollIntoView(this.ebody);
			}

			if ((zk.edge_legacy || (zk.ff as number) >= 4) && this.ebody && this._nativebar) { // B50-ZK-293: FF5 misses to fire onScroll
				// B50-ZK-440: ebody can be null when ROD
				this._currentTop = this.ebody.scrollTop;
				this._currentLeft = this.ebody.scrollLeft;
			}
		}
		return this;
	}

	/**
	 * @returns the selected item, or `undefined` if none is selected. If several
	 * items are selected, it is the first one selected.
	 */
	getSelectedItem(): zul.sel.ItemWidget | undefined {
		return this._selItems[0];
	}

	/**
	 * @returns a copy of the array of all selected items, in the order they were
	 * added to the selection; empty if none is selected.
	 */
	getSelectedItems(): zul.sel.ItemWidget[] {
		// returns a readonly array
		return this._selItems.$clone();
	}

	/**
	 * Sets the height. Ignored if a vertical flex is in effect.
	 * @param height - the height as a CSS length, or `undefined` to clear it
	 */
	override setHeight(height?: string): this {
		if (!this._nvflex && this._height != height) {
			this._height = height;
			var n = this.$n();
			if (n) {
				n.style.height = height ?? '';
				this.onSize();
			}
		}
		return this;
	}

	/**
	 * Sets the vertical flex and, if attached to a desktop, recalculates the size.
	 * @param vflex - the vertical flex
	 */
	override setVflex(vflex?: boolean | string): this {
		super.setVflex(vflex);
		if (this.desktop) this.onSize();
		return this;
	}

	/**
	 * Sets the horizontal flex and, if attached to a desktop, recalculates the size.
	 * @param hflex - the horizontal flex
	 */
	override setHflex(hflex?: boolean | string): this {
		super.setHflex(hflex);
		if (this.desktop) this.onSize();
		return this;
	}

	/**
	 * Sets the number of rows. Unlike the super class, it keeps the pending resize
	 * request, so that a flex is not prevented.
	 * @param rows - the number of visible rows
	 */
	override setRows(rows: number): this {
		// ZK-5673: Listbox setRows removes shallSize, prevents flexing
		const shallSize = this._shallSize,
			result = super.setRows(rows);
		this._shallSize = shallSize;
		return result;
	}

	/** @internal */
	_getEbodyWd(): number {
		var anchor = this.$n_('a');
		// Bug in B30-1823236.zul, the anchor needs to be hidden before invoking this.ebody.clientWidth
		if (zk.webkit)
			anchor.style.display = 'none';

		//Bug 1659601: we cannot do it in init(); or, IE failed!
		var tblwd = zk.opera && this.ebody!.offsetHeight == 0 ? // B50-ZK-269
			this.ebody!.offsetWidth : this.ebody!.clientWidth;

		if (zk.webkit)
			anchor.style.display = '';
		return tblwd;
	}

	/** @internal */
	override _beforeCalcSize(): void {
		this._calcHgh();
	}
	/**
	 * @param item - the item to look up
	 * @returns the index of the item among the items of this widget, or `-1` if it
	 * does not belong to this widget.
	 */
	indexOfItem(item: zul.sel.ItemWidget): number {
		if (item.getMeshWidget() == this) {
			for (var i = 0, it = this.getBodyWidgetIterator(), w; (w = it.next()); i++)
				if (w == item) return i;
		}
		return -1;
	}

	/**
	 * Selects the item if it is not selected, or deselects it otherwise, and updates
	 * the form data. It does not notify the server.
	 * @param item - the item to toggle
	 */
	toggleItemSelection(item: zul.sel.ItemWidget): void {
		if (item.isSelected()) this._removeItemFromSelection(item);
		else this._addItemToSelection(item);
		this.updateFormData();
	}

	/**
	 * Deselects all of the currently selected items and selects the given item.
	 * If the widget is not multiple and the item is already selected, nothing
	 * changes. It does not notify the server.
	 *
	 * It is the same as {@link setSelectedItem}.
	 * @param item - the item to select. If omitted, all items are deselected.
	 */
	selectItem(item?: zul.sel.ItemWidget): void {
		if (!item)
			this.setSelectedIndex(-1);
		else if (this._multiple || !item.isSelected())
			this.setSelectedIndex(this.indexOfItem(item));
	}

	/** @internal */
	_addItemToSelection(item: zul.sel.ItemWidget): void {
		if (!item.isSelected()) {
			if (!this._multiple) {
				this._selectedIndex = this.indexOfItem(item);
			} else {
				var index = this.indexOfItem(item);
				if (index < this._selectedIndex! || this._selectedIndex! < 0) {
					this._selectedIndex = index;
				}
				item._setSelectedDirectly(true);
			}
			this._selItems.push(item);
		}
	}

	/** @internal */
	_removeItemFromSelection(item: zul.sel.ItemWidget): void {
		if (item.isSelected()) {
			if (!this._multiple) {
				this.clearSelection();
			} else {
				item._setSelectedDirectly(false);
				this._selItems.$remove(item);
			}
		}
	}

	/**
	 * If any item is selected, deselects all and resets the selected index to `-1`;
	 * otherwise it resets the focus item and the focus anchor. It does not notify
	 * the server.
	 */
	clearSelection(): void {
		if (this._selItems.length) {
			for (var item: zul.sel.ItemWidget | undefined; (item = this._selItems.pop());)
				item._setSelectedDirectly(false);
			this._selectedIndex = -1;
			this._updHeaderCM();
		} else {
			//Bug ZK-3528: should reset _focusItem after clearing selected item
			this._focusItem = undefined;
			//Bug ZK-1834: should reset Focus Element after clearing selected item
			this._anchorTop = this._anchorLeft = 0;
			this._syncFocus();
		}
	}

	/**
	 * Focuses the focused item if any, otherwise the focus anchor of this widget.
	 * @param timeout - the delay in milliseconds before focusing
	 * @returns whether the focus anchor exists, i.e. this widget accepted the focus
	 */
	override focus_(timeout?: number): boolean {
		var btn = this.$n<HTMLAnchorElement>('a');
		if (btn) {
			if (this._focusItem) {
				for (var it = this.getBodyWidgetIterator(), w: zul.sel.ItemWidget | undefined; (w = it.next());)
					if (this._isFocus(w)) {
						w.focus_(timeout);
						break;
					}
			} else {
				// Bug ZK-414
				if (this._currentTop) {
					// Bug ZK-2987: _currentTop might still holds the value from
					// previous page, make sure the anchor does not goes beyond
					// table height
					var offsetTop = this.ebody!.scrollHeight;
					if (this._currentTop > offsetTop)
						btn.style.top = `${offsetTop}px`;
					else
						btn.style.top = `${this._currentTop}px`;
				}
				if (this._currentLeft)
					btn.style.left = `${this._currentLeft}px`;
			}
			this.focusA_(btn, timeout);
			return true;
		}
		return false;
	}

	/**
	 * Focuses the focus anchor. A subclass may override it to move the focus
	 * differently; call `super` for the default.
	 * @param btn - the focus anchor
	 * @param timeout - the delay in milliseconds before focusing
	 * @protected
	 */
	focusA_(btn: HTMLAnchorElement, timeout: number | undefined): void { //called by derived class
		zk(btn).focus(timeout);
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		var btn = this.$n('a');
		if (btn)
			this.domListen_(btn, 'onFocus', 'doFocus_')
				.domListen_(btn, 'onKeyDown')
				.domListen_(btn, 'onBlur', 'doBlur_');
		this.updateFormData();
		this._updHeaderCM();
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		var btn = this.$n('a');
		if (btn)
			this.domUnlisten_(btn, 'onFocus', 'doFocus_')
				.domUnlisten_(btn, 'onKeyDown')
				.domUnlisten_(btn, 'onBlur', 'doBlur_');
		super.unbind_(skipper, after, keepRod);
	}

	/** Clears the cached DOM references, including the form-data container. */
	override clearCache(): void {
		super.clearCache();
		this.efield = undefined;
	}

	override doFocus_(evt: zk.Event): void {
		var row = this._focusItem ?? this._lastSelectedItem;
		if (row) row._doFocusIn();
		super.doFocus_(evt);
	}

	override doBlur_(evt: zk.Event): void { //if clicking on the selected item, don't lose focus
		if (this._focusItem) {
			this._lastSelectedItem = this._focusItem;
			this._focusItem._doFocusOut();
		}
		this._focusItem = undefined;
		super.doBlur_(evt);
	}

	/**
	 * Decides whether to ignore the selection. It is called when selecting an item
	 * ({@link ItemWidget.doSelect_}). A click on a button, a textbox and the like is
	 * already ignored before, so this method is not called for it.
	 *
	 * A subclass may override it; the default is to not ignore, except for
	 * `onRightClick`, which returns `-1` if {@link rightSelect} is true and `true`
	 * otherwise.
	 * @param evt - the event
	 * @param row - the row about to be selected
	 * @returns `true` to ignore the selection, `false` to select if single
	 * selection and toggle if multiple, or `-1` to always select (even if multiple).
	 * @protected
	 */
	shallIgnoreSelect_(evt: zk.Event, row: zul.sel.ItemWidget): boolean | -1 { //row has to be the second argument for backward compatible
		//see also _shallIgnore
		return evt.name == 'onRightClick' ? this.rightSelect ? -1 : true : false;
	}

	//@param bSel whether it is called by _doItemSelect
	/** @internal */
	_shallIgnore(evt: zk.Event, bSel?: string | boolean): boolean { // move this function in the widget for override
		// F70-ZK-2433
		if (this.checkOnHighlightDisabled_())
			return true;

		if (!evt.domTarget || !evt.target.canActivate())
			return true;

		if (bSel) {
			try {
				// eslint-disable-next-line zk/noNull
				var el: HTMLElement | null = evt.domTarget;
				if (el) //Not use jq.isAncestor since it calls vparentNode
					for (; ;) {
						if (el.id == this.uuid) //listbox
							break;
						// eslint-disable-next-line zk/noNull
						if (!(el = el.parentNode as HTMLElement | null))
							return true; //vparent
					}
			} catch (e) {
				zk.debugLog((e as Error).message || e as string);
			}

			if (typeof (bSel = this.nonselectableTags) == 'string') {
				if (!bSel)
					return false;
				if (bSel == '*')
					return true;

				var tn = jq.nodeName(evt.domTarget),
					bInpBtn = tn == 'input' && (evt.domTarget as HTMLInputElement).type.toLowerCase() == 'button';
				if (!bSel.includes(tn)) {
					return bSel.includes('button')
						&& (_isButton(evt) || bInpBtn);
				}
				return !bInpBtn || bSel.includes('button');
			}
		}

		return _focusable(evt);
	}

	// F70-ZK-2433 to be overridden
	/**
	 * Returns whether the selection is ignored because the user is highlighting text.
	 * The default is `false`; {@link Listbox} and {@link Tree} override it to
	 * honor {@link getSelectOnHighlightDisabled}.
	 * @returns whether to ignore the selection.
	 * @protected
	 */
	checkOnHighlightDisabled_(): boolean {
		return false;
	}

	/** @internal */
	_doItemSelect(row: zul.sel.ItemWidget, evt: zk.Event<zk.EventMetaData>): void { //called by ItemWidget
		//It is better not to change selection only if dragging selected
		//(like Windows does)
		//However, FF won't fire onclick if dragging, so the spec is
		//not to change selection if dragging (selected or not)
		var alwaysSelect,
			tg = evt.domTarget,
			cm = row.$n('cm'),
			cmClicked = this._checkmark && (tg == cm || tg.parentNode == cm);
		if (zk.dragging || (!cmClicked && (this._shallIgnore(evt, true)
			|| ((alwaysSelect = this.shallIgnoreSelect_(evt, row))
				&& !(alwaysSelect = alwaysSelect < 0)))))
			return;

		var skipFocus = _focusable(evt);
		if (this._checkmark
			&& !evt.data!.shiftKey && !(evt.data!.ctrlKey || evt.data!.metaKey)
			&& (!this._cdo || cmClicked)) {
			// Bug 2997034
			this._syncFocus(row);

			if (this._multiple) {
				var seled = row.isSelected();
				if (!seled || !alwaysSelect)
					this._toggleSelect(row, !seled, evt, skipFocus);
			} else
				this._select(row, evt, skipFocus);
		} else {
			//Bug 1650540: double click as select again
			//Note: we don't handle if clicking on checkmark, since FF always
			//toggle and it causes incosistency
			if ((zk.gecko || zk.webkit) && row.isListen('onDoubleClick')) {
				var now = jq.now(), last = row._last;
				row._last = now;
				if (last && now - last < 900)
					return; //ignore double-click
			}
			this._syncFocus(row);
			if (this._multiple) {
				if (evt.data!.shiftKey)
					this._selectUpto(row, evt, skipFocus);
				else if (evt.data!.ctrlKey || evt.data!.metaKey) //let multiple selection without checkmark work on tablet
					this._toggleSelect(row, !row.isSelected(), evt, skipFocus);
				else if (!alwaysSelect || !row.isSelected())// Bug: 1973470
					this._select(row, evt, skipFocus);
			} else
				this._select(row, evt, skipFocus);

			//since row might was selected, we always enforce focus here
			if (!skipFocus)
				row.focus();
			//if (evt) evt.stop();
			//No much reason to eat the event.
			//In opposite, it disabled popup (bug 1578659)
		}
	}

	/**
	 * Handles the navigation keys (Page Up/Down, arrows, Space, Home and End) to move
	 * the focus or the selection, and leaves the other keys to the super class.
	 * @param evt - the key event
	 */
	override doKeyDown_(evt: zk.Event<zk.EventKeyData>): void {
		if (!this._shallIgnore(evt)) {

			// Note: We don't intercept body's onfocus to gain focus back to anchor.
			// Otherwise, it cause scroll problem on IE:
			// When user clicks on the scrollbar, it scrolls first and call onfocus,
			// then it will scroll back to the focus because _focusToAnc is called
			switch (evt.data!.keyCode) {
				case 33: //PgUp
				case 34: //PgDn
				case 38: //UP
				case 40: //DOWN
				case 37: //LEFT
				case 39: //RIGHT
				case 32: //SPACE
				case 36: //Home
				case 35: //End
					if (!jq.nodeName(evt.domTarget, 'a'))
						this.focus();
					if (evt.domTarget == this.$n('a')) {// for test tool.
						if (evt.target == this) //try to avoid the condition inside the _doKeyDown()
							evt.target = this._focusItem || this.getSelectedItem() || this;
						this._doKeyDown(evt);
					}
					evt.stop();
					return;
			}
		}

		if (!jq.nodeName(evt.domTarget, 'input', 'textarea')) {
			this._disableSelection_ = true;
			zk(this.$n()).disableSelection();
		}
		// Feature #1978624
		if (evt.target == this)
			evt.target = this._focusItem ?? this.getSelectedItem() ?? this;
		super.doKeyDown_(evt);
	}

	override doKeyUp_(evt: zk.Event): void {
		if (this._disableSelection_) {
			this._disableSelection_ = false;
			zk(this.$n()).enableSelection();
		}
		evt.stop({ propagation: true });
		super.doKeyUp_(evt);
	}

	/** @internal */
	_doKeyDown(evt: zk.Event<zk.EventKeyData>): boolean { //called by listener of this widget and ItemWidget
		if (_beforeChildKey(this, evt))
			return true;

		var row = this._focusItem ?? this.getSelectedItem(),
			data = evt.data!,
			shift = data.shiftKey, ctrl = (data.ctrlKey || data.metaKey);
		if (shift && !this._multiple)
			shift = false;

		// F85-ZK-3507
		if (this._startRow && !shift && this._multiple)
			this._startRow = undefined;
		else if (!this._startRow && shift)
			this._startRow = row;

		var endless = false,
			step!: number,
			lastrow: zul.sel.ItemWidget | undefined;

		// for test tool when browser is webkit
		if (zk.webkit && typeof data.keyCode == 'string')
			data.keyCode = zk.parseInt(data.keyCode);
		switch (data.keyCode) {
			case 33: //PgUp
			case 34: //PgDn
				var pgnl = this.paging ?? this._paginal;
				if (row && pgnl && !pgnl.isDisabled()) { // F60-ZK-715
					var npg = this.getActivePage() + (data.keyCode == 33 ? -1 : 1);
					// TODO: concern ctrl
					if (npg > -1 && npg < this.getPageCount())
						this.fire('onAcrossPage', {
							page: npg,
							offset: this.indexOfItem(row),
							shift: !shift || !this._multiple ? 0 :
								data.keyCode == 33 ? this.getPageSize() : -this.getPageSize()
						});
					return false;
				}
				step = this._setOrGetVisibleRows()!;
				if (step == 0)
					step = this.getPageSize() || 20;
				if (data.keyCode == 33)
					step = -step;
				break;
			case 38: //UP
			case 40: //DOWN
				step = data.keyCode == 40 ? 1 : -1;
				break;
			case 32: //SPACE
				if (row) {
					if (this._multiple)
						this._toggleSelect(row, !row.isSelected(), evt);
					else
						this._select(row, evt);
				}
				break;
			case 36: //Home
			case 35: //End
				step = data.keyCode == 35 ? 1 : -1;
				endless = true;
				break;
			case 37: //LEFT
				if (row)
					this._doLeft(row);
				break;
			case 39: //RIGHT
				if (row)
					this._doRight(row);
				break;
		}

		if (step > 0 || (step < 0 && row)) {
			if (row && shift && !row.isDisabled() && row.isSelectable()) { // Bug ZK-1715: not select item if disabled.
				// F85-ZK-3507: shift + up/down: select item when moving outwards,
				// and deselect item when moving inwards
				this._toggleSelect(row, this._getToSelFlag(row, this._startRow, step), evt);
			}
			// eslint-disable-next-line zk/noNull
			var nrow: Node | null | undefined = row ? row.$n() : undefined;
			for (; ;) {
				if (!nrow) { // no focused/selected item yet
					var w = this.getBodyWidgetIterator().next();
					if (w)
						nrow = w.$n(); // F60-ZK-423: first row
					else
						return false; // empty
				} else
					nrow = step > 0 ? nrow.nextSibling : nrow.previousSibling;

				if (!nrow) { // F60-ZK-715: across to next/previous page if any
					if (endless)
						break; // ignore Home/End key
					var pg = this.paging ?? this._paginal,
						pnum: number;
					if (pg && !pg.isDisabled()) {
						pnum = pg.getActivePage();
						// TODO: concern ctrl
						if (step > 0 ? (pnum + 1 < pg.getPageCount()) : pnum > 0) {
							this.fire('onAcrossPage', {
								page: pnum + (step > 0 ? 1 : 0),
								offset: step > 0 ? 0 : -1,
								shift: !this._multiple || !shift ? 0 : step > 0 ? -1 : 1
							});
							const $class = this.$class as typeof SelectWidget;
							$class.shallSyncSelInView ||= {};
							$class.shallSyncSelInView[this.uuid] = true;
						}
					}
					break;
				}
				var r = zk.Widget.$<zul.sel.Treerow | zul.sel.ItemWidget>(nrow)!;
				if (r instanceof zul.sel.Treerow)
					r = r.parent!;
				if (!r.isDisabled() && r.isSelectable()) {
					// F85-ZK-3507
					if (shift) this._toggleSelect(r, endless ? this._getToSelFlag(r, this._startRow, step) : true, evt);

					if (zk(nrow).isVisible()) {
						// ZK-2971: save last row even when pressing shift
						lastrow = r;
						if (!endless) {
							if (step > 0) --step;
							else ++step;
							if (step == 0) break;
						}
					}
				}
			}
		}

		if (lastrow) {
			if (!shift) { // ZK-2971: already handled in the previous code block, ignore shift
				if (ctrl)
					this._focus0(lastrow);
				else
					this._select(lastrow, evt);
			}
			this._syncFocus(lastrow);
			var bar = this._scrollbar;
			if (bar)
				bar.scrollToElement(lastrow.$n_());
			else {
				// 1823278: key up until selection is out of view port, then it should scroll.
				zk(lastrow.$n()).scrollIntoView(this.ebody); // Bug #1823947 and #1823278
			}
		}

		return _afterChildKey(evt);
	}

	/** @internal */
	_getToSelFlag(row: zul.sel.ItemWidget, startRow: zul.sel.ItemWidget | undefined, step: number): boolean { // F85-ZK-3507
		if (!startRow)
			return true;
		var pos = startRow.compareItemPos_(row);
		return pos == 0 || (pos == -1 && step == -1) || (pos == 1 && step == 1);
	}

	/** @internal */
	_doKeyUp(evt: zk.Event<zk.EventKeyData>): boolean { //called by ItemWidget only
		return _beforeChildKey(this, evt) || _afterChildKey(evt);
	}

	/** @internal */
	_doLeft(row: zul.sel.ItemWidget): void {
		// An empty default implementation.
	}
	/** @internal */
	_doRight(row: zul.sel.ItemWidget): void {
		// An empty default implementation.
	}

	/* maintain the offset of the focus proxy*/
	/** @internal */
	_syncFocus(row?: zul.sel.ItemWidget): void {
		var focusEl = this.$n('a');
		if (!focusEl) //Bug ZK-1480: widget may not rendered when ROD enabled
			return;

		var focusElStyle = focusEl.style,
			oldTop = this._anchorTop,
			oldLeft = this._anchorLeft,
			offs: zk.Offset,
			n: HTMLElement | undefined;
		if (row && (n = row.$n())) {
			offs = zk(n).revisedOffset();
			offs = this._toStyleOffset(focusEl, offs[0] + this.ebody!.scrollLeft, offs[1]);
		} else	// ZK-798, use old value if exists
			offs = [oldLeft ? oldLeft : 0, oldTop ? oldTop : 0];

		this.fixAnchor_(offs, focusEl);
		if (this._anchorTop != offs[1] || this._anchorLeft != offs[0]) {
			//ZK-798, to prevent firing onAnchorPos too many times when moust over a rod listbox,
			//if _anchorTop/_anchorLeft is the same , just ignore the event.
			this._anchorTop = offs[1];
			this._anchorLeft = offs[0];
			this.fire('onAnchorPos', { top: this._anchorTop, left: this._anchorLeft });
		}

		focusElStyle.top = `${this._anchorTop}px`;
		focusElStyle.left = `${this._anchorLeft}px`;
	}

	/** @internal */
	_toStyleOffset(el: HTMLElement, x: number, y: number): zk.Offset {
		var ofs1 = zk(el).revisedOffset(),
			x2 = zk.parseFloat(el.style.left), y2 = zk.parseFloat(el.style.top);
		return [x - ofs1[0] + x2, y - ofs1[1] + y2];
	}

	/**
	 * Keeps the focus anchor within the scrollable body by adjusting the offset in
	 * place. A subclass may override it.
	 * @param offs - The anchor offset [left, top], which is modified
	 * @param focusEl - the focus anchor
	 * @since 6.0.0
	 * @protected
	 */
	fixAnchor_(offs: zk.Offset, focusEl: HTMLElement): void {
		var body = this.ebody!,
			sw = body.scrollWidth,
			sh = body.scrollHeight;
		if (offs[0] >= sw) offs[0] = sw - jq(focusEl).width()!;
		if (offs[1] >= sh) offs[1] = sh - jq(focusEl).height()!;
	}

	/* Selects an item, notify server and change focus if necessary. */
	/** @internal */
	_select(row: zul.sel.ItemWidget | undefined, evt: zk.Event<zk.EventMetaData>, skipFocus?: boolean): void {
		if (this._selectOne(row, skipFocus)) {
			this.fireOnSelect(row, evt);
		}
	}

	/* Selects a range from the last focus up to the specified one.
	 * Callable only if multiple
	 */
	/** @internal */
	_selectUpto(row: zul.sel.ItemWidget, evt: zk.Event<zk.EventMetaData>, skipFocus: boolean): void {
		if (row.isSelected()) {
			if (!skipFocus)
				this._focus0(row);
			return;
		}

		var focusfound = false, rowfound = false,
			// ZK-1096: this._lastSelectedItem is only updated when doBlur
			lastSelected = this._focusItem ?? this._lastSelectedItem!;
		//Bugfix: if lastSelected is no longer selected, look for closest selected item as starting point
		if (!lastSelected.isSelected()) {
			var rowIndex = this.indexOfItem(row),
				min = Number.MAX_VALUE,
				closestSelItem;
			// eslint-disable-next-line @typescript-eslint/prefer-for-of
			for (var i = 0; i < this._selItems.length; ++i) {
				var item = this._selItems[i],
					index = this.indexOfItem(item),
					diff = rowIndex - index,
					oldmin = min;
				if ((diff <= 0) && closestSelItem)
					break;
				min = Math.min(diff, min);
				if (min != oldmin)
					lastSelected = item;
			}
		}
		for (var it = this.getBodyWidgetIterator(), si = this.getSelectedItem(), w: zul.sel.ItemWidget | undefined; (w = it.next());) {
			if (w.isDisabled() || !w.isSelectable()) continue; // Bug: 2030986
			if (focusfound) {
				this._changeSelect(w, true);
				if (w == row)
					break;
			} else if (rowfound) {
				this._changeSelect(w, true);
				if (this._isFocus(w) || w == lastSelected)
					break;
			} else if (!si) { // Bug: 3337441
				if (w != row)
					continue;
				this._changeSelect(w, true);
				break;
			} else {
				rowfound = w == row;
				focusfound = this._isFocus(w) || w == lastSelected;
				if (rowfound || focusfound) {
					this._changeSelect(w, true);
					if (rowfound && focusfound)
						break;
				}
			}
		}

		if (!skipFocus)
			this._focus0(row);
		this.fireOnSelect(row, evt);
	}

	/**
	 * Selects all loaded, enabled and selectable items.
	 * @param selectAll - if true and `evt` is an event, fire the `onSelect` event to
	 * the server
	 * @param evt - the event that causes the selection; no `onSelect` is fired if it
	 * is not a {@link zk.Event}
	 */
	setSelectAll(selectAll: boolean, evt: zk.Event<zk.EventMetaData> | boolean): this {
		for (var it = this.getBodyWidgetIterator(), w: zul.sel.ItemWidget | undefined; (w = it.next());)
			if (w._loaded && !w.isDisabled() && w.isSelectable())
				this._changeSelect(w, true);
		if (selectAll && evt instanceof zk.Event)
			this.fireOnSelect(this.getSelectedItem(), evt);
		return this;
	}

	/**
	 * The same as {@link setSelectAll}.
	 * @param selectAll - if true and `evt` is an event, fire the `onSelect` event to
	 * the server
	 * @param evt - the event that causes the selection
	 */
	selectAll(selectAll: boolean, evt: zk.Event<zk.EventMetaData> | boolean): this {
		return this.setSelectAll(selectAll, evt);
	}

	/* Selects one and deselect others, and return whehter any changes.
	 * It won't notify the server.
	 */
	/** @internal */
	_selectOne(row?: zul.sel.ItemWidget, skipFocus?: boolean): boolean {
		var selItem = this.getSelectedItem();
		if (this._multiple) {
			if (row) this._unsetFocusExcept(row);
			var changed = this._unsetSelectAllExcept(row);
			if (!changed && row && selItem == row) {
				if (!skipFocus) this._setFocus(row, true);
				return false;
			}
		} else {
			if (selItem) {
				if (selItem == row) {
					if (!skipFocus) this._setFocus(row, true);
					return false;
				}
				this._changeSelect(selItem, false);
				if (row)
					if (!skipFocus) this._setFocus(selItem, false);
			}
			if (row) this._unsetFocusExcept(row);
		}
		//we always invoke _changeSelect to change focus
		if (row) {
			this._changeSelect(row, true);
			this._lastSelectedItem = row;
			if (!skipFocus) this._setFocus(row, true);
		}
		return true;
	}

	/* Toggle the selection and notifies server. */
	/** @internal */
	_toggleSelect(row: zul.sel.ItemWidget, toSel: boolean, evt: zk.Event<zk.EventMetaData>, skipFocus?: boolean): void {
		//B70-ZK-2588: don't jump the focus if item is deselected and _multiple is true
		this._isSelecting = toSel;
		if (!this._multiple) {
			var old = this.getSelectedItem();
			if (row != old && toSel)
				this._changeSelect(row, false);
		}

		this._changeSelect(row, toSel);
		if (!skipFocus) this._focus0(row);

		this.fireOnSelect(row, evt);
	}

	/**
	 * Fires the `onSelect` event with the selected items. The event is always sent to the
	 * server if the widget has a server-side model.
	 * @param ref - the reference (the item) which causes this `onSelect` event.
	 * Ignored if `undefined`.
	 * @param evt - the event that caused the change, from which the modifier keys
	 * are copied
	 * @since 5.0.5
	 */
	fireOnSelect(ref: zk.Widget | undefined, evt?: zk.Event<zk.EventMetaData>): void {
		var data: zul.sel.ItemWidget[] = [];

		for (var it = this.getSelectedItems(), len = it.length, j = 0; j < len; j++)
			if (it[j].isSelected())
				data.push(it[j]);

		var edata: zk.EventMetaData | undefined,
			keep = true,
			checkSelectAll = false;
		if (this._multiple && this._headercm) {
			checkSelectAll = jq(this._headercm).hasClass(zk.Widget.$(this._headercm)!.$s('checked'));
		}
		if (evt) {
			edata = evt.data!;
			if (this._multiple) {// B50-ZK-421

				// Bug ZK-2969
				if (this._headercm && jq.isAncestor(this._headercm, evt.domTarget) && !checkSelectAll) {
					keep = false;
				} else {
					var tg = evt.domTarget,
						cm = ref?.$n('cm');
					keep = !!((edata.ctrlKey || edata.metaKey) || edata.shiftKey
						|| (this._checkmark && (!this._cdo || (tg == cm || tg.parentNode == cm) || checkSelectAll)));
				}
			}
		}

		this.fire('onSelect',
			zk.copy({
				items: data,
				// The shape of `rodItemIndexRange` is the same as `range` in listbox-rod#fireOnSelectByRange
				rodItemIndexRange: { start: this.firstItem?._index, end: this.lastItem?._index }, // ZK-2658
				reference: ref,
				clearFirst: !keep,
				selectAll: checkSelectAll,
			}, edata),
			{ rtags: { selectAll: checkSelectAll }, toServer: !!this._model });
	}

	/** @internal */
	_focus0(row: zul.sel.ItemWidget): void {
		if (this.canActivate({ checkOnly: true })) {
			this._unsetFocusExcept(row);
			this._setFocus(row, true);
		}
	}

	/* Changes the selected status of an item without affecting other items
	 * and return true if the status is really changed.
	 */
	/** @internal */
	_changeSelect(row: zul.sel.ItemWidget, toSel: boolean): boolean {
		var changed = !!row.isSelected() != toSel;
		if (changed) {
			row.setSelected(toSel);
		}
		return changed;
	}

	/** @internal */
	_isFocus(row: zul.sel.ItemWidget): boolean {
		return this._focusItem == row;
	}

	/* Changes the focus status, and return whether it is changed. */
	/** @internal */
	_setFocus(row: zul.sel.ItemWidget, bFocus: boolean): boolean {
		var changed = this._isFocus(row) != bFocus;
		if (changed) {
			if (bFocus) {
				if (!row.focus())
					this.focus();

				if (!this.paging && zk.gecko)
					this.fireOnRender(5);
				//Firefox doesn't call onscroll when we moving by cursor, so...
			}
		}
		if (!bFocus)
			row._doFocusOut();
		return changed;
	}

	/* Cleans selected except the specified one, and returns any selected status
	 * is changed.
	 */
	/** @internal */
	_unsetSelectAllExcept(row?: zul.sel.ItemWidget): boolean {
		this.$$selectAll = undefined;
		var changed = false;
		for (var it = this.getSelectedItems(), j = it.length; j--;) {
			if (it[j] != row && this._changeSelect(it[j], false))
				changed = true;
		}
		return changed;
	}

	/** @internal */
	_unsetFocusExcept(row: zul.sel.ItemWidget): void {
		if (this._focusItem && this._focusItem != row) {
			this._setFocus(this._focusItem, false);
			this._focusItem = undefined;
		}
	}

	/** @internal */
	_updHeaderCM(): void {
		if (this._headercm && this._multiple) {
			this._nUpdHeaderCM = 1 + Math.max(0, this._nUpdHeaderCM || 0); // in case `_nUpdHeaderCM` is undefined or NaN
			setTimeout(() => _updHeaderCM(this), 100); //do it in batch
		}
	}

	/**
	 * Asks the server for a service and keeps the callback until `$doService` runs it.
	 * @param evtName - the event name of the service
	 * @param data - the data sent to the server
	 * @param callback - called, with this widget as `this`, when the server answers
	 */
	$fireService(evtName: string, data: unknown, callback: CallableFunction): void {
		if (!this._$services) {
			this._$services = {};
		}
		if (!this._$services[evtName]) {
			this._$services[evtName] = [];
		}
		this._$services[evtName]!.push(callback);
		this.fire(evtName, data, { toServer: true }, 250);
	}

	/**
	 * Runs and clears the callbacks waiting for the service.
	 * @param evtName - the event name of the service
	 * @param data - the data passed to each callback
	 */
	$doService(evtName: string, data: unknown): void {
		var s = this._$services?.[evtName];
		if (s) {
			while (s.length)
				s.shift()!.bind(this)(data);

			this._$services![evtName] = undefined;
		}
	}

	/**
	 * @param evtName - the event name of the service
	 * @returns whether a callback is waiting for the service.
	 */
	$hasService(evtName: string): boolean {
		return !!this._$services?.[evtName];
	}

	/** @internal */
	_isAllSelected(): boolean {
		//B70-ZK-1953: if selectedItems is empty return false.
		if (!this._selItems.length) {
			if (this._headercm && this._model && !this.$hasService('onUpdateSelectAll')) {
				var headerWgt = zk.Widget.$<zul.mesh.HeaderWidget>(this._headercm)!,
					/*safe*/ zcls = headerWgt.getZclass() + '-checked',
					$headercm = jq(this._headercm);
				$headercm.removeClass(zcls);
				headerWgt._checked = false;
			}
			return false;
		}
		if (this._model) {
			if (!this.$hasService('onUpdateSelectAll')) {
				this.$fireService('onUpdateSelectAll', undefined, function (this: SelectWidget, v: boolean) {
					if (this.desktop && this._headercm && this._multiple) {
						var headerWgt = zk.Widget.$<zul.mesh.HeaderWidget>(this._headercm)!,
							/*safe*/ zcls = headerWgt.getZclass() + '-checked',
							$headercm = jq(this._headercm);
						$headercm[v ? 'addClass' : 'removeClass'](zcls);
						headerWgt._checked = v;
						this.$$selectAll = v;
					}
				});
			}

			// use the server's state
			if (this.$$selectAll != undefined) {
				return this.$$selectAll;
			}
		}

		var isGroupSelect = this.groupSelect;
		for (var it = this.getBodyWidgetIterator({ skipHidden: true }), w: zul.sel.ItemWidget | undefined; (w = it.next());) {
			//Bug ZK-1998: skip listgroup and listgroupfoot widget if groupSelect is false
			if ((_isListgroup(w) || _isListgroupfoot(w)) && !isGroupSelect)
				continue;
			if (w._loaded && !w.isDisabled() && w.isSelectable() && !w.isSelected())
				return false;
		}
		return true;
	}

	/** @internal */
	override _ignoreHghExt(): boolean {
		return this._rows > 0;
	}

	/**
	 * Restores the focus anchor and the header check mark after the server's
	 * response, then calls `super`.
	 * @param ctl - the controller of the watch
	 * @param opts - `rtags.selectAll` is whether the header check mark was checked when
	 * `onSelect` was fired
	 */
	override onResponse(ctl: zk.ZWatchController, opts: { rtags: { selectAll?} }): void {
		if (this._shallSyncFocus) {
			var child: zul.sel.ItemWidget | true | undefined = this._shallSyncFocus;

			// Bug ZK-2901
			if (child && child === true) { // called by Tree.js
				this._anchorTop = this._anchorLeft = 0;
				jq(this.$n_('a')).css({ top: 0, left: 0 });
			} else {

				// 1. Bug ZK-1473: when using template to render listbox,
				//   this._focusItem still remain the removed one,
				//   set it with the newly rendered one to prevent keyboard navigation jump back to top
				// 2. ZK-2048: should ignore Treechildren
				// 3. for ZK-2342 Bug, we move the invoking of this._syncFocus() from onChildRemoved_() and onChildAdded_() to here.
				if (!child.desktop) {
					child = this.getSelectedItem();
					if (!child && jq.isNumeric(this.getSelectedIndex())) {
						var selIndex = this.getSelectedIndex()!;
						if (selIndex >= 0) {
							for (var it = this.getBodyWidgetIterator(); it.hasNext();) {
								var row = it.next();
								if (row && row._index == selIndex) {
									child = row;
									break;
								}

							}
						}
					}
				}
				this._focusItem = child;
				this._syncFocus(child);
			}
			this._shallSyncFocus = false;
		}
		if (this._shallSyncCM) {
			if (!opts.rtags.selectAll)
				this._updHeaderCM();
			this._shallSyncCM = false;
		}
		super.onResponse(ctl, opts);
	}

	override onChildAdded_(child: zk.Widget): void {
		super.onChildAdded_(child);
		if (this.desktop) {
			if (child instanceof zul.sel.ItemWidget && child.isSelected())
				this._shallSyncFocus = child;
		}
	}

	override onChildRemoved_(child: zk.Widget): void {
		super.onChildRemoved_(child);
		var selItems = this._selItems, len;
		if (this.desktop && (len = selItems.length) && child instanceof zul.sel.ItemWidget)
			this._shallSyncFocus = selItems[len - 1];
		//	Bug ZK-1473: when using template to render listbox,
		//   the item will be remove but current this._focusItem still remain,
		//   disable it to prevent keyboard navigation jump back to top
		if (this._focusItem == child) { // If true, child is guaranteed to be an ItemWidget
			this._focusItem = undefined;
			// Bug in test case ZK-2534, we need to resync the lastSelectedItem if onBlur event is not triggered.
			this._lastSelectedItem = this._focusItem;

			//ZK-2804: the first selected item may be removed in rod when
			//select multiple items with shift key
			this._itemForSelect = child as zul.sel.ItemWidget;
		}
	}

	/**
	 * Carries the last selected and the focused items over to the new widget.
	 * @param newwgt - the widget that replaces this one
	 * @param skipper - the skipper
	 */
	override replaceWidget(newwgt: zul.sel.SelectWidget, skipper?: zk.Skipper): void {
		super.replaceWidget(newwgt, skipper);

		newwgt._lastSelectedItem = _fixReplace(this._lastSelectedItem);
		newwgt._focusItem = _fixReplace(this._focusItem);
	}
}