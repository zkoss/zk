/* Tabpanels.java

	Purpose:
		
	Description:
		
	History:
		Tue Jul 12 10:43:08     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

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
 * The container of the tab panels ({@link Tabpanel}) of a {@link Tabbox}.
 * Its parent must be a {@link Tabbox}, and its children must be {@link Tabpanel}.
 *
 * <p>Default {@link #getZclass}: "z-tabpanels" (since 3.5.0).
 * @author tomyeh
 */
public class Tabpanels extends XulElement {
	/**
	 * Constructs a tabpanels.
	 */
	public Tabpanels() {
	}

	/** Returns the tabbox that owns this component, or null if it has no parent.
	 * <p>It is the same as {@link #getParent}.
	 * @return the tabbox, or null if there is no parent
	 */
	public Tabbox getTabbox() {
		return (Tabbox) getParent();
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Tabbox))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}

	public void beforeChildAdded(Component child, Component refChild) {
		if (!(child instanceof Tabpanel))
			throw new UiException("Unsupported child for tabpanels: " + child);
		super.beforeChildAdded(child, refChild);
	}

	/** Returns the style class.
	 * <p>Default: "z-tabpanels".
	 * @since 3.5.0
	 */
	public String getZclass() {
		return _zclass == null ? "z-tabpanels" : _zclass;
	}
}
