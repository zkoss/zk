/* Foot.java

	Purpose:
		
	Description:
		
	History:
		Fri Jan 19 12:05:37     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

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
 * The footer of a {@link Grid}. Its parent must be a {@link Grid}, and each
 * child must be a {@link Footer}, usually one for each column.
 *
 * <p>Default {@link #getZclass}: "z-foot" (since 3.5.0).
 *
 * @author tomyeh
 */
public class Foot extends XulElement {
	/**
	 * Returns the grid that it belongs to, or null if it has no parent.
	 * It is the same as {@link #getParent}.
	 * @return the grid, or null if it has no parent
	 */
	public Grid getGrid() {
		return (Grid) getParent();
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Grid))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}

	public void beforeChildAdded(Component child, Component refChild) {
		if (!(child instanceof Footer))
			throw new UiException("Unsupported child for foot: " + child);
		super.beforeChildAdded(child, refChild);
	}

	public String getZclass() {
		return _zclass == null ? "z-foot" : _zclass;
	}

	/**
	 * Does nothing.
	 * @deprecated as of release 6.0.0. To control the size of grid components,
	 * use {@link Grid} and {@link Column} instead.
	 */
	@Deprecated
	public void setWidth(String width) {
		// Don't need to remove this method, it's used to override super.setWidth();
	}

	/**
	 * Does nothing.
	 * @deprecated as of release 6.0.0. To control the size of grid components,
	 * use {@link Grid} and {@link Column} instead.
	 */
	@Deprecated
	public void setHflex(String flex) {
		// Don't need to remove this method, it's used to override super.setHflex();
	}

}
