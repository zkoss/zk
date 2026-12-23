/* Listfoot.java

	Purpose:
		
	Description:
		
	History:
		Fri Jan 13 12:42:31     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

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
 * The footer of a {@link Listbox}. Its parent must be a {@link Listbox}, and
 * each child must be a {@link Listfooter}, usually one for each column.
 * A listbox has at most one listfoot.
 *
 * <p>Default {@link #getZclass}: "z-listfoot" (since 5.0.0).
 *
 * @author tomyeh
 */
public class Listfoot extends XulElement {
	/**
	 * Returns the listbox that it belongs to, or null if it has no parent.
	 * It is the same as {@link #getParent}.
	 * @return the listbox, or null if it has no parent
	 */
	public Listbox getListbox() {
		return (Listbox) getParent();
	}

	/**
	 * Does nothing.
	 * @deprecated as of release 6.0.0. To control the size of listbox components,
	 * use {@link Listbox} and {@link Listheader} instead.
	 */
	@Deprecated
	public void setWidth(String width) {
		// Don't need to remove this method, it's used to override super.setWidth();
	}

	/**
	 * Does nothing.
	 * @deprecated as of release 6.0.0. To control the size of listbox components,
	 * use {@link Listbox} and {@link Listheader} instead.
	 */
	@Deprecated
	public void setHflex(String flex) {
		// Don't need to remove this method, it's used to override super.setHflex();
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Listbox))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}

	public void beforeChildAdded(Component child, Component refChild) {
		if (!(child instanceof Listfooter))
			throw new UiException("Unsupported child for listfoot: " + child);
		super.beforeChildAdded(child, refChild);
	}

	public String getZclass() {
		return _zclass == null ? "z-listfoot" : _zclass;
	}
}
