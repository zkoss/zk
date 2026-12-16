/* Data.java

	Purpose:
		
	Description:
		
	History:
		Tue Nov 14 10:19:42 2017, Created by jameschu

Copyright (C) 2017 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;
import org.zkoss.zk.ui.WrongValueException;

/**
 * The {@code <data>} element: content with a machine-readable value.
 *
 * @author jameschu
 */
public class Data extends AbstractTag {
	/**
	 * Constructs a {@code <data>} element.
	 */
	public Data() {
		super("data");
	}

	/**
	 * Returns the {@code value} attribute, the machine-readable form of the content.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code value} attribute, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public String getValue() {
		return (String) getDynamicProperty("value");
	}

	/**
	 * Sets the {@code value} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param value the value, or {@code null} to remove the attribute
	 * @see #getValue
	 * @since 8.5.1
	 */
	public void setValue(String value) throws WrongValueException {
		setDynamicProperty("value", value);
	}

}
