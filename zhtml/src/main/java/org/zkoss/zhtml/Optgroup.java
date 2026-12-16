/* Optgroup.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:04:02     2005, Created by tomyeh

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
 * The {@code <optgroup>} element: a group of {@link Option} elements in a {@link Select}.
 *
 * @author tomyeh
 */
public class Optgroup extends AbstractTag {
	/** Constructs a {@code <optgroup>} element. */
	public Optgroup() {
		super("optgroup");
	}
	/**
	 * Returns whether the options of this group are disabled (the {@code disabled} attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the attribute is set
	 * @since 8.0.3
	 */
	public boolean isDisabled() {
		final Boolean b = (Boolean) getDynamicProperty("disabled");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether the options of this group are disabled (the {@code disabled} attribute).
	 * @param disabled whether to render the attribute; {@code false} removes it
	 * @see #isDisabled
	 * @since 8.0.3
	 */
	public void setDisabled(boolean disabled) throws WrongValueException {
		setDynamicProperty("disabled", disabled ? Boolean.valueOf(disabled) : null);
	}
	/**
	 * Returns the {@code label} attribute, the name of the group of options.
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
}
