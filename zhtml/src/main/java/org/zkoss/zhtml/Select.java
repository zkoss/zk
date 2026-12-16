/* Select.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:04:17     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;

/**
 * The {@code <select>} element: a control that lets the user choose from a list of {@link Option}
 * elements.
 *
 * @author tomyeh
 */
public class Select extends AbstractTag {
	static {
		addClientEvent(Select.class, Events.ON_CHANGE, 0);
	}

	/**
	 * Creates a {@code <select>} element.
	 */
	public Select() {
		super("select");
	}

	/**
	 * Returns whether this control gets the focus when the page is loaded (the {@code autofocus}
	 * attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the attribute is set to {@code true}
	 * @since 8.0.3
	 */
	public boolean isAutofocus() {
		final Boolean b = (Boolean) getDynamicProperty("autofocus");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether this control gets the focus when the page is loaded (the {@code autofocus}
	 * attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param autofocus whether to render the attribute; {@code false} removes it
	 * @see #isAutofocus
	 * @since 8.0.3
	 */
	public void setAutofocus(boolean autofocus) throws WrongValueException {
		setDynamicProperty("autofocus", autofocus ? Boolean.valueOf(autofocus) : null);
	}
	/**
	 * Returns whether the control is disabled (the {@code disabled} attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the attribute is set to {@code true}
	 * @since 8.0.3
	 */
	public boolean isDisabled() {
		final Boolean b = (Boolean) getDynamicProperty("disabled");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether the control is disabled (the {@code disabled} attribute).
	 * @param disabled whether to render the attribute; {@code false} removes it
	 * @see #isDisabled
	 * @since 8.0.3
	 */
	public void setDisabled(boolean disabled) throws WrongValueException {
		setDynamicProperty("disabled", disabled ? Boolean.valueOf(disabled) : null);
	}
	/**
	 * Returns whether the user can select more than one option (the {@code multiple} attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the attribute is set to {@code true}
	 * @since 8.0.3
	 */
	public boolean isMultiple() {
		final Boolean b = (Boolean) getDynamicProperty("multiple");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether the user can select more than one option (the {@code multiple} attribute).
	 * @param multiple whether to render the attribute; {@code false} removes it
	 * @see #isMultiple
	 * @since 8.0.3
	 */
	public void setMultiple(boolean multiple) throws WrongValueException {
		setDynamicProperty("multiple", multiple ? Boolean.valueOf(multiple) : null);
	}
	/**
	 * Returns the {@code name} attribute, the name of the control, submitted with its value as part
	 * of the form data.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getName() {
		return (String) getDynamicProperty("name");
	}

	/**
	 * Sets the {@code name} attribute.
	 * @param name the value, or {@code null} to remove the attribute
	 * @see #getName
	 * @since 8.0.3
	 */
	public void setName(String name) throws WrongValueException {
		setDynamicProperty("name", name);
	}
	/**
	 * Returns whether the user must give a value before the form can be submitted (the
	 * {@code required} attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the attribute is set to {@code true}
	 * @since 8.0.3
	 */
	public boolean isRequired() {
		final Boolean b = (Boolean) getDynamicProperty("required");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether the user must give a value before the form can be submitted (the
	 * {@code required} attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param required whether to render the attribute; {@code false} removes it
	 * @see #isRequired
	 * @since 8.0.3
	 */
	public void setRequired(boolean required) throws WrongValueException {
		setDynamicProperty("required", required ? Boolean.valueOf(required) : null);
	}
	/**
	 * Returns the {@code size} attribute, the number of options visible at once.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public Integer getSize() {
		return (Integer) getDynamicProperty("size");
	}

	/**
	 * Sets the {@code size} attribute.
	 * @param size the value, or {@code null} to remove the attribute
	 * @see #getSize
	 * @since 8.0.3
	 */
	public void setSize(Integer size) throws WrongValueException {
		setDynamicProperty("size", size);
	}

	/**
	 * Returns the {@code form} attribute, the id of the {@code <form>} element this element belongs
	 * to.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public String getForm() {
		return (String) getDynamicProperty("form");
	}

	/**
	 * Sets the {@code form} attribute.
	 * @param form the value, or {@code null} to remove the attribute
	 * @see #getForm
	 * @since 10.0.0
	 */
	public void setForm(String form) throws WrongValueException {
		setDynamicProperty("form", form);
	}

	/**
	 * Returns the widget class, {@code "zhtml.Input"}.
	 *
	 * @since 8.0.0
	 */
	public String getWidgetClass() {
		return "zhtml.Input";
	}

}
