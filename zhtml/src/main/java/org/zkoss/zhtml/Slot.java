/* Slot.java

	Purpose:
		
	Description:
		
	History:
		12:08 PM 2023/8/23, Created by jumperchen

Copyright (C) 2023 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;
import org.zkoss.zk.ui.WrongValueException;

/**
 * The {@code <slot>} element: a placeholder inside a web component that the light DOM content
 * fills.
 *
 * @author jumperchen
 * @since 10.0.0
 */
public class Slot extends AbstractTag {
	/**
	 * Creates a {@code <slot>} element.
	 */
	public Slot() {
		super("slot");
	}

	/**
	 * Returns the {@code name} attribute, the name of the slot, which elements of the light DOM
	 * refer to by their {@code slot} attribute.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 */
	public String getName() {
		return (String) getDynamicProperty("name");
	}

	/**
	 * Sets the {@code name} attribute.
	 * @param name the value, or {@code null} to remove the attribute
	 * @see #getName
	 */
	public void setName(String name) throws WrongValueException {
		setDynamicProperty("name", name);
	}
}
