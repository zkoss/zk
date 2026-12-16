/* Listgroupfoot.java

	Purpose:
		
	Description:
		
	History:
		2008/5/21 11:23:09 , Created by robbiecheng

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zk.ui.Component;

/**
 * A summary item that ends a {@link Listgroup} in a {@link Listbox}.
 *
 * <p>Available in ZK PE and EE.
 *
 * <p>Default {@link #getZclass}: "z-listgroupfoot" (since 5.0.0).
 *
 * <p>Each {@link Listcell} child gets the CSS class "inner" of this listgroupfoot
 * ({@code z-listgroupfoot-inner} with the default zclass), whatever its sclass.
 *
 * @author robbiecheng
 * @since 3.5.0
 */
public class Listgroupfoot extends Listitem {
	/**
	 * Constructs a listgroupfoot with no label.
	 */
	public Listgroupfoot() {
	}

	/**
	 * Constructs a listgroupfoot with a label.
	 * @param label the label of the first cell
	 */
	public Listgroupfoot(String label) {
		this();
		setLabel(label);
	}

	/**
	 * Constructs a listgroupfoot with a label and a value.
	 * @param <T> the type of the value
	 * @param label the label of the first cell
	 * @param value the value of this listgroupfoot, see {@link #getValue}
	 */
	public <T> Listgroupfoot(String label, T value) {
		this();
		setLabel(label);
		setValue(value);
	}

	/**
	 * Returns the value of the first child if it is a {@link Label}, or null otherwise.
	 * Since the children of a listgroupfoot are {@link Listcell}s, it returns null;
	 * to read the label of the first cell, call {@link Listcell#getLabel} on it.
	 */
	@Override
	public String getLabel() {
		final Component cell = getFirstChild();
		return cell instanceof Label ? ((Label) cell).getValue() : null;
	}

	/**
	 * Sets the label of the first {@link Listcell}, creating the cell if there is none.
	 * @param label the label
	 */
	@Override
	public void setLabel(String label) {
		autoFirstCell0().setLabel(label);
	}

	@Override
	public String getZclass() {
		return _zclass == null ? "z-listgroupfoot" : _zclass;
	}

	private Listcell autoFirstCell0() {
		Listcell cell = (Listcell) getFirstChild();
		if (cell == null) {
			cell = new Listcell();
			cell.applyProperties();
			cell.setParent(this);
		}
		return cell;
	}
}
