/* South.java

	Purpose:
		
	Description:
		
	History:
		Feb 10, 2009 4:21:53 PM , Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

/**
 * The south region of a {@link Borderlayout}, placed at the bottom and spanning
 * the full width of the layout. Its size is its height ({@link #setSize}).
 *
 * <p>Default {@link #getZclass}: "z-south" (since 3.5.0).
 *
 * <p>Default {@link #getCmargins}: "3,0,0,3".
 * @author jumperchen
 * @since 5.0.0
 */
public class South extends LayoutRegion {
	/**
	 * Constructs a south region.
	 */
	public South() {
	}

	/**
	 * Returns {@link Borderlayout#SOUTH}.
	 */
	public String getPosition() {
		return Borderlayout.SOUTH;
	}

	/**
	 * Unsupported: the width of this region is determined by the border layout
	 * and the other regions.
	 * @throws UnsupportedOperationException always
	 */
	public void setWidth(String width) {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Returns the size of this region, the same as {@link #getHeight()}.
	 * <p>Default: null, which leaves the size to the content of the region and CSS.
	 */
	public String getSize() {
		return getHeight();
	}

	/**
	 * Sets the size of this region, the same as {@link #setHeight(String)}.
	 * @param size the height, such as "100px" or "20%"
	 * @see #getSize
	 */
	public void setSize(String size) {
		setHeight(size);
	}

	/** Returns the default collapsed margin ([3, 0, 0, 3]).
	 * @since 5.0.5
	 */

	protected int[] getDefaultCmargins() {
		return new int[] { 3, 0, 0, 3 };
	}
}