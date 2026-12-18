/* Avatargroup.ts

        Purpose:

        Description:

        History:
                Wed May 13 13:11:40 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/

/**
 * A group container for {@link Avatar} widgets.
 * Renders overlapping avatars; when `maxItems` is set, excess children are
 * hidden and a "+N" indicator is appended.
 * @defaultValue {@link getZclass}: "z-avatargroup".
 */
@zk.WrapClass('zul.wgt.Avatargroup')
export class Avatargroup extends zul.Widget {
	/** @internal */ _maxItems = 0;
	/** @internal */ _size?: string;
	/** @internal */ _shape?: string;
	/** @internal */ _overflowNode?: HTMLElement;

	/**
	 * Returns the maximum number of visible avatars. 0 means unlimited.
	 * @returns the maximum number of visible avatars
	 * @defaultValue `0` (unlimited).
	 */
	getMaxItems(): number { return this._maxItems; }
	/**
	 * Sets the maximum number of visible avatars. Excess avatars are hidden and
	 * replaced with a "+N" overflow indicator; 0 means unlimited. A negative
	 * value is clamped to 0 (unlimited), after an error is logged (the server
	 * throws instead).
	 * @param maxItems - the maximum number of visible avatars, or 0 for unlimited
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getMaxItems
	 */
	setMaxItems(maxItems: number, opts?: Record<string, boolean>): this {
		if (maxItems < 0) {
			zk.error('Avatargroup: maxItems cannot be negative — '
					+ maxItems + ' clamped to 0 (unlimited)');
			maxItems = 0;
		}
		const o = this._maxItems;
		this._maxItems = maxItems;
		if (o !== maxItems || opts?.force) this._applyOverflow();
		return this;
	}

	/**
	 * Returns the size override applied to all child avatars, or undefined if not
	 * overriding.
	 * @returns the size, or `undefined` if each avatar keeps its own
	 * @defaultValue `undefined`.
	 */
	getSize(): string | undefined { return this._size; }
	/**
	 * Sets a uniform size for all child avatars. Applies via a CSS cascade class
	 * on the group element; the individual avatar's size is not changed.
	 * @param size - `"small"`, `"medium"` or `"large"`
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getSize
	 */
	setSize(size: string, opts?: Record<string, boolean>): this {
		const o = this._size;
		this._size = size;
		if (o !== size || opts?.force) {
			this.updateDomClass_();
			this._applyOverflow();
		}
		return this;
	}

	/**
	 * Returns the shape override applied to all child avatars, or undefined if not
	 * overriding.
	 * @returns the shape, or `undefined` if each avatar keeps its own
	 * @defaultValue `undefined`.
	 */
	getShape(): string | undefined { return this._shape; }
	/**
	 * Sets a uniform shape for all child avatars. Applies via a CSS cascade class
	 * on the group element.
	 * @param shape - either `"circle"` or `"square"`
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getShape
	 */
	setShape(shape: string, opts?: Record<string, boolean>): this {
		const o = this._shape;
		this._shape = shape;
		if (o !== shape || opts?.force) {
			this.updateDomClass_();
			this._applyOverflow();
		}
		return this;
	}

	/**
	 * Returns the widget's CSS class.
	 * @returns the style class prefix
	 * @defaultValue `z-avatargroup`.
	 */
	override getZclass(): string {
		return this._zclass == null ? 'z-avatargroup' : this._zclass;
	}

	/**
	 * Adds the size and shape style classes if they are set on the group.
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		var /*safe*/ sc = super.domClass_(no);
		if (!no || !no.zclass) {
			if (this._size) sc += ' ' + this.$s(this._size);
			if (this._shape) sc += ' ' + this.$s(this._shape);
		}
		return sc;
	}

	/**
	 * Hides the avatars beyond {@link getMaxItems} and appends the "+N" indicator.
	 * @protected
	 */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		this._applyOverflow();
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		this._removeOverflow();
		super.unbind_(skipper, after, keepRod);
	}

	override onChildAdded_(child: zk.Widget): void {
		super.onChildAdded_(child);
		if (this.desktop) this._applyOverflow();
	}

	override onChildRemoved_(child: zk.Widget): void {
		super.onChildRemoved_(child);
		if (this.desktop) this._applyOverflow();
	}

	/** @internal */
	_applyOverflow(): void {
		var groupNode = this.$n();
		if (!groupNode) return;

		this._removeOverflow();

		var max = this._maxItems;
		if (!max) return;

		var idx = 0, hidden = 0;
		for (var w: zk.Widget | undefined = this.firstChild; w; w = w.nextSibling) {
			var n = w.$n();
			if (!n) continue;
			if (idx >= max) {
				// Hide via data-ag-hidden (rule in avatargroup.css), not inline display, so an author's inline display survives
				n.setAttribute('data-ag-hidden', 'true');
				hidden++;
			}
			idx++;
		}

		if (hidden > 0) {
			var ov = document.createElement('span'),
				sizeClass = 'z-avatar-' + (this._size || 'medium'),
				shapeClass = 'z-avatar-' + (this._shape || 'circle');
			ov.className = 'z-avatar ' + sizeClass + ' ' + shapeClass
					+ ' ' + this.$s('overflow');
			ov.textContent = '+' + hidden;
			// role="img" and an "N more" aria-label for this indicator are layered on by the za11y add-on (EE)
			groupNode.appendChild(ov);
			this._overflowNode = ov;
		}
	}

	/** @internal */
	_removeOverflow(): void {
		var groupNode = this.$n();
		if (groupNode) {
			var hidden = groupNode.querySelectorAll(':scope > [data-ag-hidden]');
			for (var i = 0; i < hidden.length; i++) {
				var n = hidden[i] as HTMLElement;
				n.removeAttribute('data-ag-hidden');
			}
		}
		if (this._overflowNode) {
			this._overflowNode.remove();
			this._overflowNode = undefined;
		}
	}
}
