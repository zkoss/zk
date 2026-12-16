/* Ol.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 14:53:30     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;
import org.zkoss.zk.ui.WrongValueException;

/**
 * The {@code <ol>} element: an ordered list of {@link Li} items.
 *
 * @author tomyeh
 */
public class Ol extends AbstractTag {
	/** Constructs a {@code <ol>} element. */
	public Ol() {
		super("ol");
	}
	/**
	 * Returns whether the list is numbered in descending order (the {@code reversed} attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the attribute is set
	 * @since 8.0.3
	 */
	public boolean isReversed() {
		final Boolean b = (Boolean) getDynamicProperty("reversed");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether the list is numbered in descending order (the {@code reversed} attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param reversed whether to render the attribute; {@code false} removes it
	 * @see #isReversed
	 * @since 8.0.3
	 */
	public void setReversed(boolean reversed) throws WrongValueException {
		setDynamicProperty("reversed", reversed ? Boolean.valueOf(reversed) : null);
	}
	/**
	 * Returns the {@code start} attribute, the number the first item of the list starts with.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public Integer getStart() {
		return (Integer) getDynamicProperty("start");
	}

	/**
	 * Sets the {@code start} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param start the value, or {@code null} to remove the attribute
	 * @see #getStart
	 * @since 8.0.3
	 */
	public void setStart(Integer start) throws WrongValueException {
		setDynamicProperty("start", start);
	}
	/**
	 * Returns the {@code type} attribute, the numbering type: {@code "1"}, {@code "a"},
	 * {@code "A"}, {@code "i"} or {@code "I"}.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getType() {
		return (String) getDynamicProperty("type");
	}

	/**
	 * Sets the {@code type} attribute.
	 * @param type the value, or {@code null} to remove the attribute
	 * @see #getType
	 * @since 8.0.3
	 */
	public void setType(String type) throws WrongValueException {
		setDynamicProperty("type", type);
	}
}
