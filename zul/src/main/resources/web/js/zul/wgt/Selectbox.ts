/* Selectbox.ts

	Purpose:

	Description:

	History:
		Fri Sep 30 10:51:52 TST 2011, Created by jumperchen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A light weight dropdown list: it renders a native SELECT element, so, unlike the
 * combo box, its items are not child widgets.
 *
 * Event: `onSelect` is sent when the user changes the selection; its data is the
 * selected index, or, if multiple selections are allowed, the array of the selected
 * indexes.
 * @defaultValue {@link getZclass}: z-selectbox.
 * @author jumperchen
 * @since 6.0.0
 */
@zk.WrapClass('zul.wgt.Selectbox')
export class Selectbox extends zul.Widget<HTMLSelectElement> {
	/** @internal */
	_selectedIndex?: number;
	/** @internal */
	_disabled?: boolean;
	/** @internal */
	_multiple?: boolean;
	/** @internal */
	_maxlength?: number;
	/** @internal */
	_selectedIndexes?: number[];
	/** @internal */
	_name?: string;
	/** @internal */
	items?: string[];

	/**
	 * Returns the index of the selected item.
	 * @returns the index of the selected item (-1 if no one is selected), or
	 * `undefined` if the server did not send it
	 */
	getSelectedIndex(): number | undefined {
		return this._selectedIndex;
	}

	/**
	 * Selects the item with the given index.
	 * @param selectedIndex - the index of the item; -1 deselects all
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getSelectedIndex
	 */
	setSelectedIndex(selectedIndex: number, opts?: Record<string, boolean>): this {
		const o = this._selectedIndex;
		this._selectedIndex = selectedIndex;

		if (o !== selectedIndex || opts?.force) {
			var n = this.$n();
			if (n)
				n.selectedIndex = selectedIndex;
		}

		return this;
	}

	/**
	 * Returns whether it is disabled.
	 * @returns whether it is disabled
	 * @defaultValue `false`.
	 */
	isDisabled(): boolean {
		return !!this._disabled;
	}

	/**
	 * Sets whether it is disabled.
	 * @param disabled - whether it is disabled
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see isDisabled
	 */
	setDisabled(disabled: boolean, opts?: Record<string, boolean>): this {
		const o = this._disabled;
		this._disabled = disabled;

		if (o !== disabled || opts?.force) {
			var n = this.$n();
			if (n) n.disabled = disabled;
		}

		return this;
	}

	/**
	 * Returns whether multiple selections are allowed.
	 * @returns whether it is multiple selections
	 * @defaultValue `false`.
	 * @since 10.0.0 for Stateless
	 */
	isMultiple(): boolean {
		return !!this._multiple;
	}

	/**
	 * Sets whether multiple selections are allowed.
	 * @param multiple - whether multiple selections are allowed
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see isMultiple
	 * @since 10.0.0 for Stateless
	 */
	setMultiple(multiple: boolean, opts?: Record<string, boolean>): this {
		const o = this._multiple;
		this._multiple = multiple;

		if (o !== multiple || opts?.force) {
			var n = this.$n();
			if (n) n.multiple = multiple;
		}

		return this;
	}

	/**
	 * Returns the maximal length of each item's label.
	 * @returns the maximal length, or `undefined` if it is not set
	 * @defaultValue `undefined` (no limitation).
	 * @since 10.0.0 for Stateless
	 */
	getMaxlength(): number | undefined {
		return this._maxlength;
	}

