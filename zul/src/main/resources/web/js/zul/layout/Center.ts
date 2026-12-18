/* Center.ts

	Purpose:

	Description:

	History:
		Wed Jan  7 12:15:02     2009, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * The center region of a {@link Borderlayout}: it takes the space left by the
 * other regions, so it cannot be sized, split, collapsed or hidden.
 *
 * **Note:** this widget ignores the following methods, which do nothing and
 * return this widget (the server component throws `UnsupportedOperationException`
 * for all of them): {@link setCmargins}, {@link setSplittable}, {@link setOpen},
 * {@link setCollapsible}, {@link setMaxsize}, {@link setMinsize}, {@link setHeight},
 * {@link setWidth}, {@link setSize}, {@link setSlide}, {@link setSlidable},
 * {@link setClosable} and {@link setVisible}. It does not react to the mouse
 * over, out or click either.
 *
 * The default {@link getZclass} is `z-center`.
 */
@zk.WrapClass('zul.layout.Center')
export class Center extends zul.layout.LayoutRegion {
	/** @internal */
	_sumFlexWidth = true; //indicate shall add this flex width for borderlayout. @See _fixMinFlex in widget.js
	/** @internal */
	_maxFlexHeight = true;  //indicate shall check if the maximum flex height for borderlayout. @See _fixMinFlex in widget.js
	/** @internal */
	override _slidable = false;
	/** @internal */
	override _closable = false;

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
	 * Does nothing: this component can't be hidden.
	 * @param visible - ignored
	 * @returns this widget
	 */
	override setVisible(visible: boolean): this {
		return this;
	}

	/**
	 * Returns nothing: the size is not available in this component. Note that the
	 * method is named `getSizegetSize`, so `getSize` is not defined for the
	 * center region.
	 * @returns `undefined`, always
	 */
	getSizegetSize(): string | undefined { return; }

	/**
	 * Does nothing: the size can't be specified in this component.
	 * @param size - ignored
	 * @returns this widget
	 */
	setSize(size: string): this { return this;}

	/**
	 * Does nothing: the center region has no collapsed margins.
	 * @param cmargins - ignored
	 * @returns this widget
	 */
	override setCmargins(cmargins: string): this {
		return this;
	}

	/**
	 * Does nothing: the center region has no splitter.
	 * @param splittable - ignored
	 * @param opts - ignored
	 * @returns this widget
	 */
	override setSplittable(splittable: boolean, opts?: Record<string, boolean>): this {
		return this;
	}

	/**
	 * Does nothing: the center region cannot be collapsed.
	 * @param open - ignored
	 * @param opts - ignored
	 * @returns this widget
	 */
	override setOpen(open: boolean, opts?: Record<string, boolean>): this {
		return this;
	}

	/**
	 * Does nothing: the center region cannot be collapsed.
	 * @param collapsible - ignored
	 * @param opts - ignored
	 * @returns this widget
	 */
	override setCollapsible(collapsible: boolean, opts?: Record<string, boolean>): this {
		return this;
	}

	/**
	 * Does nothing: the center region cannot be resized by the user.
	 * @param maxsize - ignored
	 * @returns this widget
	 */
	override setMaxsize(maxsize: number): this {
		return this;
	}

	/**
	 * Does nothing: the center region cannot be resized by the user.
	 * @param minsize - ignored
	 * @returns this widget
	 */
	override setMinsize(minsize: number): this {
		return this;
	}

	/**
	 * Does nothing: the center region cannot be collapsed, so cannot slide.
	 * @param slide - ignored
	 * @param opts - ignored
	 * @returns this widget
	 */
	override setSlide(slide: boolean, opts?: Record<string, boolean>): this {
		return this;
	}

	/**
	 * Does nothing: the center region cannot be collapsed, so cannot slide.
	 * @param slidable - ignored
	 * @returns this widget
	 */
	override setSlidable(slidable: boolean): this {
		return this;
	}

	/**
	 * Does nothing: the center region cannot be collapsed.
	 * @param closable - ignored
	 * @param opts - ignored
	 * @returns this widget
	 */
	override setClosable(closable: boolean, opts?: Record<string, boolean>): this {
		return this;
	}

	override doMouseOver_(evt: zk.Event): void { return; }
	override doMouseOut_(evt: zk.Event): void { return; }
	override doClick_(evt: zk.Event): void { return; }

	/**
	 * Returns the position of this region.
	 * @returns the value {@link zul.layout.Borderlayout.CENTER}
	 */
	override getPosition(): string {
		return zul.layout.Borderlayout.CENTER;
	}
}