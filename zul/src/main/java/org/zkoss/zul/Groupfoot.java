/* Groupfoot.java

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
import org.zkoss.zk.ui.UiException;

/**
 * A summary row that ends a {@link Group} in a {@link Grid}.
 *
 * <p>Available in ZK PE and EE.
 *
 * <p>Default {@link #getZclass}: "z-groupfoot" (since 5.0.0).
 *
 * <p>Each child other than a {@link Cell} is wrapped in
 * {@code td.z-groupfoot-inner > div.z-groupfoot-content} (with the default zclass), which carries the
 * group-cell style; override it with CSS, since the child's sclass does not reach the wrapper.
 *
 * @author robbiecheng
 * @since 3.5.0
 */
public class Groupfoot extends Row {
	/**
	 * Constructs a groupfoot with no label.
	 */
	public Groupfoot() {
	}

	/**
	 * Constructs a groupfoot with a label.
	 * @param label the text of the label
	 */
	public Groupfoot(String label) {
		this();
		setLabel(label);
	}

	/**
	 * Constructs a groupfoot with a label and a value.
	 * @param <T> the type of the value
	 * @param label the text of the label
	 * @param value the value of this groupfoot, see {@link #getValue}
	 */
	public <T> Groupfoot(String label, T value) {
		this();
		setLabel(label);
		setValue(value);
	}

	/**
	 * Returns the value of the {@link Label} in the first cell of this groupfoot, or null
	 * if the first cell is neither a label nor a {@link Cell} whose first child is a label.
	 * @return the label, or null if there is none
	 */
	public String getLabel() {
		final Component cell = getFirstChild();
		if (cell != null) {
			if (cell instanceof Label)
				return ((Label) cell).getValue();
			else if (cell instanceof Cell) {
				final Component child = cell.getFirstChild();
				return child instanceof Label ? ((Label) child).getValue() : null;
			}
		}
		return null;
	}

	/**
	 * Sets the value of the {@link Label} that is the first child of this groupfoot,
	 * appending a new label if this groupfoot has no child.
	 *
	 * <p>If the first child is a {@link Cell}, the label is not put in the cell:
	 * the first child of the cell, if it is a label, is moved to the end of this groupfoot;
	 * otherwise a new label is appended. Either way, {@link #getLabel} reads the
	 * cell and does not find this label.
	 * @param label the text of the label
	 * @throws UiException if the first child is neither a {@link Label} nor a {@link Cell}
	 * @see #getLabel
	 */
	public void setLabel(String label) {
		autoFirstCell().setValue(label);
	}

	public String getZclass() {
		return _zclass == null ? "z-groupfoot" : _zclass;
	}

	private Label autoFirstCell() {
		Component cell = getFirstChild();
		if (cell == null || cell instanceof Label || cell instanceof Cell) {
			if (cell == null)
				cell = new Label();
			if (cell instanceof Cell) {
				final Component child = cell.getFirstChild();
				if (child != null && child instanceof Label)
					cell = child;
				else
					cell = new Label();
			}
			cell.applyProperties();
			cell.setParent(this);
			return (Label) cell;
		}
		throw new UiException("Unsupported child for setLabel: " + cell);
	}
}
