/* Output.java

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
 * The {@code <output>} element: the result of a calculation or of a user action.
 *
 * @author jameschu
 */
public class Output extends AbstractTag {
	/** Constructs a {@code <output>} element. */
	public Output() {
		super("output");
	}

	/**
	 * Returns the {@code for} attribute, the ids of the elements that contributed to the result,
	 * separated by spaces.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public String getFor() {
		return (String) getDynamicProperty("for");
	}

	/**
	 * Sets the {@code for} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param propFor the value, or {@code null} to remove the attribute
	 * @see #getFor
	 * @since 8.5.1
	 */
	public void setFor(String propFor) throws WrongValueException {
		setDynamicProperty("for", propFor);
	}
	/**
	 * Returns the {@code form} attribute, the id of the {@code <form>} element this element belongs
	 * to.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public String getForm() {
		return (String) getDynamicProperty("form");
	}

	/**
	 * Sets the {@code form} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param form the value, or {@code null} to remove the attribute
	 * @see #getForm
	 * @since 8.5.1
	 */
	public void setForm(String form) throws WrongValueException {
		setDynamicProperty("form", form);
	}
	/**
	 * Returns the {@code name} attribute, the name of the element.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public String getName() {
		return (String) getDynamicProperty("name");
	}

	/**
	 * Sets the {@code name} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param name the value, or {@code null} to remove the attribute
	 * @see #getName
	 * @since 8.5.1
	 */
	public void setName(String name) throws WrongValueException {
		setDynamicProperty("name", name);
	}
}
