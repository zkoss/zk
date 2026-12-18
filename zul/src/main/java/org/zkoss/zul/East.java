/* East.java

	Purpose:
		
	Description:
		
	History:
		Feb 10, 2009 4:20:42 PM , Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

/**
 * The east region of a {@link Borderlayout}, placed at the right and spanning
 * the height between the north and south regions. Its size is its width
 * ({@link #setSize}).
 *
 * <p>Default {@link #getZclass}: "z-east" (since 3.5.0).
 *
 * <p>Default {@link #getCmargins}: "0,3,3,0".
 * @author jumperchen
 * @since 5.0.0
 */
public class East extends LayoutRegion {
	/**
	 * Constructs an east region.
	 */
	public East() {
	}

	/**
	 * Returns {@link Borderlayout#EAST}.
	 */
	public String getPosition() {
		return Borderlayout.EAST;
	}

	/**
	 * Unsupported: the height of this region is determined by the border layout
	 * and the other regions.
	 * @throws UnsupportedOperationException always
	 */
	public void setHeight(String height) {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Returns the size of this region, the same as {@link #getWidth()}.
	 * <p>Default: null, which leaves the size to the content of the region and CSS.
	 */
	public String getSize() {
		return getWidth();
	}

	/**
	 * Sets the size of this region, the same as {@link #setWidth(String)}.
	 * @param size the width, such as "100px" or "20%"
	 * @see #getSize
	 */
	public void setSize(String size) {
		setWidth(size);
	}

	/** Returns the default collapsed margin ([0, 3, 3, 0]).
	 * @since 5.0.5
	 */
	protected int[] getDefaultCmargins() {
		return new int[] { 0, 3, 3, 0 };
	}
}
