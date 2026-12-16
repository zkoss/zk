/* Fieldset.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:01:13     2005, Created by tomyeh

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
 * The {@code <fieldset>} element: a group of controls and labels in a form, optionally captioned by
 * a {@link Legend}.
 *
 * @author tomyeh
 */
public class Fieldset extends AbstractTag {
	/**
	 * Constructs a {@code <fieldset>} element.
	 */
	public Fieldset() {
		super("fieldset");
	}
	/**
	 * Returns whether the controls of this group are disabled (the {@code disabled} attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the {@code disabled} attribute is set to {@code true},
	 * otherwise {@code false}
	 * @since 8.0.3
	 */
	public boolean isDisabled() {
		final Boolean b = (Boolean) getDynamicProperty("disabled");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether the controls of this group are disabled (the {@code disabled} attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param disabled whether to render the attribute; {@code false} removes it
	 * @see #isDisabled
	 * @since 8.0.3
	 */
	public void setDisabled(boolean disabled) throws WrongValueException {
		setDynamicProperty("disabled", disabled ? Boolean.valueOf(disabled) : null);
	}
	/**
	 * Returns the {@code name} attribute, the name of the group.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code name} attribute, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getName() {
		return (String) getDynamicProperty("name");
	}

	/**
	 * Sets the {@code name} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param name the value, or {@code null} to remove the attribute
	 * @see #getName
	 * @since 8.0.3
	 */
	public void setName(String name) throws WrongValueException {
		setDynamicProperty("name", name);
	}

	/**
	 * Returns the {@code form} attribute, the id of the {@code <form>} element this element belongs
	 * to.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code form} attribute, or {@code null} if it is not set
	 * @see #setForm
	 * @since 10.0.0
	 */
	public String getForm() {
		return (String) getDynamicProperty("form");
	}

	/**
	 * Sets the {@code form} attribute.
	 * <p>The value must be the id of a {@code <form>} element in the same document. That form
	 * becomes the form owner of this element, even if this element is outside it or inside another
	 * form. If not set, the form owner is the nearest ancestor {@code <form>}, if any.
	 * @param form the value, or {@code null} to remove the attribute
	 * @see #getForm
	 * @since 10.0.0
	 */
	public void setForm(String form) throws WrongValueException {
		setDynamicProperty("form", form);
	}
}
