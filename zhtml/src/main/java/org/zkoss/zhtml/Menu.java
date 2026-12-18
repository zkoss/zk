/* Menu.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:22:56     2005, Created by tomyeh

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
 * The {@code <menu>} element: a list of commands, such as the items of a toolbar.
 *
 * @author tomyeh
 */
public class Menu extends AbstractTag {
	/** Constructs a {@code <menu>} element. */
	public Menu() {
		super("menu");
	}
	/**
	 * Returns the {@code label} attribute, which HTML 5.1 defined as the label of a submenu.
	 * Current HTML no longer defines it, so browsers ignore it.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getLabel() {
		return (String) getDynamicProperty("label");
	}

	/**
	 * Sets the {@code label} attribute.
	 * <p>The attribute is rendered as is, but browsers ignore it.
	 * @param label the value, or {@code null} to remove the attribute
	 * @see #getLabel
	 * @since 8.0.3
	 */
	public void setLabel(String label) throws WrongValueException {
		setDynamicProperty("label", label);
	}
	/**
	 * Returns the {@code type} attribute, which HTML 5.1 defined as the kind of menu:
	 * {@code "context"} or {@code "toolbar"}. Current HTML no longer defines it, so browsers
	 * ignore it.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getType() {
		return (String) getDynamicProperty("type");
	}

	/**
	 * Sets the {@code type} attribute.
	 * <p>The attribute is rendered as is, but browsers ignore it.
	 * @param type the value, or {@code null} to remove the attribute
	 * @see #getType
	 * @since 8.0.3
	 */
	public void setType(String type) throws WrongValueException {
		setDynamicProperty("type", type);
	}
}
