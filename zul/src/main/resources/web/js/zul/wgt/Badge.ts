/* Badge.ts

        Purpose:
                
        Description:
                
        History:
                Mon May 11 15:03:10 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/

/**
 * A badge (count or status indicator). May be used standalone or wrap a child.
 * @defaultValue {@link getZclass}: "z-badge".
 */
@zk.WrapClass('zul.wgt.Badge')
export class Badge extends zul.Widget {
	/** @internal */
	_value?: string;
	/** @internal */
	_count = 0;
	/** @internal */
	_max = 99;
	/** @internal */
	_showZero = false;
	/** @internal */
	_dot = false;
	/** @internal */
	_severity = 'info';
	/** @internal */
	_placement = 'top_right';

	/**
	 * Returns the text value of this badge. When non-null, it takes precedence
	 * over the count.
	 * @returns the text value, or `undefined` if it is not set
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getValue(): string | undefined { return this._value; }
	/**
	 * Sets the text value of this badge. When non-null, it takes precedence over
	 * the count.
	 * @param value - the text value; an empty string clears it (normalized to
	 * undefined).
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getValue
	 */
	setValue(value: string, opts?: Record<string, boolean>): this {
		const v: string | undefined = value === '' ? undefined : value,
			o = this._value;
		this._value = v;
		if (o !== v || opts?.force) this._updateIndicator();
		return this;
	}

	/**
	 * Returns the count of this badge.
	 * @returns the count
	 * @defaultValue `0`.
	 */
	getCount(): number { return this._count; }
	/**
	 * Sets the count of this badge. A badge is a counter, not a signed value: a
	 * negative count is clamped to 0.
	 * @param count - the count; must be non-negative
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getCount
	 */
	setCount(count: number, opts?: Record<string, boolean>): this {
		if (count < 0) {
			zk.error('Badge: count cannot be negative — ' + count + ' clamped to 0');
			count = 0;
		}
		const o = this._count;
		this._count = count;
		if (o !== count || opts?.force) this._updateIndicator();
		return this;
	}

	/**
	 * Returns the maximum count to display before showing an overflow
	 * indicator (e.g. "99+").
	 * @returns the maximum count
	 * @defaultValue `99`.
	 */
	getMax(): number { return this._max; }
	/**
	 * Sets the maximum count to display before showing an overflow indicator
	 * (e.g. "99+"). The cap must be at least 1 for the overflow indicator to
	 * make sense: a value below 1 is clamped to 1.
	 * @param max - the maximum count; must be at least 1
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getMax
	 */
	setMax(max: number, opts?: Record<string, boolean>): this {
		if (max < 1) {
			zk.error('Badge: max must be >= 1 — ' + max + ' clamped to 1');
			max = 1;
		}
		const o = this._max;
		this._max = max;
		if (o !== max || opts?.force) this._updateIndicator();
		return this;
	}

	/**
	 * Returns whether the badge is displayed when the count is zero.
	 * @returns whether to show the badge for a zero count
	 * @defaultValue `false`.
	 */
	isShowZero(): boolean { return this._showZero; }
	/**
	 * Sets whether the badge is displayed when the count is zero.
	 * @param showZero - whether the badge shows when the count is zero
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see isShowZero
	 */
	setShowZero(showZero: boolean, opts?: Record<string, boolean>): this {
		const o = this._showZero;
		this._showZero = showZero;
		if (o !== showZero || opts?.force) this._updateIndicator();
		return this;
	}

	/**
	 * Returns whether the badge renders as a small red dot, ignoring value and
	 * count text.
	 * @returns whether the badge is a dot
	 * @defaultValue `false`.
	 */
	isDot(): boolean { return this._dot; }
	/**
	 * Sets whether the badge renders as a small red dot, ignoring value and count
	 * text.
	 * @param dot - whether to render as a dot instead of value/count text
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see isDot
	 */
	setDot(dot: boolean, opts?: Record<string, boolean>): this {
		const o = this._dot;
		this._dot = dot;
		if (o !== dot || opts?.force) {
			this.updateDomClass_();
			this._updateIndicator();
		}
		return this;
	}

