/* Bandpopup.java

{{IS_NOTE
	Purpose:

	Description:

	History:
		Mon Mar 20 12:31:44     2006, Created by tomyeh
}}IS_NOTE

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.impl.XulElement;

/**
 * The popup of a {@link Bandbox}. Its parent must be a {@link Bandbox}, and it
 * can hold any components, such as a {@link Listbox} to search and pick a value.
 * It is shown and hidden by opening and closing the bandbox
 * ({@link Bandbox#setOpen}), not by {@link #setVisible}.
 *
 * <p>To create the content only when it is needed, listen to the onOpen event of
 * the {@link Bandbox} and create the children of this popup there.
 *
 * <p>Default {@link #getZclass}: "z-bandpopup".
 *
 * @author tomyeh
 */
public class Bandpopup extends XulElement {
	/**
	 * Constructs a popup with no children.
	 */
	public Bandpopup() {
	}

	public String getZclass() {
		return _zclass == null ? "z-bandpopup" : _zclass;
	}

	/**
	 * Does nothing if visible is true; a band popup cannot be hidden this way.
	 * Use {@link Bandbox#setOpen} or {@link Bandbox#close} to close it instead.
	 * @param visible must be true
	 * @return true
	 * @throws UnsupportedOperationException if visible is false
	 */
	public boolean setVisible(boolean visible) {
		if (!visible)
			throw new UnsupportedOperationException("Use Bandbox.setOpen(false) instead");
		return true;
	}

	/**
	 * Checks that the new parent is a {@link Bandbox}.
	 * @throws UiException if parent is neither null nor a {@link Bandbox}
	 */
	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Bandbox))
			throw new UiException("Bandpopup's parent must be Bandbox");
		super.beforeParentChanged(parent);
	}
}
