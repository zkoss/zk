/* Colgroup.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 14:59:54     2005, Created by tomyeh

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
 * The {@code <colgroup>} element: a group of columns of a {@link Table}.
 *
 * @author tomyeh
 */
public class Colgroup extends AbstractTag {
	/**
	 * Constructs a {@code <colgroup>} element.
	 */
	public Colgroup() {
		super("colgroup");
	}
	/**
	 * Returns the {@code span} attribute, the number of consecutive columns this element spans.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code span} attribute, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public Integer getSpan() {
		return (Integer) getDynamicProperty("span");
	}

	/**
	 * Sets the {@code span} attribute.
	 * @param span the value, or {@code null} to remove the attribute
	 * @see #getSpan
	 * @since 8.0.3
	 */
	public void setSpan(Integer span) throws WrongValueException {
		setDynamicProperty("span", span);
	}
}
