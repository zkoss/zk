/* East.ts

	Purpose:

	Description:

	History:
		Wed Jan  7 12:14:59     2009, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * The east region of a {@link Borderlayout}, placed at the right and spanning
 * the height between the north and south regions. Its size is its width
 * ({@link setSize}).
 *
 * The default {@link getZclass} is `z-east`, and the default {@link getCmargins}
 * is `"0,0,0,0"` on the client.
 */
@zk.WrapClass('zul.layout.East')
export class East extends zul.layout.LayoutRegion {
	/** @internal */
	_sumFlexWidth = true; //indicate shall add this flex width for borderlayout. @See _fixMinFlex in widget.js
	/** @internal */
	_maxFlexHeight = true; //indicate shall check if the maximum flex height for borderlayout. @See _fixMinFlex in widget.js
	/** @internal */
	override _cmargins = [0, 0, 0, 0];
	/** The side the region slides from: `"r"`. */
	override sanchor = 'r';

	/**
	 * Does nothing: the height can't be specified in this component because its
	 * height is determined by other region components ({@link North} or
	 * {@link South}).
	 * @param height - ignored
	 * @returns this widget
	 */
	override setHeight(height: string): this {
		return this;
	}

	/**
	 * Returns the position of this region.
	 * @returns the value {@link zul.layout.Borderlayout.EAST}
	 */
	override getPosition(): string {
		return zul.layout.Borderlayout.EAST;
	}

	/**
	 * Returns the size of this region, the same as {@link getWidth}.
	 * @returns the width, or `undefined` if it is not set
	 * @defaultValue `undefined` (the size is left to the content of the region and CSS)
	 */
	getSize(): string | undefined {
		// Bug ZK-1490: Cannot find 'getWidth' method in widget.js
		return this.getWidth();
	}

	/**
	 * Sets the size of this region, the same as {@link setWidth}.
	 * @param size - the width, such as `"100px"` or `"20%"`
	 * @returns this widget
	 * @see getSize
	 */
	setSize(size: string): this {
		return this.setWidth(size);
	}

	/** @internal */
	override _ambit2(ambit: zul.layout.LayoutRegionAmbit, mars: zk.Dimension, split: { offsetWidth; offsetHeight }): void {
		ambit.w += split.offsetWidth;
		ambit.h = mars.height;
		ambit.ts = ambit.x + ambit.w + (mars.width - mars.left); // total size;
		ambit.x = ambit.w + (mars.width - mars.left);
	}

	/** @internal */
	override _reszSp2(ambit: zul.layout.LayoutRegionAmbit, split: { w; h }): Partial<{ left; top; width; height }> {
		ambit.w -= split.w;
		ambit.x += split.w;
		return {
			left: jq.px0(ambit.x - split.w),
			top: jq.px0(ambit.y),
			height: jq.px0(ambit.h)
		};
	}
}