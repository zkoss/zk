/* Auxhead.java

	Purpose:
		
	Description:
		
	History:
		Wed Oct 24 09:55:47     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.impl.MeshElement;
import org.zkoss.zul.impl.XulElement;

/**
 * A row of auxiliary headers ({@link Auxheader}) of a {@link Grid},
 * {@link Listbox} or {@link Tree}. Auxiliary headers are shown above or below the
 * main headers, and each can span several columns or rows, for example to group
 * the columns under a common title. Each child must be an {@link Auxheader}.
 *
 * <p>Default {@link #getZclass}: "z-auxhead" (since 3.5.0).
 *
 * @since 3.0.0
 * @author tomyeh
 */
public class Auxhead extends XulElement {
	/**
	 * Constructs an auxhead.
	 */
	public Auxhead() {
	}

	public String getZclass() {
		return _zclass == null ? "z-auxhead" : _zclass;
	}

	public void beforeChildAdded(Component child, Component refChild) {
		if (!(child instanceof Auxheader))
			throw new UiException("Unsupported child: " + child);
		super.beforeChildAdded(child, refChild);
	}

	public void beforeParentChanged(Component parent) {
		super.beforeParentChanged(parent);
		String cssFlexAutoDisabledCountAttr = MeshElement.CSS_FLEX_AUTO_DISABLED_COUNT;
		if (parent != null) {
			Integer cssFlexAutoDisabledCount = (Integer) parent.getAttribute(cssFlexAutoDisabledCountAttr);
			if (cssFlexAutoDisabledCount == null) {
				parent.setAttribute(cssFlexAutoDisabledCountAttr, 1);
				parent.invalidate();
			} else {
				parent.setAttribute(cssFlexAutoDisabledCountAttr, ++cssFlexAutoDisabledCount);
			}
		}
		Component oldParent = this.getParent();
		if (oldParent != null) {
			Integer oldParentCssFlexAutoDisabledCount = (Integer) oldParent.getAttribute(cssFlexAutoDisabledCountAttr);
			if (oldParentCssFlexAutoDisabledCount == 1) {
				oldParent.removeAttribute(cssFlexAutoDisabledCountAttr);
				oldParent.invalidate();
			} else {
				oldParent.setAttribute(cssFlexAutoDisabledCountAttr, --oldParentCssFlexAutoDisabledCount);
			}
		}
	}
}
