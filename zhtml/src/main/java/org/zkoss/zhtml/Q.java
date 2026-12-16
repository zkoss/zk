/* Q.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:30:27     2005, Created by tomyeh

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
 * The {@code <q>} element: a short inline quotation.
 *
 * @author tomyeh
 */
public class Q extends AbstractTag {
	/** Constructs a {@code <q>} element. */
	public Q() {
		super("q");
	}
	/**
	 * Returns the {@code cite} attribute, the URL of the source of the quotation.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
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
}
