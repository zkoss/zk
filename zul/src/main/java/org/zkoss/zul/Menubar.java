/* Menubar.java

	Purpose:
		
	Description:
		
	History:
		Thu Sep 22 10:34:31     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zul.impl.XulElement;

/**
 * A container that usually contains menu elements.
 * Only {@link Menu}, {@link Menuitem} and {@link Menuseparator} are allowed as
 * children.
 *
 * <p>Default {@link #getZclass}: z-menubar
 *
 * @author tomyeh
 */
public class Menubar extends XulElement {
	private boolean _autodrop;
	private String _orient = "horizontal";
	private boolean _scrollable = false;

	/** Creates a horizontal menubar.
	 */
	public Menubar() {
	}

	/** Creates a menubar with the specified orient.
	 * @param orient either horizontal or vertical
	 * @throws WrongValueException if {@code orient} is null or neither of the two
	 * values
	 */
	public Menubar(String orient) {
		this();
		setOrient(orient);
	}

	/** Returns the orient.
	 * <p>Default: "horizontal".
	 * @return "horizontal" or "vertical"
	 * @see #setOrient
	 */
	public String getOrient() {
		return _orient;
	}

	/** Sets the orient.
	 * <p>If the value is changed, it is sent to the client with {@link #smartUpdate}.
	 * @param orient either horizontal or vertical
	 * @throws WrongValueException if {@code orient} is null or neither of the two
	 * values
	 * @see #getOrient
	 */
	public void setOrient(String orient) throws WrongValueException {
		if (!"horizontal".equals(orient) && !"vertical".equals(orient))
			throw new WrongValueException("orient cannot be " + orient);

		if (!Objects.equals(_orient, orient)) {
			_orient = orient;
			smartUpdate("orient", _orient);
		}
	}

	/**
	 * Returns whether it is a horizontal menubar.
	 * @return whether the orient is "horizontal"
	 * @since 3.6.3
	 */
	public boolean isHorizontal() {
		return "horizontal".equals(getOrient());
	}

	/**
	 * Returns whether it is a vertical menubar.
	 * @return whether the orient is "vertical"
	 * @since 3.6.3
	 */
	public boolean isVertical() {
		return "vertical".equals(getOrient());
	}

	/**
	 * Returns whether the menubar scrolling is enabled.
	 * <p>Default: false.
	 * <p>The client uses the scrolling only if the menubar is horizontal.
	 * @return whether the scrolling is enabled
	 * @see #setScrollable
	 * @since 3.6.3
	 */
	public boolean isScrollable() {
		return _scrollable;
	}

	/**
	 * Sets whether to enable the menubar scrolling
	 * When enable, if menubar is shorter than total width of menu, left,right arrow will appear.
	 * <p>It applies to a horizontal menubar only: the call is ignored (and the
	 * value is not kept) while the orient is "vertical".
	 * If the value is changed, it is sent to the client with {@link #smartUpdate}.
	 * @param scrollable whether to enable the scrolling
	 * @see #isScrollable
	 * @since 3.6.3
	 */
	public void setScrollable(boolean scrollable) {
		if (isHorizontal() && _scrollable != scrollable) {
			_scrollable = scrollable;
			smartUpdate("scrollable", scrollable);
		}
	}

	/** Returns whether to automatically drop down menus if user moves mouse
	 * over it.
	 * <p>Default: false.
	 * @return whether the menus drop down automatically
	 * @see #setAutodrop
	 */
	public boolean isAutodrop() {
		return _autodrop;
	}

	/** Sets whether to automatically drop down menus if user moves mouse
	 * over it.
	 * Only effect on the topmost menu.
	 * If the value is changed, it is sent to the client with {@link #smartUpdate}.
	 * @param autodrop whether the menus drop down automatically
	 * @see #isAutodrop
	 */
	public void setAutodrop(boolean autodrop) {
		if (_autodrop != autodrop) {
			_autodrop = autodrop;
			smartUpdate("autodrop", autodrop);
		}
	}

	public String getZclass() {
		return _zclass == null ? "z-menubar" : _zclass;
	}

	public void beforeChildAdded(Component child, Component refChild) {
		if (!(child instanceof Menu) && !(child instanceof Menuitem) && !(child instanceof Menuseparator))
			throw new UiException("Unsupported child for menubar: " + child);
		super.beforeChildAdded(child, refChild);
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "autodrop", _autodrop);
		if ("vertical".equals(getOrient()))
			render(renderer, "orient", _orient);
		if (isHorizontal() && _scrollable)
			render(renderer, "scrollable", _scrollable);

	}

}
