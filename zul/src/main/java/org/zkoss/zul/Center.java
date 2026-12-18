/* Center.java

	Purpose:
		
	Description:
		
	History:
		Feb 10, 2009 4:21:34 PM , Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

/**
 * The center region of a {@link Borderlayout}: it takes the space left by the
 * other regions, so it cannot be sized, split, collapsed or hidden.
 *
 * <p>The following methods throw {@link UnsupportedOperationException}:
 * {@link #setCmargins(String)}, {@link #setSplittable(boolean)},
 * {@link #setOpen(boolean)}, {@link #setCollapsible(boolean)}, {@link #setMaxsize(int)},
 * {@link #setMinsize(int)}, {@link #setHeight(String)},
 * {@link #setWidth(String)}, {@link #getSize()}, {@link #setSize(String)},
 * {@link #setSlide(boolean)}, {@link #setSlidable(boolean)}, {@link #setClosable(boolean)}
 * and {@link #setVisible(boolean)}.
 *
 * <p>Default {@link #getZclass}: "z-center".
 * @author jumperchen
 * @since 5.0.0
 */
public class Center extends LayoutRegion {

	/**
	 * Constructs a center region.
	 */
	public Center() {
	}

	public String getZclass() {
		return _zclass == null ? "z-center" : _zclass;
	}

	/**
	 * Unsupported: the center region has no collapsed margins.
	 * @throws UnsupportedOperationException always
	 */
	public void setCmargins(String cmargins) {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Unsupported: the center region has no splitter.
	 * @throws UnsupportedOperationException always
	 */
	public void setSplittable(boolean splittable) {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Unsupported: the center region cannot be collapsed.
	 * @throws UnsupportedOperationException always
	 */
	public void setOpen(boolean open) {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Unsupported: the center region cannot be collapsed.
	 * @throws UnsupportedOperationException always
	 */
	public void setCollapsible(boolean collapsible) {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Unsupported: the center region cannot be resized by the user.
	 * @throws UnsupportedOperationException always
	 */
	public void setMaxsize(int maxsize) {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Unsupported: the center region cannot be resized by the user.
	 * @throws UnsupportedOperationException always
	 */
	public void setMinsize(int minsize) {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Returns {@link Borderlayout#CENTER}.
	 */
	public String getPosition() {
		return Borderlayout.CENTER;
	}

	/**
	 * Unsupported: the height of the center region is determined by the
	 * border layout and the other regions.
	 * @throws UnsupportedOperationException always
	 */
	public void setHeight(String height) {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Unsupported: the width of the center region is determined by the
	 * border layout and the other regions.
	 * @throws UnsupportedOperationException always
	 */
	public void setWidth(String width) {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Unsupported: the center region cannot be hidden.
	 * @throws UnsupportedOperationException always
	 */
	public boolean setVisible(boolean visible) {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Unsupported: the center region has no size of its own.
	 * @throws UnsupportedOperationException always
	 */
	public String getSize() {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Unsupported: the center region has no size of its own.
	 * @throws UnsupportedOperationException always
	 */
	public void setSize(String size) {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Unsupported: the center region cannot slide.
	 * @throws UnsupportedOperationException always
	 */
	public void setSlide(boolean slide) {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Unsupported: the center region cannot slide.
	 * @throws UnsupportedOperationException always
	 */
	public void setSlidable(boolean slidable) {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Unsupported: the center region cannot be collapsed.
	 * @throws UnsupportedOperationException always
	 */
	public void setClosable(boolean closable) {
		throw new UnsupportedOperationException("readonly");
	}

	/** Returns the default collapsed margin ([3, 3, 3, 3]).
	 * @since 5.0.5
	 */
	protected int[] getDefaultCmargins() {
		return new int[] { 3, 3, 3, 3 };
	}
}
