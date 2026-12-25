/* Radiogroup.ts

	Purpose:

	Description:

	History:
		Wed Dec 17 09:25:17     2008, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
function _concatItem(group: zul.wgt.Radiogroup): zul.wgt.Radio[] {
	var sum = _concatItem0(group);
	sum.$addAll(group._externs);
	return sum;
}
function _concatItem0(cmp: zk.Widget): zul.wgt.Radio[] {
	var sum: zul.wgt.Radio[] = [];
	for (var wgt = cmp.firstChild; wgt; wgt = wgt.nextSibling) {
		if (wgt instanceof zul.wgt.Radio)
			sum.push(wgt);
		else if (!(wgt instanceof zul.wgt.Radiogroup))
			sum = sum.concat(_concatItem0(wgt));
	}
	return sum;
}

function _getAt(group: zul.wgt.Radiogroup, cur: {value: number}, index: number): zul.wgt.Radio | undefined {
	var r = _getAt0(group, cur, index);
	if (!r)
		for (var extns = group._externs, j = 0, l = extns.length; j < l; ++j)
			if (!_redudant(group, extns[j]) && cur.value++ == index)
				return extns[j];
	return r;
}
function _getAt0(cmp: zk.Widget, cur: {value: number}, index: number): zul.wgt.Radio | undefined {
	for (var wgt = cmp.firstChild; wgt; wgt = wgt.nextSibling) {
		if (wgt instanceof zul.wgt.Radio) {
			if (cur.value++ == index) return wgt;
		} else if (!(wgt instanceof zul.wgt.Radiogroup)) {
			var r = _getAt0(wgt, cur, index);
			if (r != null) return r;
		}
	}
	return undefined;
}

function _fixSelIndex(group: zul.wgt.Radiogroup, cur: {value: number}): number {
	var jsel = _fixSelIndex0(group, cur);
	if (jsel < 0)
		for (var extns = group._externs, j = 0, l = extns.length; j < l; ++j) {
			const radio = extns[j];
			if (!_redudant(group, radio)) {
				if (radio.isSelected())
					return cur.value;
				++cur.value;
			}
		}
	return jsel;
}
function _fixSelIndex0(cmp: zk.Widget, cur: {value: number}): number {
	for (var wgt = cmp.firstChild; wgt; wgt = wgt.nextSibling) {
		if (wgt instanceof zul.wgt.Radio) {
			if (wgt.isSelected())
				return cur.value;
			++cur.value;
		} else if (!(wgt instanceof zul.wgt.Radiogroup)) {
			var jsel = _fixSelIndex0(wgt, cur);
			if (jsel >= 0) return jsel;
		}
	}
	return -1;
}

function _redudant(group: zul.wgt.Radiogroup, radio: zul.wgt.Radio): boolean {
	for (var p = radio.parent; p != null; p = p.parent)
		if (p instanceof zul.wgt.Radiogroup)
			return p == group;
	return false;
}

/**
 * A radio group.
 *
 * Note: To support the versatile layout, a radio group accepts any kind of
 * children, including {@link zul.wgt.Radio}. On the other hand, the parent of
 * a radio, if any, must be a radio group.
 */
@zk.WrapClass('zul.wgt.Radiogroup')
export class Radiogroup extends zul.Widget {
	/** @internal */
	_orient = 'horizontal';
	/** @internal */
	_jsel = -1;
	/** @internal */
	_name?: string;
	/** @internal */
	_disabled?: boolean;
	/** @internal */
	_srvRadios?: boolean;
	/** @internal */
	_externs: zul.wgt.Radio[];

	/**
	 * Creates a radio group with no external radio buttons.
	 */
	constructor() {
		super(); // FIXME: params?
		this._externs = [];
	}

	/**
	 * Returns the orientation of the radio buttons.
	 * @returns the orient, either `"horizontal"` or `"vertical"`
	 * @defaultValue `"horizontal"`.
	 */
	getOrient(): string {
		return this._orient;
	}

	/**
	 * Sets the orientation of the radio buttons. The group is rerendered.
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
	 * Returns the name of this group of radio buttons.
	 * All child radio buttons shared the same name ({@link zul.wgt.Radio.getName}).
	 *
	 * Don't use this method if your application is purely based
	 * on ZK's event-driven model.
	 * @returns the name, or `undefined` if it is not set (the server then sends an
	 * automatically generated unique name)
	 */
	getName(): string | undefined {
		return this._name;
	}

	/**
	 * Sets the name of this group of radio buttons.
	 * All child radio buttons shared the same name ({@link zul.wgt.Radio.getName}).
	 *
	 * Don't use this method if your application is purely based
	 * on ZK's event-driven model.
	 * @param name - the name
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getName
	 */
	setName(name: string, opts?: Record<string, boolean>): this {
		const o = this._name;
		this._name = name;

		if (o !== name || opts?.force) {
			for (var items = this.getItems(), i = items.length; i--;)
				items[i].setName(name);
		}

		return this;
	}

	/**
	 * Sets whether to disable all radios.
	 * @param disabled - whether to disable all radios
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged;
	 * `fromServer` leaves alone the radios that the server renders itself
	 * @returns this widget
	 * @see isDisabled
	 * @since 10.0.0
	 */
	setDisabled(disabled: boolean, opts?: Record<string, boolean>): this {
		const o = this._disabled;
		this._disabled = disabled;

		if (o !== disabled || opts?.force) {
			this.getItems().forEach((r) => {
				if (r.desktop && !(opts?.fromServer && r.inServer)) {
					r.setDisabled(disabled);
				}
			});
		}

		return this;
	}

