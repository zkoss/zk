/* Time.java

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
 * The {@code <time>} element: a date or time, with a machine-readable form in the {@code datetime}
 * attribute.
 *
 * @author jameschu
 */
public class Time extends AbstractTag {
	/**
	 * Creates a {@code <time>} element.
	 */
	public Time() {
		super("time");
	}

	/**
	 * Returns the {@code datetime} attribute, the date or time of the content, in a
	 * machine-readable format.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public String getDatetime() {
		return (String) getDynamicProperty("datetime");
	}

	/**
	 * Sets the {@code datetime} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param datetime the value, or {@code null} to remove the attribute
	 * @see #getDatetime
	 * @since 8.5.1
	 */
	public void setDatetime(String datetime) throws WrongValueException {
		setDynamicProperty("datetime", datetime);
	}

}
