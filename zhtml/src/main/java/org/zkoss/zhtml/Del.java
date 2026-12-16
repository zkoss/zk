/* Del.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:20:29     2005, Created by tomyeh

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
 * The {@code <del>} element: text removed from the document.
 *
 * @author tomyeh
 */
public class Del extends AbstractTag {
	/**
	 * Constructs a {@code <del>} element.
	 */
	public Del() {
		super("del");
	}
	/**
	 * Returns the {@code cite} attribute, the URL of a document that explains the deletion.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code cite} attribute, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getCite() {
		return (String) getDynamicProperty("cite");
	}

	/**
	 * Sets the {@code cite} attribute.
	 * @param cite the value, or {@code null} to remove the attribute
	 * @see #getCite
	 * @since 8.0.3
	 */
	public void setCite(String cite) throws WrongValueException {
		setDynamicProperty("cite", cite);
	}
	/**
	 * Returns the {@code datetime} attribute, the date and time of the deletion, in a
	 * machine-readable format.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code datetime} attribute, or {@code null} if it is not
	 * set
	 * @since 8.0.3
	 */
	public String getDatetime() {
		return (String) getDynamicProperty("datetime");
	}

	/**
	 * Sets the {@code datetime} attribute.
	 * @param datetime the value, or {@code null} to remove the attribute
	 * @see #getDatetime
	 * @since 8.0.3
	 */
	public void setDatetime(String datetime) throws WrongValueException {
		setDynamicProperty("datetime", datetime);
	}
}
