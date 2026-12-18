/* Absolutechildren.java

	Purpose:
		
	Description:
		
	History:
		Mon Oct  3 11:05:38 TST 2011, Created by jumperchen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.impl.XulElement;

/**
 * A container of any components that is positioned absolutely inside its parent,
 * which must be an {@link Absolutelayout}, at the offsets {@link #getX} and
 * {@link #getY}.
 *
 * <p>Default {@link #getZclass}: "z-absolutechildren".
 *
 * @author ashish
 * @since 6.0.0
 */
public class Absolutechildren extends XulElement {

	private int _x;
	private int _y;

	/**
	 * Sets the horizontal offset, in pixels, from the left edge of the parent.
	 * @param x the x position in pixels
	 * @see #getX
	 */
	public void setX(int x) {
		if (_x != x) {
			_x = x;
			smartUpdate("x", _x);
		}
	}

	/**
	 * Sets the vertical offset, in pixels, from the top edge of the parent.
	 * @param y the y position in pixels
	 * @see #getY
	 */
	public void setY(int y) {
		if (_y != y) {
			_y = y;
			smartUpdate("y", _y);
		}
	}

	/**
	 * Returns the horizontal offset, in pixels, from the left edge of the parent
	 * {@link Absolutelayout}.
	 * <p>Default: 0.
	 * @return the horizontal offset in pixels
	 * @see #setX
	 */
	public int getX() {
		return _x;
	}

	/**
	 * Returns the vertical offset, in pixels, from the top edge of the parent
	 * {@link Absolutelayout}.
	 * <p>Default: 0.
	 * @return the vertical offset in pixels
	 * @see #setY
	 */
	public int getY() {
		return _y;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		if (_x != 0)
			render(renderer, "x", _x);
		if (_y != 0)
			render(renderer, "y", _y);
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Absolutelayout))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}

	public String getZclass() {
		return (this._zclass != null ? this._zclass : "z-absolutechildren");
	}
}