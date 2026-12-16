/* Li.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 14:53:39     2005, Created by tomyeh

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
 * The {@code <li>} element: an item of a list, such as {@link Ul}, {@link Ol} or {@link Menu}.
 *
 * @author tomyeh
 */
public class Li extends AbstractTag {
	/** Constructs a {@code <li>} element. */
	public Li() {
		super("li");
	}
	/**
	 * Returns the {@code value} attribute, the ordinal number of this item in an ordered list.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getValue() {
		return (String) getDynamicProperty("value");
	}

	/**
	 * Sets the {@code value} attribute.
	 * @param value the value, or {@code null} to remove the attribute
	 * @see #getValue
	 * @since 8.0.3
	 */
	public void setValue(String value) throws WrongValueException {
		setDynamicProperty("value", value);
	}
}
