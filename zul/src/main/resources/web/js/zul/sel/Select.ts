/* Select.ts

	Purpose:

	Description:

	History:
		Mon Jun  1 16:43:51     2009, Created by jumperchen

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A HTML select tag: the widget of a `Listbox` in the `select` mold, whose
 * children are {@link Option} and {@link Optgroup}.
 */
@zk.WrapClass('zul.sel.Select')
export class Select extends zul.Widget<HTMLSelectElement> {
	/** @internal */
	_selectedIndex = -1;
	/** @internal */
	_rows = 0;
	/** @internal */
	_shouldRerenderFlag?: boolean;
	/** @internal */
	_selItems: zul.sel.Option[];
	/** @internal */
	_groupsInfo: zul.sel.Optgroup[];
	/** @internal */
	_multiple?: boolean;
	/** @internal */
	_disabled?: boolean;
	/** @internal */
	_name?: string;
	/** @internal */
	_maxlength?: number;

	constructor() {
		super(); // FIXME: params?
		this._selItems = [];
		this._groupsInfo = [];
	}

	/**
	 * @returns whether multiple selections are allowed.
	 * @defaultValue `false`.
	 */
	isMultiple(): boolean {
		return !!this._multiple;
	}

	/**
	 * Sets whether multiple selections are allowed, and updates the DOM element if
	 * it is rendered.
	 * @param multiple - whether multiple selections are allowed
	 * @param opts - `force` to apply the change even if the value is unchanged
	 * @see {@link isMultiple}
	 */
	setMultiple(multiple: boolean, opts?: Record<string, boolean>): this {
		const o = this._multiple;
		this._multiple = multiple;

		if (o !== multiple || opts?.force) {
			const n = this.$n();
			if (n) n.multiple = multiple;
		}

		return this;
	}

	/**
	 * @returns whether it is disabled.
	 * @defaultValue `false`.
	 */
	isDisabled(): boolean {
		return !!this._disabled;
	}

	/**
	 * Sets whether it is disabled, and updates the DOM element if it is rendered.
	 * @param disabled - whether it is disabled
	 * @param opts - `force` to apply the change even if the value is unchanged
	 * @see {@link isDisabled}
	 */
	setDisabled(disabled: boolean, opts?: Record<string, boolean>): this {
		const o = this._disabled;
		this._disabled = disabled;

		if (o !== disabled || opts?.force) {
			const n = this.$n();
			if (n) n.disabled = disabled;
		}

		return this;
	}

	/**
	 * @returns the index of the selected item (-1 if no one is selected), as
	 * of when the items were selected. If several are selected, it is the smallest
	 * index at that time; it is not recomputed when one is deselected.
	 * @defaultValue `-1`.
	 */
	getSelectedIndex(): number {
		return this._selectedIndex;
	}

