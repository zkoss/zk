/* Blockquote.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 14:59:00     2005, Created by tomyeh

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
 * The {@code <blockquote>} element: an extended quotation.
 *
 * @author tomyeh
 */
public class Blockquote extends AbstractTag {
	/**
	 * Creates a component for the HTML {@code <blockquote>} element.
	 */
	public Blockquote() {
		super("blockquote");
	}
	/**
	 * Returns the {@code cite} attribute, the URL of the source of the quotation.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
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