	/**
	 * Sets the maximal length of each option's label. The widget is rerendered.
	 * @param maxlength - the maximal length
	 * @param opts - set `force` to `true` to rerender even if the value is unchanged
	 * @returns this widget
	 * @see getMaxlength
	 * @since 10.0.0 for Stateless
	 */
	setMaxlength(maxlength: number, opts?: Record<string, boolean>): this {
		const o = this._maxlength;
		this._maxlength = maxlength;

		if (o !== maxlength || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns all the selected indexes.
	 * @returns all the selected indexes, or `undefined` if no selections
	 * @since 10.0.0 for Stateless
	 */
	getSelectedIndexes(): number[] | undefined {
		return this._selectedIndexes;
	}

	/**
	 * Sets all the selected indexes. It is applied only if multiple selections are
	 * allowed ({@link isMultiple}); if the widget is not mounted yet, it waits until
	 * it is.
	 * @param selectedIndexes - the selected indexes, none negative; an index not less
	 * than the number of options is ignored
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getSelectedIndexes
	 * @since 10.0.0 for Stateless
	 */
	setSelectedIndexes(selectedIndexes: number[], opts?: Record<string, boolean>): this {
		function doSelection(node: HTMLSelectElement, selectedIndexes: number[]): void {
			node.selectedIndex = -1; // deselected all options
			const options = node.options, n = options.length;
			for (const i of selectedIndexes) {
				if (i < n) {
					options[i].selected = true;
				}
			}
		}

		const o = this._selectedIndexes;
		this._selectedIndexes = selectedIndexes;

		if (o !== selectedIndexes || opts?.force) {
			if (!this.isMultiple()) return this;
			if (this.desktop) {
				doSelection(this.$n_(), selectedIndexes);
			} else {
				zk.afterMount(() => doSelection(this.$n_(), selectedIndexes));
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
	 *
	 * Don't use this method if your application is purely based on ZK's
	 * event-driven model.
	 * @returns the name, or `undefined` if it is not set
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getName(): string | undefined {
		return this._name;
	}

	/**
	 * Sets the name of this component; see {@link getName} for when to use it.
	 * @param name - the name of this component
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getName
	 */
	setName(name: string, opts?: Record<string, boolean>): this {
		const o = this._name;
		this._name = name;

		if (o !== name || opts?.force) {
			var n = this.$n();
			if (n) n.name = name;
		}

		return this;
	}

	/** @internal */
	_fixSelIndex(): void {
		if (this._selectedIndex! < 0)
			this.$n_().selectedIndex = -1;
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		var n = this.$n_();
		this.domListen_(n, 'onChange')
			.domListen_(n, 'onFocus', 'doFocus_')
			.domListen_(n, 'onBlur', 'doBlur_');

		if (!zk.gecko) {
			const fn: [zul.wgt.Selectbox, CallableFunction] = [this, this._fixSelIndex];
			zWatch.listen({onRestore: fn, onVParent: fn});
		}

		this._fixSelIndex();
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		var n = this.$n_();
		this.domUnlisten_(n, 'onChange')
			.domUnlisten_(n, 'onFocus', 'doFocus_')
			.domUnlisten_(n, 'onBlur', 'doBlur_');
		super.unbind_(skipper, after, keepRod);

		const fn: [zul.wgt.Selectbox, CallableFunction] = [this, this._fixSelIndex];
		zWatch.unlisten({onRestore: fn, onVParent: fn});
	}

	/** @internal */
	_doChange(evt: zk.Event): void {
		const n = this.$n_();
		if (!this._multiple) {
			var v = n.selectedIndex;
			if (zk.opera) n.selectedIndex = v; //ZK-396: opera displays it wrong (while it is actually -1)
			if (this._selectedIndex == v)
				return;
			this.setSelectedIndex(n.selectedIndex);
			this.fire('onSelect', n.selectedIndex);
		} else {
			const n = this.$n_(),
				opts = n.options,
				selIndexes: number[] = [],
				oldSelIndexes = this.getSelectedIndexes()!;
			for (var j = 0, ol = opts.length; j < ol; ++j) {
				var opt = opts[j];
				if (opt.selected) {
					selIndexes.push(j);
				}
			}
			selIndexes.sort((a, b) => a - b);
			oldSelIndexes.sort((a, b) => a - b);
			if (JSON.stringify(selIndexes) == JSON.stringify(oldSelIndexes)) return;
			this._selectedIndexes = selIndexes;
			this.fire('onSelect', selIndexes);
		}
	}

	//Bug 3304408: IE does not fire onchange
	/**
	 * Sends `onSelect` if the selection changed, before the blur is handled.
	 * @protected
	 */
	override doBlur_(evt: zk.Event): void {
		this._doChange(evt);
		return super.doBlur_(evt);
	}

	//Bug 1756559: ctrl key shall fore it to be sent first
	/**
	 * Sends `onSelect` if the selection changed, before the control keys are
	 * handled.
	 * @protected
	 */
	override beforeCtrlKeys_(evt: zk.Event): void {
		this._doChange(evt);
	}

	/**
	 * Appends `disabled`, `selectedIndex`, `name` and `multiple`.
	 * @protected
	 */
	override domAttrs_(no?: zk.DomAttrsOptions): string {
		const index = this.getSelectedIndex()!, name = this.getName();
		return super.domAttrs_(no)
			+ (this.isDisabled() ? ' disabled="disabled"' : '')
			+ (index > -1 ? ` selectedIndex="${index}"` : '')
			+ (name ? ' name="' + zUtl.encodeXMLAttribute(name) + '"' : '')
			+ (this._multiple ? ' multiple="multiple" style="height: auto; padding: 0;"' : '');
	}
}