	/**
	 * Deselects all of the currently selected items and selects the item with
	 * the given index. It does not notify the server.
	 * @param selectedIndex - the index of the item to select, among the children
	 * ({@link Optgroup} included); `-1` only deselects
	 * @param opts - `force` to apply the change even if the value is unchanged
	 * @see {@link getSelectedIndex}
	 */
	setSelectedIndex(selectedIndex: number, opts?: Record<string, boolean>): this {
		const o = this._selectedIndex;
		this._selectedIndex = selectedIndex;

		if (o !== selectedIndex || opts?.force) {
			let i = 0,
				j = 0,
				w: zk.Widget | undefined;
			const n = this.$n();
			this.clearSelection();
			// B50-ZK-989: original skipFixIndex way gives wrong value for this._selectedIndex
			// select from server API call, fix the index
			for (w = this.firstChild; w && i < selectedIndex; w = w.nextSibling, i++) {
				if (w instanceof zul.sel.Option) {
					if (!w.isVisible())
						j++;
				} else if (w instanceof zul.sel.Optgroup)
					j++;
				else i--;
			}

			selectedIndex -= j;
			if (n)
				n.selectedIndex = selectedIndex;

			if (selectedIndex > -1 && w && w instanceof zul.sel.Option) {
				w.setSelected(true);
				this._selItems.push(w);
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
	 * Sets the name of this component, and updates the DOM element if it is rendered.
	 * @param name - the name of this component.
	 * @param opts - `force` to apply the change even if the value is unchanged
	 * @see {@link getName}
	 */
	setName(name: string, opts?: Record<string, boolean>): this {
		const o = this._name;
		this._name = name;

		if (o !== name || opts?.force) {
			const n = this.$n();
			if (n) n.name = name;
		}

		return this;
	}

	/**
	 * @returns the number of visible rows, which the HTML `size` attribute
	 * shows. Zero means no limitation.
	 * @defaultValue `0`.
	 */
	getRows(): number {
		return this._rows;
	}

	/**
	 * Sets the number of visible rows, and updates the DOM element if it is
	 * rendered.
	 * @param rows - the number of rows; zero means no limitation
	 * @param opts - `force` to apply the change even if the value is unchanged
	 * @see {@link getRows}
	 */
	setRows(rows: number, opts?: Record<string, boolean>): this {
		const o = this._rows;
		this._rows = rows;

		if (o !== rows || opts?.force) {
			const n = this.$n();
			if (n) n.size = rows;
		}

		return this;
	}

	/**
	 * @returns the maximal length of each item's label; `0` or `undefined` means no
	 * limit.
	 */
	getMaxlength(): number | undefined {
		return this._maxlength;
	}

	/**
	 * Sets the maximal length of each item's label. The widget is re-rendered if it
	 * is attached to a desktop and the value changes or `opts.force` is set.
	 * @param maxlength - the maximal length
	 * @param fromServer - whether the change comes from the server; if so the
	 * re-render waits until the server's commands are done
	 * @param opts - `force` to re-render even if the value is unchanged
	 * @see {@link getMaxlength}
	 */
	setMaxlength(maxlength: number, fromServer: boolean, opts?: Record<string, boolean>): this {
		const o = this._maxlength;
		this._maxlength = maxlength;

		if (o !== maxlength || opts?.force) {
			if (this.desktop)
				this.requestRerender_(fromServer);
		}

		return this;
	}

	/**
	 * Synchronizes the selection with the server's: the options whose uuid is in the
	 * list become selected and all others deselected. It is called by the server
	 * only and does not fire `onSelect`.
	 * @param chgSel - the comma-separated uuids of the selected options
	 */
	// ZK-2133: should sync all items
	setChgSel(chgSel: string): this { //called from the server
		const sels = {};
		for (let j = 0; ;) {
			const k = chgSel.indexOf(',', j),
				s = (k >= 0 ? chgSel.substring(j, k) : chgSel.substring(j)).trim();
			if (s) sels[s] = true;
			if (k < 0) break;
			j = k + 1;
		}
		for (let w = this.firstChild; w; w = w.nextSibling)
			this._changeSelect(w as zul.sel.Option, sels[w.uuid] == true);
		return this;
	}

	/* Changes the selected status of an item without affecting other items
	 * and return true if the status is really changed.
	 */
	/** @internal */
	_changeSelect(child: zul.sel.Option | zul.sel.Optgroup, toSel: boolean): boolean {
		if (child instanceof zul.sel.Option) {
			const changed = child.isSelected() != toSel;
			if (changed) {
				child.setSelected(toSel);
			}
			return changed;
		}
		return false;
	}

	/**
	 * If the specified item is selected, it is deselected. If it is not
	 * selected, it is selected. Other items in the list box that are selected
	 * are not affected, and retain their selected state (a single-selection widget
	 * deselects the others).
	 * @param item - the option to toggle
	 */
	toggleItemSelection(item: zul.sel.Option): void {
		if (item.isSelected()) this._removeItemFromSelection(item);
		else this._addItemToSelection(item);
	}

	/**
	 * Deselects all of the currently selected items and selects the given item.
	 * If the widget is not multiple and the item is already selected, nothing
	 * changes.
	 * @param item - the item to select. If omitted, all items are deselected.
	 */
	selectItem(item?: zul.sel.Option): void {
		if (!item)
			this.setSelectedIndex(-1);
		else if (this._multiple || !item.isSelected()) {
			if (item.getOptionIndex_)
				this.setSelectedIndex(item.getOptionIndex_());
			else
				this.setSelectedIndex(item.getChildIndex());
		}
	}

	/** @internal */
	_addItemToSelection(item: zul.sel.Option): void {
		if (!item.isSelected()) {
			this.updateSelectionDirectly(item);
		}
	}
	/**
	 * Marks the option as selected, clearing the others first if not multiple, without
	 * touching the DOM of the widget. It is meant to be called by {@link Option}.
	 * @param item - the option to select
	 */
	updateSelectionDirectly(item: zul.sel.Option): void {
		const multiple = this._multiple;
		if (!multiple)
			this.clearSelection();
		const index = item.getOptionIndex_ ? item.getOptionIndex_() : item.getChildIndex();
		if (!multiple || (index < this._selectedIndex || this._selectedIndex < 0))
			this._selectedIndex = index;
		item._setSelectedDirectly(true);
		this._selItems.push(item);
	}

	/** @internal */
	_removeItemFromSelection(item: zul.sel.Option): void {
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
	 * If any option is selected, deselects all and resets the selected index to `-1`;
	 * otherwise does nothing. It does not notify the server.
	 */
	clearSelection(): void {
		if (this._selItems.length) {
			for (let item: zul.sel.Option | undefined; (item = this._selItems.pop());)
				item._setSelectedDirectly(false);
			this._selectedIndex = -1;
		}
	}

	/** Adds the `disabled`, `multiple`, `selectedIndex`, `size` and `name` attributes. */
	override domAttrs_(no?: zk.DomAttrsOptions): string {
		let v;
		const name = this.getName();
		return super.domAttrs_(no)
			+ (this.isDisabled() ? ' disabled="disabled"' : '')
			+ (this.isMultiple() ? ' multiple="multiple"' : '')
			+ ((v = this.getSelectedIndex()) > -1 ? ' selectedIndex="' + v + '"' : '')
			+ ((v = this.getRows()) > 0 ? ' size="' + v + '"' : '')
			+ (name ? ' name="' + zUtl.encodeXMLAttribute(name) + '"' : '');
	}

	/** Binds the widget and registers the `change`, focus and blur handlers. */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);

		const n = this.$n_();
		this.domListen_(n, 'onChange')
			.domListen_(n, 'onFocus', 'doFocus_')
			.domListen_(n, 'onBlur', 'doBlur_');

		if (!zk.gecko) {
			const fn: [unknown, CallableFunction] = [this, this._fixSelIndex];
			zWatch.listen({ onRestore: fn, onVParent: fn });
		}
		zWatch.listen({ onCommandReady: this });

		this._fixSelIndex();
	}

	/** Unregisters the handlers that {@link bind_} registered. */
	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		zWatch.unlisten({ onCommandReady: this });
		const n = this.$n_();
		this.domUnlisten_(n, 'onChange')
			.domUnlisten_(n, 'onFocus', 'doFocus_')
			.domUnlisten_(n, 'onBlur', 'doBlur_');
		super.unbind_(skipper, after, keepRod);

		const fn: [unknown, CallableFunction] = [this, this._fixSelIndex];
		zWatch.unlisten({ onRestore: fn, onVParent: fn });
	}

	/** @internal */
	_fixSelIndex(): void {
		if (this._selectedIndex < 0)
			this.$n_().selectedIndex = -1;
	}

	/** @internal */
	_doChange(evt: zk.Event): void {
		const n = this.$n_(),
			opts = n.options,
			multiple = this._multiple,
			data: zul.sel.Option[] = [];
		let changed = false,
			reference: zk.Widget | undefined;
		for (let j = 0, ol = opts.length; j < ol; ++j) {
			const opt = opts[j],
				o = zk.Widget.$<zul.sel.Option>(opt.id),
				v = opt.selected;
			if (multiple) {
				if (o && o._selected != v) {
					this.toggleItemSelection(o);
					changed = true;
				}
				if (v) {
					data.push(o!);
					if (!reference) reference = o;
				}
			} else {
				if (o && o._selected != v && v) { // found the newly selected one
					this._addItemToSelection(o); //will clear other selection first
					changed = true;
					data.push(o);
					reference = o;
					break;
				}
			}
		}
		if (!changed)
			return;

		this.fire('onSelect', { items: data, reference });
	}

	/**
	 * Does nothing, unlike the super class; the blur of the browser's select is
	 * ignored.
	 * @param evt - the blur event
	 */
	override doBlur_(evt: zk.Event): void {
		// Empty for override
	}

	/**
	 * Sends the pending selection change before a control key is handled.
	 * @param evt - the key event
	 */
	//Bug 1756559: ctrl key shall fore it to be sent first
	override beforeCtrlKeys_(evt: zk.Event): void {
		this._doChange(evt);
	}

	/**
	 * Tracks the {@link Optgroup} and re-renders after the server's commands.
	 * @param child - the added child
	 */
	override onChildAdded_(child: zk.Widget): void {
		if (child instanceof zul.sel.Optgroup)
			this._groupsInfo.push(child);
		if (this.desktop)
			this.requestRerender_(true);
	}

	/**
	 * Stops tracking the {@link Optgroup} and re-renders after the server's commands,
	 * unless the child is being replaced.
	 * @param child - the removed child
	 */
	override onChildRemoved_(child: zk.Widget): void {
		if (child instanceof zul.sel.Optgroup)
			this._groupsInfo.$remove(child);
		if (this.desktop && !this.childReplacing_)
			this.requestRerender_(true);
	}

	/**
	 * Re-renders the widget: after the server's commands are done if the change comes
	 * from the server, otherwise at once. Called by {@link Option} and {@link Optgroup}
	 * when they change.
	 * @param fromServer - whether the change comes from the server
	 * @internal
	 */
	requestRerender_(fromServer?: boolean): void {
		if (fromServer)
			this._shouldRerenderFlag = true;
		else
			this.rerender();
	}

	/** Re-renders, once, if a re-render was requested by the server. */
	onCommandReady(): void {
		if (this._shouldRerenderFlag) {
			this._shouldRerenderFlag = false;
			this.rerender();
		}
	}

	/**
	 * @returns whether any {@link Optgroup} exists.
	 * @since 8.6.0
	 */
	hasGroup(): boolean {
		return !!this._groupsInfo.length;
	}

	/**
	 * @returns the number of {@link Optgroup}.
	 * @since 8.6.0
	 */
	getGroupCount(): number {
		return this._groupsInfo.length;
	}

	/**
	 * @returns a list of all {@link Optgroup}. The order is unmaintained.
	 * @since 8.6.0
	 */
	getGroups(): zul.sel.Optgroup[] {
		return this._groupsInfo.$clone();
	}

	/** @internal */
	setItemsInvalid_(itemsInvalid: ArrayLike<unknown>[]): void {
		zAu.createWidgets(itemsInvalid, (ws) => {
			this.replaceCavedChildren_('', ws);
		}, function (wx) {
			return wx;
		});
	}
}