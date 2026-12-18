/* Option.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:04:11     2005, Created by tomyeh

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
 * The {@code <option>} element: an item of a {@link Select}, an {@link Optgroup} or a
 * {@link Datalist}.
 *
 * @author tomyeh
 */
public class Option extends AbstractTag {
	/** Constructs a {@code <option>} element. */
	public Option() {
		super("option");
	}
	/**
	 * Returns whether this option is disabled (the {@code disabled} attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the attribute is set
	 * @since 8.0.3
	 */
	public boolean isDisabled() {
		final Boolean b = (Boolean) getDynamicProperty("disabled");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether this option is disabled (the {@code disabled} attribute).
	 * @param disabled whether to render the attribute; {@code false} removes it
	 * @see #isDisabled
	 * @since 8.0.3
	 */
	public void setDisabled(boolean disabled) throws WrongValueException {
		setDynamicProperty("disabled", disabled ? Boolean.valueOf(disabled) : null);
	}
	/**
	 * Returns the {@code label} attribute, the text shown for the option; the content of the
	 * element is used if not set.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getLabel() {
		return (String) getDynamicProperty("label");
	}

	/**
	 * Sets the {@code label} attribute.
	 * @param label the value, or {@code null} to remove the attribute
	 * @see #getLabel
	 * @since 8.0.3
	 */
	public void setLabel(String label) throws WrongValueException {
		setDynamicProperty("label", label);
	}
	/**
	 * Returns whether the option is initially selected (the {@code selected} attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the attribute is set
	 * @since 8.0.3
	 */
	public boolean isSelected() {
		final Boolean b = (Boolean) getDynamicProperty("selected");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether the option is initially selected (the {@code selected} attribute).
	 * @param selected whether to render the attribute; {@code false} removes it
	 * @see #isSelected
	 * @since 8.0.3
	 */
	public void setSelected(boolean selected) throws WrongValueException {
		setDynamicProperty("selected", selected ? Boolean.valueOf(selected) : null);
	}
	/**
	 * Returns the {@code value} attribute, the value submitted when this option is selected; the
	 * text of the option is used if not set.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getValue() {
		return (String) getDynamicProperty("value");
	}

	/**
	 * Sets the {@code value} attribute.
	 * @param value the value, or {@code null} to remove the attribute
	 * @see #getValue
	 * @since 8.0.3
	 */
	public void setValue(String value) throws WrongValueException {
		setDynamicProperty("value", value);
	}
}
