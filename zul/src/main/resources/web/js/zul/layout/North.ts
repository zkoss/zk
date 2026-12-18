/* North.ts

	Purpose:

	Description:

	History:
		Wed Jan  7 12:14:57     2009, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * The north region of a {@link Borderlayout}, placed at the top and spanning
 * the full width of the layout. Its size is its height ({@link setSize}).
 *
 * The default {@link getZclass} is `z-north`, and the default {@link getCmargins}
 * is `"0,0,0,0"` on the client.
 */
@zk.WrapClass('zul.layout.North')
export class North extends zul.layout.LayoutRegion {
	/** @internal */
	_sumFlexHeight = true; //indicate shall add this flex height for borderlayout. @See _fixMinFlex in widget.js
	/** The side the region slides from: `"t"`. */
	override sanchor = 't';
	/** @internal */
	override _cmargins = [0, 0, 0, 0];

	/**
	 * Does nothing: the width can't be specified in this component because its
	 * width is determined by other region components ({@link West} or
	 * {@link East}).
	 * @param width - ignored
	 * @returns this widget
	 */
	override setWidth(width: string): this {
		return this;
	}

	/**
	 * Returns the position of this region.
	 * @returns the value {@link zul.layout.Borderlayout.NORTH}
	 */
	override getPosition(): string {
		return zul.layout.Borderlayout.NORTH;
	}

	/**
	 * Returns the size of this region, the same as {@link getHeight}.
	 * @returns the height, or `undefined` if it is not set
	 * @defaultValue `undefined` (the size is left to the content of the region and CSS)
	 */
	getSize(): string | undefined {
		return this.getHeight();
	}

	/**
	 * Sets the size of this region, the same as {@link setHeight}.
	 * @param size - the height, such as `"100px"` or `"20%"`
	 * @returns this widget
	 * @see getSize
	 */
	setSize(size: string): this {
		return this.setHeight(size);
	}

	/** @internal */
	override _ambit2(ambit: zul.layout.LayoutRegionAmbit, mars: zk.Dimension, split: { offsetWidth; offsetHeight }): void {
		ambit.w = mars.width;
		ambit.h += split.offsetHeight;
		ambit.ts = ambit.y + ambit.h + (mars.height - mars.top); // total size;
	}

	/** @internal */
	override _reszSp2(ambit: zul.layout.LayoutRegionAmbit, split: { w; h }): Partial<{ left; top; width; height }> {
		ambit.h -= split.h;
		return {
			left: jq.px0(ambit.x),
			top: jq.px0(ambit.y + ambit.h),
			width: jq.px0(ambit.w)
		};
	}
}