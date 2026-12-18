/* Optgroup.ts

	Purpose:

	Description:

	History:
		Mon Sep 03 13:01:21 CST 2018, Created by rudyhuang

Copyright (C) 2018 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A HTML optgroup tag: a group of {@link Option} in a {@link Select}, which is the
 * widget of a `Listbox` in the `select` mold. Its server-side counterpart is the
 * extended edition's `Listgroup` in the `select` mold.
 * @since 8.6.0
 */
@zk.WrapClass('zul.sel.Optgroup')
export class Optgroup extends zul.Widget<HTMLOptGroupElement> {
	override parent!: zul.sel.Select | undefined;
	override firstChild!: zul.sel.Listcell | undefined;
	override lastChild!: zul.sel.Listcell | undefined;
	/** @internal */
	_open = true;
	/** @internal */
	_disabled?: boolean;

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
			var n = this.$n();
			if (n) n.disabled = (disabled ? 'disabled' : '') as unknown as boolean;
		}

		return this;
	}

	/**
	 * Returns whether this container is open. The options of a closed group are not
	 * rendered.
	 * @returns whether this container is open.
	 * @defaultValue `true`.
	 */
	isOpen(): boolean {
		return this._open;
	}

	/**
	 * Sets whether this container is open. The owner {@link Select} is asked to
	 * re-render if it is attached to a desktop and the value changes or `opts.force`
	 * is set.
	 * @param open - whether this container is open
	 * @param fromServer - whether the change comes from the server; if so the
	 * re-render waits until the server's commands are done
	 * @param opts - `force` to re-render even if the value is unchanged
	 * @see {@link isOpen}
	 */
	setOpen(open: boolean, fromServer: boolean, opts?: Record<string, boolean>): this {
		const o = this._open;
		this._open = open;

		if (o !== open || opts?.force) {
			if (this.desktop)
				this.parent!.requestRerender_(fromServer);
		}

		return this;
	}

	/**
	 * Returns the label of the {@link Listcell} it contains.
	 * @returns the label (encoded and truncated by the maximal length of the cell),
	 * or `undefined` if no such cell.
	 */
	getLabel(): string | undefined {
		return this.firstChild ? this.firstChild.domLabel_() : undefined;
	}

	/**
	 * Sets the label of the {@link Listcell} it contains.
	 *
	 * If it is not created, we automatically create it.
	 * @param label - the label
	 * @since 10.0.0
	 */
	// To treat as "value" attribute from "label" at client side
	setLabel(label: string): this {
		this._autoFirstCell().setLabel(label);
		return this;
	}

	/** @internal */
	_autoFirstCell(): zul.sel.Listcell {
		if (!this.firstChild)
			this.appendChild(new zul.sel.Listcell(), true);
		return this.firstChild!; // guaranteed to exist because appended in the previous line
	}

	/**
	 * Updates the `label` of the DOM element; called by its {@link Listcell}.
	 * @internal
	 */
	updateLabel_(): void {
		var n = this.$n();
		if (n) n.label = this.getLabel()!;
	}

	/**
	 * Shows or hides the group. The owner {@link Select} is asked to re-render, since
	 * the DOM of an invisible option or group is not generated.
	 * @param visible - whether to show the group
	 * @param fromServer - whether the change comes from the server
	 */
	override setVisible(visible: boolean, fromServer?: boolean): this {
		if (this._visible != visible) {
			this._visible = visible;
			if (this.desktop)
				this.parent!.requestRerender_(fromServer);
		}
		return this;
	}

	/** Adds the `label` and `disabled` attributes. */
	override domAttrs_(no?: zk.DomAttrsOptions): string {
		var /*safe*/ attr = super.domAttrs_(no),
			label = this.getLabel(),
			disabled = this.isDisabled();
		if (label)
			attr += ' label="' + zUtl.encodeXML(label) + '"';
		if (disabled)
			attr += ' disabled="disabled"';
		return attr;
	}
}