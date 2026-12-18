/* Button.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 14:58:40     2005, Created by tomyeh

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
 * The {@code <button>} element: a clickable button, which can submit or reset a form.
 *
 * @author tomyeh
 */
public class Button extends AbstractTag {
	/**
	 * Constructs a {@code <button>} element.
	 */
	public Button() {
		super("button");
	}
	/**
	 * Returns whether this control gets the focus when the page is loaded (the {@code autofocus}
	 * attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the {@code autofocus} attribute is set to {@code true},
	 * otherwise {@code false}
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
	 * @return {@code true} if the {@code disabled} attribute is set to {@code true},
	 * otherwise {@code false}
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
	 * Returns the {@code name} attribute, the name submitted with the value of the button as part
	 * of the form data.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code name} attribute, or {@code null} if it is not set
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
	 * Returns the {@code type} attribute, the behavior of the button: {@code "submit"},
	 * {@code "reset"} or {@code "button"}.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code type} attribute, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getType() {
		return (String) getDynamicProperty("type");
	}

	/**
	 * Sets the {@code type} attribute.
	 * @param type the value, or {@code null} to remove the attribute
	 * @see #getType
	 * @since 8.0.3
	 */
	public void setType(String type) throws WrongValueException {
		setDynamicProperty("type", type);
	}
	/**
	 * Returns the {@code value} attribute, the value submitted with the name of the button as part
	 * of the form data.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code value} attribute, or {@code null} if it is not set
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

	/**
	 * Returns the {@code formaction} attribute, the URL that processes the form submitted by this
	 * element.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code formaction} attribute, or {@code null} if it is not
	 * set
	 * @see #setFormaction
	 * @since 10.0.0
	 */
	public String getFormaction() {
		return (String) getDynamicProperty("formaction");
	}

	/**
	 * Sets the {@code formaction} attribute.
	 * <p>It applies only if this element is a submit button, that is, it is inside or associated
	 * with a {@code <form>} and its {@code type} is neither {@code "button"} nor {@code "reset"}.
	 * It then overrides the {@code action} attribute of the form owner.
	 * @param formaction the value, or {@code null} to remove the attribute
	 * @see #getFormaction
	 * @since 10.0.0
	 */
	public void setFormaction(String formaction) throws WrongValueException {
		setDynamicProperty("formaction", formaction);
	}

	/**
	 * Returns the {@code formenctype} attribute, the MIME type used to encode the form data
	 * submitted by this element.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code formenctype} attribute, or {@code null} if it is
	 * not set
	 * @see #setFormenctype
	 * @since 10.0.0
	 */
	public String getFormenctype() {
		return (String) getDynamicProperty("formenctype");
	}

	/**
	 * Sets the {@code formenctype} attribute.
	 * <p>It applies only if this element is a submit button, that is, it is inside or associated
	 * with a {@code <form>} and its {@code type} is neither {@code "button"} nor {@code "reset"}.
	 * @param formenctype the value, or {@code null} to remove the attribute
	 * @see #getFormenctype
	 * @since 10.0.0
	 */
	public void setFormenctype(String formenctype) throws WrongValueException {
		setDynamicProperty("formenctype", formenctype);
	}

	/**
	 * Returns the {@code formmethod} attribute, the HTTP method used when this element submits
	 * the form.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code formmethod} attribute, or {@code null} if it is not
	 * set
	 * @see #setFormmethod
	 * @since 10.0.0
	 */
	public String getFormmethod() {
		return (String) getDynamicProperty("formmethod");
	}

	/**
	 * Sets the {@code formmethod} attribute.
	 * <p>It applies only if this element is a submit button, that is, it is inside or associated
	 * with a {@code <form>} and its {@code type} is neither {@code "button"} nor {@code "reset"}.
	 * @param formmethod the value, or {@code null} to remove the attribute
	 * @see #getFormmethod
	 * @since 10.0.0
	 */
	public void setFormmethod(String formmethod) throws WrongValueException {
		setDynamicProperty("formmethod", formmethod);
	}

	/**
	 * Returns the {@code formnovalidate} attribute, which, when present, skips the validation of
	 * the form submitted by this element.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code formnovalidate} attribute, or {@code null} if it is
	 * not set
	 * @see #setFormnovalidate
	 * @since 10.0.0
	 */
	public String getFormnovalidate() {
		return (String) getDynamicProperty("formnovalidate");
	}

	/**
	 * Sets the {@code formnovalidate} attribute.
	 * <p>If this element is a submit button, the form is not validated when it is submitted,
	 * whatever the {@code novalidate} attribute of the form owner. It is an HTML boolean attribute:
	 * it takes effect whenever it is present.
	 * @param formnovalidate the value, or {@code null} to remove the attribute
	 * @see #getFormnovalidate
	 * @since 10.0.0
	 */
	public void setFormnovalidate(String formnovalidate) throws WrongValueException {
		setDynamicProperty("formnovalidate", formnovalidate);
	}

	/**
	 * Returns the {@code formtarget} attribute, where to display the response of the form submitted
	 * by this element.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code formtarget} attribute, or {@code null} if it is not
	 * set
	 * @see #setFormtarget
	 * @since 10.0.0
	 */
	public String getFormtarget() {
		return (String) getDynamicProperty("formtarget");
	}

	/**
	 * Sets the {@code formtarget} attribute.
	 * <p>If this element is a submit button, the value is an author-defined name of a browsing
	 * context (a tab, a window or an {@code <iframe>}) or an underscore-prefixed keyword, such as
	 * {@code "_blank"}. It overrides the {@code target} attribute of the form owner.
	 * @param formtarget the value, or {@code null} to remove the attribute
	 * @see #getFormtarget
	 * @since 10.0.0
	 */
	public void setFormtarget(String formtarget) throws WrongValueException {
		setDynamicProperty("formtarget", formtarget);
	}
}
