/* Label.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:03:03     2005, Created by tomyeh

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
 * The {@code <label>} element: the caption of a form control.
 *
 * @author tomyeh
 */
public class Label extends AbstractTag {
	/**
	 * Constructs the {@code <label>} element.
	 */
	public Label() {
		super("label");
	}
	/**
	 * Returns the {@code for} attribute, the id of the form control this label describes.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getFor() {
		return (String) getDynamicProperty("for");
	}

	/**
	 * Sets the {@code for} attribute.
	 * @param forValue the value, or {@code null} to remove the attribute
	 * @see #getFor
	 * @since 8.0.3
	 */
	public void setFor(String forValue) throws WrongValueException {
		setDynamicProperty("for", forValue);
	}
}