	/**
	 * Returns whether it is disabled.
	 * @returns whether it is disabled
	 * @defaultValue `false`.
	 * @since 10.0.0
	 */
	isDisabled(): boolean {
		return !!this._disabled;
	}

	/**
	 * Sets whether to disable all radios, as the server (or the stateless mode) does.
	 * @param disabled - whether to disable all radios
	 */
	// eslint-disable-next-line zk/javaStyleSetterSignature
	set_disabled(disabled: boolean): void {
		this._srvRadios = true;
		this.setDisabled(disabled, {fromServer: true});
	}

	/**
	 * Returns the radio button at the specified index.
	 * @param index - the index of the radio button, 0 based
	 * @returns the radio button, or `undefined` if the index is negative or out of
	 * range
	 */
	getItemAtIndex(index: number): zul.wgt.Radio | undefined {
		return index >= 0 ? _getAt(this, {value: 0}, index) : undefined;
	}

	/**
	 * Returns the number of radio buttons in this group.
	 * @returns the number of radio buttons
	 */
	getItemCount(): number {
		return this.getItems().length;
	}

	/**
	 * Returns all of the radio buttons in this group, including those that belong to it
	 * through {@link zul.wgt.Radio.setRadiogroup}.
	 * @returns the radio buttons
	 */
	getItems(): zul.wgt.Radio[] {
		return _concatItem(this);
	}

	/**
	 * Returns the index of the selected radio button.
	 * @returns the index, or -1 if no one is selected
	 * @defaultValue `-1`.
	 */
	getSelectedIndex(): number {
		return this._jsel;
	}

	/**
	 * Deselects all the currently selected radio button and selects
	 * the radio button with the given index.
	 * @param selectedIndex - the index of the radio button; a negative value
	 * deselects all
	 * @returns this widget
	 * @see getSelectedIndex
	 */
	setSelectedIndex(selectedIndex: number): this {
		if (selectedIndex < 0) selectedIndex = -1;
		if (this._jsel != selectedIndex) {
			if (this.desktop) {
				if (selectedIndex < 0) {
					this.getSelectedItem()!.setSelected(false);
				} else {
					this.getItemAtIndex(selectedIndex)!.setSelected(true);
				}
			}
			this._jsel = selectedIndex;
		}
		return this;
	}

	/**
	 * Returns the selected radio button.
	 * @returns the selected radio button, or `undefined` if no one is selected
	 */
	getSelectedItem(): zul.wgt.Radio | undefined {
		return this._jsel >= 0 ? this.getItemAtIndex(this._jsel) : undefined;
	}

	/**
	 * Deselects all of the currently selected radio buttons and selects
	 * the given radio button.
	 * @param selectedItem - the radio button, or `undefined` to deselect all
	 * @returns this widget
	 * @see getSelectedItem
	 */
	setSelectedItem(selectedItem?: zul.wgt.Radio): this {
		if (selectedItem == null)
			this.setSelectedIndex(-1);
		else if (selectedItem instanceof zul.wgt.Radio)
			selectedItem.setSelected(true);
		return this;
	}

	/**
	 * Appends a radio button to this group.
	 * @param label - the label of the radio button
	 * @param value - the value of the radio button
	 * @returns the new radio button
	 */
	appendItem(label: string, value: string): zul.wgt.Radio {
		var item = new zul.wgt.Radio();
		item.setLabel(label);
		item.setValue(value);
		this.appendChild(item);
		return item;
	}

	/**
	 * Removes the radio button at the given index from this group.
	 * @param index - the index of the radio button
	 * @returns the removed radio button, or `undefined` if there is none at the index
	 */
	removeItemAt(index: number): zul.wgt.Radio | undefined {
		var item = this.getItemAtIndex(index);
		if (item && !this._rmExtern(item)) {
			var p = item.parent;
			if (p) p.removeChild(item);
		}
		return item;
	}

	/** @internal */
	_fixSelectedIndex(): void {
		this._jsel = _fixSelIndex(this, {value: 0});
	}

	/** @internal */
	_fixOnAdd(child: zul.wgt.Radio): void {
		if (this._jsel >= 0 && child.isSelected() && this.getItemAtIndex(this._jsel) != child) {
			child.setSelected(false); //it will call _fixSelectedIndex()
		} else {
			this._fixSelectedIndex();
		}
		// handle this disabled state for stateless.
		if (this.isDisabled() && !(child.inServer && this._srvRadios)) {
			child.setDisabled(true);
		}
	}

	/** @internal */
	_fixOnRemove(child: zul.wgt.Radio): void {
		if (child.isSelected()) {
			this._jsel = -1;
		} else if (this._jsel > 0) { //excluding 0
			this._fixSelectedIndex();
		}
	}

	/** @internal */
	_addExtern(radio: zul.wgt.Radio): void {
		this._externs.push(radio);
		if (!_redudant(this, radio))
			this._fixOnAdd(radio);
	}

	/** @internal */
	_rmExtern(radio: zul.wgt.Radio): boolean {
		if (this._externs.$remove(radio)) {
			if (!_redudant(this, radio))
				this._fixOnRemove(radio);
			return true;
		}
		return false;
	}

	// ZK-4989
	/**
	 * Adds the style class of the orientation.
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		var sclsHTML = super.domClass_(no);
		if (!no || !no.zclass) {
			const added = this.$s(this.getOrient());
			if (added) sclsHTML += (sclsHTML ? ' ' : '') + /*safe*/ added;
		}
		return sclsHTML;
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		this.listen({onCheck: this});
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		this.unlisten({onCheck: this});
		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Updates the selected index when a radio button of this group is checked.
	 * @param evt - the `onCheck` event
	 */
	onCheck(evt: zk.Event): void {
		this._fixSelectedIndex();
	}
}