	/**
	 * Returns the severity (color theme).
	 * @returns the severity
	 * @defaultValue `"info"`.
	 */
	getSeverity(): string { return this._severity; }
	/**
	 * Sets the severity (color theme). `null` restores the default (`info`).
	 * @param severity - one of `"info"`, `"success"`, `"warning"`, `"error"` or
	 * `"neutral"`
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getSeverity
	 */
	setSeverity(severity: string, opts?: Record<string, boolean>): this {
		if (severity == null) severity = 'info';
		const o = this._severity;
		this._severity = severity;
		if (o !== severity || opts?.force) this.updateDomClass_();
		return this;
	}

	/**
	 * Returns the placement of the indicator relative to the wrapped child. Only
	 * effective in wrap mode (when the badge has children).
	 * @returns the placement
	 * @defaultValue `"top_right"`.
	 */
	getPlacement(): string { return this._placement; }
	/**
	 * Sets the placement of the indicator relative to the wrapped child.
	 * A `null` value restores the default (`top_right`).
	 * @param placement - one of `"top_right"`, `"top_left"`, `"bottom_right"` or
	 * `"bottom_left"`
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getPlacement
	 */
	setPlacement(placement: string, opts?: Record<string, boolean>): this {
		if (placement == null) placement = 'top_right';
		const o = this._placement;
		this._placement = placement;
		if (o !== placement || opts?.force) this.updateDomClass_();
		return this;
	}

	/**
	 * Returns the widget's CSS class.
	 * @returns the style class prefix
	 * @defaultValue `z-badge`.
	 */
	override getZclass(): string {
		return this._zclass == null ? 'z-badge' : this._zclass;
	}

	/**
	 * @internal Update the indicator span in place rather than rebuilding the
	 * widget. Numeric setters can fire many times per second (chat counters,
	 * notification badges) — a full rerender would tear down any wrapped child
	 * widget's DOM, restart in-flight image loads and lose focus inside the
	 * wrap subtree.
	 */
	_updateIndicator(): void {
		if (!this.desktop) return;
		var n = this.$n();
		if (!n) return;
		var indicatorCls = this.$s('indicator'),
			indicator: HTMLElement | undefined;
		for (var c = n.firstElementChild; c; c = c.nextElementSibling) {
			if ((c as HTMLElement).classList.contains(indicatorCls)) {
				indicator = c as HTMLElement;
				break;
			}
		}
		var should = this._shouldRenderIndicator();
		if (should) {
			if (!indicator) {
				indicator = document.createElement('span');
				indicator.className = indicatorCls;
				n.appendChild(indicator);
			}
			// role="status" and a contextual aria-label are layered on by the za11y add-on (EE)
			indicator.textContent = this._indicatorText();
		} else if (indicator) {
			indicator.remove();
		}
	}

	/** @internal Whether the indicator should be rendered at all. */
	_shouldRenderIndicator(): boolean {
		if (this._dot) return true;
		if (this._value != null && this._value !== '') return true;
		return this._count !== 0 || this._showZero;
	}

	/** @internal Display text inside the indicator. */
	_indicatorText(): string {
		if (this._dot) return '';
		if (this._value != null) return this._value;
		if (this._count > this._max) return this._max + '+';
		return '' + this._count;
	}

	/**
	 * Adds the severity style class, the placement class (wrap mode) or `standalone`,
	 * and `dot`.
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		var /*safe*/ sc = super.domClass_(no);
		if (!no || !no.zclass) {
			sc += ' ' + this.$s(this._severity);
			if (this.firstChild)
				sc += ' ' + this.$s(this._placement);
			else
				sc += ' ' + this.$s('standalone');
			if (this._dot)
				sc += ' ' + this.$s('dot');
		}
		return sc;
	}

	override onChildAdded_(child: zk.Widget): void {
		super.onChildAdded_(child);
		if (this.desktop) this.updateDomClass_();
	}

	override onChildRemoved_(child: zk.Widget): void {
		super.onChildRemoved_(child);
		if (this.desktop) this.updateDomClass_();
	}
}
