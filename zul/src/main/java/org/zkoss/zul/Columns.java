/* Columns.java

	Purpose:
		
	Description:
		
	History:
		Tue Oct 25 16:00:29     2005, Created by tomyeh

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
import org.zkoss.zul.impl.HeadersElement;

/**
 * The header of a {@link Grid}: it defines the columns of the grid.
 * Its parent must be a {@link Grid}, and each child must be a {@link Column}.
 *
 * <p>Default {@link #getZclass}: "z-columns" (since 3.5.0).
 *
 * @author tomyeh
 */
public class Columns extends HeadersElement {
	private String _mpop = "none";
	private Object _value;
	private boolean _columnshide = true;
	private boolean _columnsgroup = true;

	/**
	 * Returns the grid that it belongs to, or null if it has no parent.
	 * It is the same as {@link #getParent}.
	 * @return the grid, or null if it has no parent
	 */
	public Grid getGrid() {
		return (Grid) getParent();
	}

	/**
	 * Sets whether the header context menu lets the user hide columns.
	 * @param columnshide whether to allow hiding columns
	 * @see #isColumnshide
	 * @since 3.5.0
	 */
	public void setColumnshide(boolean columnshide) {
		if (_columnshide != columnshide) {
			_columnshide = columnshide;
			smartUpdate("columnshide", _columnshide);
		}
	}

	/**
	 * Returns whether the header context menu lets the user hide columns.
	 * It applies only if {@link #getMenupopup()} is "auto" or "auto-keep".
	 *
	 * <p>Default: true.
	 * @return true if the user can hide columns
	 * @since 3.5.0
	 */
	public boolean isColumnshide() {
		return _columnshide;
	}

	/**
	 * Sets whether the header context menu lets the user group the rows by a column.
	 * The group item is available in ZK PE and EE only.
	 * @param columnsgroup whether to allow grouping
	 * @see #isColumnsgroup
	 * @since 3.5.0
	 */
	public void setColumnsgroup(boolean columnsgroup) {
		if (_columnsgroup != columnsgroup) {
			_columnsgroup = columnsgroup;
			smartUpdate("columnsgroup", _columnsgroup);
		}
	}

	/**
	 * Returns whether the header context menu lets the user group the rows by a column.
	 * It applies only if {@link #getMenupopup()} is "auto" or "auto-keep", and only in
	 * ZK PE and EE.
	 *
	 * <p>Default: true.
	 * @return true if the user can group the rows by a column
	 * @since 3.5.0
	 */
	public boolean isColumnsgroup() {
		return _columnsgroup;
	}

	/**
	 * Returns the menu popup ({@link Menupopup}) that appears when the user
	 * clicks the menu button of a column header: the ID of a menupopup, "none",
	 * "auto" or "auto-keep".
	 *
	 * <p>Default: "none".
	 * @return the menu popup setting
	 * @see #setMenupopup(String)
	 * @since 3.5.0
	 */
	public String getMenupopup() {
		return _mpop;
	}

	/**
	 * Sets the menu popup ({@link Menupopup}) that appears when the user
	 * clicks the menu button of a column header.
	 *
	 * <p>Before the popup appears, an onOpen event is sent to it, so you can
	 * change it by listening to onOpen (see {@code OpenEvent.getReference}).
	 *
	 * <p>The ID is looked up in the browser, in the ID space that the column
	 * header belongs to.
	 * @param mpop the ID of a menupopup; "none" for no menu; "auto" to let
	 * the grid create a menu to sort by the column (in each direction whose
	 * sortAscending or sortDescending is not "none"), hide columns
	 * ({@link #setColumnshide}) and, in ZK PE and EE, group by the column
	 * ({@link #setColumnsgroup}); or "auto-keep" for the same menu, which stays
	 * open after the user shows or hides a column.
	 * @see #getMenupopup()
	 * @since 3.5.0
	 */
	public void setMenupopup(String mpop) {
		if (!Objects.equals(_mpop, mpop)) {
			_mpop = mpop;
			smartUpdate("menupopup", mpop);
		}
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		if (!_columnsgroup)
			renderer.render("columnsgroup", false);
		if (!_columnshide)
			renderer.render("columnshide", false);
		if (!"none".equals(_mpop))
			renderer.render("menupopup", _mpop);
	}

	/**
	 * Returns the value of this component. It can be any object you want; it stays on
	 * the server and is not sent to the browser.
	 *
	 * <p>Default: null.
	 * @param <T> the type of the value
	 * @return the value, or null if none
	 * @since 3.6.0
	 */
	@SuppressWarnings("unchecked")
	public <T> T getValue() {
		return (T) _value;
	}

	/**
	 * Sets the value of this component. It can be any object you want.
	 * @param <T> the type of the value
	 * @param value the value
	 * @see #getValue
	 * @since 3.6.0
	 */
	public <T> void setValue(T value) {
		_value = value;
	}

	/**
	 * Does nothing.
	 * @deprecated as of release 6.0.0. To control the size of grid components,
	 * use {@link Grid} and {@link Column} instead.
	 */
	@Deprecated
	public void setWidth(String width) {
		// Don't need to remove this method, it's used to override super.setWidth()
	}

	/**
	 * Does nothing.
	 * @deprecated as of release 6.0.0. To control the size of grid components,
	 * use {@link Grid} and {@link Column} instead.
	 */
	@Deprecated
	public void setHflex(String flex) {
		// Don't need to remove this method, it's used to override super.setHflex()
	}

	public String getZclass() {
		return _zclass == null ? "z-columns" : _zclass;
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Grid))
			throw new UiException("Unsupported parent for columns: " + parent);
		super.beforeParentChanged(parent);
	}

	public void beforeChildAdded(Component child, Component refChild) {
		if (!(child instanceof Column))
			throw new UiException("Unsupported child for columns: " + child);
		super.beforeChildAdded(child, refChild);
	}
}
