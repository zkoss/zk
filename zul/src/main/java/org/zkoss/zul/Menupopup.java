/* Menupopup.java

	Purpose:
		
	Description:
		
	History:
		Thu Sep 22 10:58:18     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.List;

import org.zkoss.zk.au.out.AuInvoke;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.ext.Disable;

/**
 * A container used to display menus. It is usually placed inside a
 * {@link Menu}. Only {@link Menuitem}, {@link Menuseparator} and {@link Menu}
 * are allowed as children.
 *
 * <p>Supported event: onOpen.<br/>
 * Note: to have better performance, onOpen is sent only if
 * non-deferrable event listener is registered
 * (see {@link org.zkoss.zk.ui.event.Deferrable}).
 *
 * <p>To load the content dynamically, you can listen to the onOpen event,
 * and then create menuitem when {@link org.zkoss.zk.ui.event.OpenEvent#isOpen}
 * is true.
 *
 * <p>Default {@link #getZclass}: z-menupopup. (since 3.5.0)
 *
 * @author tomyeh
 */
public class Menupopup extends Popup {
	public String getZclass() {
		return _zclass == null ? "z-menupopup" : _zclass;
	}

	public void beforeChildAdded(Component child, Component refChild) {
		if (!(child instanceof Menuitem) && !(child instanceof Menuseparator) && !(child instanceof Menu))
			throw new UiException("Unsupported child for menupopup: " + child);
		super.beforeChildAdded(child, refChild);
	}

	/**
	 * Sets the current active item in this menupopup.
	 *
	 * <p>The request is sent to the client as an AU response, which highlights the
	 * item. The client ignores the request if the item is not eligible to be
	 * active at the client when the response arrives.
	 *
	 * @param childIndex the index of menupopup children
	 * @throws WrongValueException if {@code childIndex} is out of bound, or the
	 * child at the index is neither a {@link Menuitem} nor a {@link Menu}
	 * @throws UiException if the child at the index is disabled or invisible
	 * @since 8.6.0
	 */
	public void setActive(int childIndex) {
		List<Component> children = getChildren();
		int nChild = children.size();
		if (childIndex < 0 || childIndex >= nChild)
			throw new WrongValueException("Out of bound: " + childIndex + " while size=" + nChild);

		Component child = children.get(childIndex);
		if (!(child instanceof Menuitem) && !(child instanceof Menu))
			throw new WrongValueException("Unsupported child for setActive: " + child);
		if (((Disable) child).isDisabled() || !child.isVisible())
			throw new UiException("Set active on disabled or invisible child: " + child);

		response("menupopup", new AuInvoke(this, "setActive", childIndex));
	}
}
