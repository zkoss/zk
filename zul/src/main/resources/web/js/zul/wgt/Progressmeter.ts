/* Progressmeter.ts

	Purpose:

	Description:

	History:
		Thu May 14 10:17:24     2009, Created by kindalu

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A progress meter is a bar that indicates how much of a task has been completed.
 *
 * The bar is animated when the value changes, unless the animation is off.
 *
 * @defaultValue {@link getZclass}: z-progressmeter.
 */
@zk.WrapClass('zul.wgt.Progressmeter')
export class Progressmeter extends zul.Widget {
	/** @internal */
	_value = 0;
	/** @internal */
	_indeterminate = false;
	/** @internal */
	_indeterminateAnimation = false;

	/**
	 * Returns the current value of the progress meter, in percent.
	 * @returns the current value, from 0 to 100
	 * @defaultValue `0`.
	 */
	getValue(): number {
		return this._value;
	}

	/**
	 * Sets the current value of the progress meter.
	 *
	 * Range: 0~100; this widget does not clamp the value, though the server rejects an
	 * out-of-range one.
	 * @param value - the value, in percent
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getValue
	 */
	setValue(value: number, opts?: Record<string, boolean>): this {
		const o = this._value;
		this._value = value;

		if (o !== value || opts?.force) {
			if (this.$n())
				this._fixImgWidth();
		}

		return this;
	}

	/**
	 * Returns the indeterminate state of the progress meter. In that state the meter
	 * shows an endless animation instead of the value.
	 * @returns whether the progress meter is indeterminate
	 * @defaultValue `false`.
	 */
	isIndeterminate(): boolean {
		return this._indeterminate;
	}

	/**
	 * Sets the indeterminate state of the progress meter.
	 * @param indeterminate - whether the progress meter is indeterminate
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see isIndeterminate
	 */
	setIndeterminate(indeterminate: boolean, opts?: Record<string, boolean>): this {
		const o = this._indeterminate;
		this._indeterminate = indeterminate;

		if (o !== indeterminate || opts?.force) {
			if (this.$n()) {
				jq(this.$n()).toggleClass(this.$s('indeterminate'), indeterminate);
			}
		}

		return this;
	}

	/** @internal */
	_fixImgWidth(): void {
		var n = this.$n(),
			img = this.$n('img');
		if (img) {
			//B70-ZK-2453 remember to add brackets
			if (zk(n).isRealVisible() && !this._indeterminateAnimation) { //Bug 3134159
				var $img = jq(img);
				$img.animate({
					width: this._value + '%'
				}, { duration: $img.zk.getAnimationSpeed('slow'), queue: false, easing: 'linear' }); //ZK-4079: progressmeter animation not catching up with actual value
			}
		}
	}

	/**
	 * Fits the bar to the value; it is called when the size changes.
	 */
	override onSize(): void {
		this._fixImgWidth();
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {//after compose
		super.bind_(desktop, skipper, after);
		this._fixImgWidth();
		zWatch.listen({onSize: this});
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		zWatch.unlisten({onSize: this});
		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Sets the width and fits the bar to the value.
	 * @param width - the width, a CSS length
	 * @returns this widget
	 */
	override setWidth(width?: string): this {
		super.setWidth(width);
		this._fixImgWidth();
		return this;
	}

	/**
	 * Adds the `indeterminate` style class if it is indeterminate.
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		var sclsHTML = super.domClass_(no);
		if (!no || !no.zclass) {
			if (this._indeterminate)
				sclsHTML += ' ' + this.$s('indeterminate');
		}
		return sclsHTML;
	}
}