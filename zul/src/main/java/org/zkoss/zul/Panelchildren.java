/* Panelchildren.java

	Purpose:

	Description:

	History:
		Jun 10, 2008 11:47:15 AM , Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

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
 * The body of a {@link Panel}: it holds the components shown in the panel.
 * Its parent must be a {@link Panel}.
 *
 * <p>Its size is calculated from the panel, so {@link #setWidth(String)},
 * {@link #setHeight(String)}, {@link #setHflex(String)} and {@link #setVflex(String)}
 * throw {@link UnsupportedOperationException}; set them on the panel instead.
 *
 * <p>Default {@link #getZclass}: "z-panelchildren".
 *
 * @author jumperchen
 * @since 3.5.0
 */
public class Panelchildren extends XulElement {

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Panel))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}

	/**
	 * Unsupported; use {@link Panel#setWidth(String)} instead.
	 * @throws UnsupportedOperationException always
	 */
	public void setWidth(String width) {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Unsupported; use {@link Panel#setHeight(String)} instead.
	 * @throws UnsupportedOperationException always
	 */
	public void setHeight(String height) {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Returns the hflex of the parent panel, or null if it has no parent.
	 */
	public String getHflex() {
		Component parent = getParent();
		return parent == null ? null : ((Panel) parent).getHflex();
	}

	/**
	 * Returns the vflex of the parent panel, or null if it has no parent.
	 */
	public String getVflex() {
		Component parent = getParent();
		return parent == null ? null : ((Panel) parent).getVflex();
	}

	/**
	 * Unsupported; use {@link Panel#setHflex(String)} instead.
	 * @throws UnsupportedOperationException always
	 * @since 6.0.0
	 */
	public void setHflex(String flex) {
		throw new UnsupportedOperationException("readonly");
	}

	/**
	 * Unsupported; use {@link Panel#setVflex(String)} instead.
	 * @throws UnsupportedOperationException always
	 * @since 6.0.0
	 */
	public void setVflex(String flex) {
		throw new UnsupportedOperationException("readonly");
	}

	protected void smartUpdate(String attr, Object value) {
		super.smartUpdate(attr, value); // provides a bridge so it can be called by Panel
	}

	public String getZclass() {
		return _zclass == null ? "z-panelchildren" : _zclass;
	}
}
