/* Separator.ts

	Purpose:

	Description:

	History:
		Wed Nov  5 16:58:56     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/

function _shallFixPercent(wgt: zul.wgt.Separator): boolean {
	return !!(zk.gecko && wgt._spacing?.endsWith('%'));
}

/**
 * A separator: a line break, or, with {@link isBar}, a visual bar, between the
 * siblings.
 * @defaultValue {@link getZclass} is "z-separator".
 */
@zk.WrapClass('zul.wgt.Separator')
export class Separator extends zul.Widget {
	/** @internal */
	_orient = 'horizontal';
	/** @internal */
	_bar = false;
	/** @internal */
	_spacing?: string;

	/**
	 * Returns the orientation of the separator.
	 * @returns the orient, either `"horizontal"` or `"vertical"`
	 * @defaultValue `"horizontal"`.
	 */
	getOrient(): string {
		return this._orient;
	}
	/**
	 * Sets the orientation of the separator.
	 * @param orient - either `"horizontal"` or `"vertical"`
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getOrient
	 */
	setOrient(orient: string, opts?: Record<string, boolean>): this {
		const o = this._orient;
		this._orient = orient;
		if (o !== orient || opts?.force) {
			this.updateDomClass_();
		}
		return this;
	}
	/**
	 * Returns whether to display a visual bar as the separator.
	 * @returns whether to display a visual bar
	 * @defaultValue `false`.
	 */
	isBar(): boolean {
		return this._bar;
	}
	/**
	 * Sets whether to display a visual bar as the separator.
	 * @param bar - whether to display a visual bar
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see isBar
	 */
	setBar(bar: boolean, opts?: Record<string, boolean>): this {
		const o = this._bar;
		this._bar = bar;
		if (o !== bar || opts?.force) {
			this.updateDomClass_();
		}
		return this;
	}
	/**
	 * Returns the spacing: the width of a vertical separator, or the extra space
	 * around a horizontal one.
	 * @returns the spacing, or `undefined` if it is not set
	 * @defaultValue `undefined` (depending on CSS; the server's `null`).
	 */
	getSpacing(): string | undefined {
		return this._spacing;
	}
	/**
	 * Sets the spacing.
	 * @param spacing - the spacing (such as "0", "5px", "3pt" or "1em")
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getSpacing
	 */
	setSpacing(spacing: string, opts?: Record<string, boolean>): this {
		const o = this._spacing;
		this._spacing = spacing;
		if (o !== spacing || opts?.force) {
			this.updateDomStyle_();
		}
		return this;
	}

	/**
	 * Returns whether it is a vertical separator.
	 * @returns whether it is a vertical separator
	 */
	isVertical(): boolean {
		return this._orient == 'vertical';
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
	}
	/**
	 * Returns the widget's CSS class; it ignores a custom zclass.
	 * @returns `z-separator`
	 */
	override getZclass(): string {
		return 'z-separator';
	}
	/**
	 * Adds the style class of the orientation (and `-bar` if it is a bar).
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		var /*safe*/ sc = super.domClass_(no),
			bar = this.isBar();
		if (!no || !no.zclass) {
			sc += ' ' + this.$s((this.isVertical() ? 'vertical' + (bar ? '-bar' : '') :
				'horizontal' + (bar ? '-bar' : '')));
		}
		return sc;
	}
	override domStyle_(no?: zk.DomStyleOptions): string {
		var /*safe*/ s = super.domStyle_(no);
		if (!_shallFixPercent(this))
			return s;

		//_spacing contains %
		var space = this._spacing!,
			v = zk.parseInt(space.substring(0, space.length - 1).trim());
		if (v <= 0) return s;
		const percent = `${v >= 2 ? v / 2 : 1}%`;

		return 'margin:' + (this.isVertical() ? '0 ' + percent : percent + ' 0')
			+ ';' + s;
	}
	/**
	 * Returns the width; a vertical separator without a width uses the spacing.
	 * @returns the width, or `undefined` if it is not set
	 */
	override getWidth(): string | undefined {
		const wd = super.getWidth();
		return !this.isVertical() || (wd != null && wd.length > 0)
			|| _shallFixPercent(this) ? wd : this._spacing;

	}
	/**
	 * Returns the height; a horizontal separator without a height uses the spacing.
	 * @returns the height, or `undefined` if it is not set
	 */
	override getHeight(): string | undefined {
		const hgh = super.getHeight();
		return this.isVertical() || (hgh != null && hgh.length > 0)
			|| _shallFixPercent(this) ? hgh : this._spacing;
	}
}