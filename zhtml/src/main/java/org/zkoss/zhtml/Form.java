/* Form.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 14:52:28     2005, Created by tomyeh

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
 * The {@code <form>} element: a section of controls whose values are submitted to the URL given by
 * the {@code action} attribute.
 *
 * @author tomyeh
 */
public class Form extends AbstractTag {
	/**
	 * Constructs a {@code <form>} element.
	 */
	public Form() {
		super("form");
	}
	/**
	 * Returns the {@code accept-charset} attribute, the character encodings used to submit the
	 * form, separated by spaces.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code accept-charset} attribute, or {@code null} if it is
	 * not set
	 * @since 8.0.3
	 */
	public String getAcceptcharset() {
		return (String) getDynamicProperty("accept-charset");
	}

	/**
	 * Sets the {@code accept-charset} attribute.
	 * @param acceptcharset the value, or {@code null} to remove the attribute
	 * @see #getAcceptcharset
	 * @since 8.0.3
	 */
	public void setAcceptcharset(String acceptcharset) throws WrongValueException {
		setDynamicProperty("accept-charset", acceptcharset);
	}
	/**
	 * Returns the {@code action} attribute, the URL that processes the submitted form.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code action} attribute, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getAction() {
		return (String) getDynamicProperty("action");
	}

	/**
	 * Sets the {@code action} attribute.
	 * @param action the value, or {@code null} to remove the attribute
	 * @see #getAction
	 * @since 8.0.3
	 */
	public void setAction(String action) throws WrongValueException {
		setDynamicProperty("action", action);
	}
	/**
	 * Returns whether the browser may fill in the controls of the form automatically (the
	 * {@code autocomplete} attribute). It returns {@code false} only if the attribute is
	 * {@code "off"}.
	 * <p>Default: {@code true}.
	 * @return {@code false} if the {@code autocomplete} attribute is {@code "off"},
	 * otherwise {@code true}
	 * @since 8.0.3
	 */
	public boolean isAutocomplete() {
		return !"off".equals(getDynamicProperty("autocomplete"));
	}

	/**
	 * Sets whether the browser may fill in the controls of the form automatically (the
	 * {@code autocomplete} attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param autocomplete {@code true} to render {@code autocomplete="on"}, {@code false} to
	 * render {@code autocomplete="off"}
	 * @see #isAutocomplete
	 * @since 8.0.3
	 */
	public void setAutocomplete(boolean autocomplete) throws WrongValueException {
		setDynamicProperty("autocomplete", autocomplete ? "on" : "off");
	}
	/**
	 * Returns the {@code enctype} attribute, the MIME type used to encode the submitted form data,
	 * such as {@code "multipart/form-data"}.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code enctype} attribute, or {@code null} if it is not
	 * set
	 * @since 8.0.3
	 */
	public String getEnctype() {
		return (String) getDynamicProperty("enctype");
	}

	/**
	 * Sets the {@code enctype} attribute.
	 * @param enctype the value, or {@code null} to remove the attribute
	 * @see #getEnctype
	 * @since 8.0.3
	 */
	public void setEnctype(String enctype) throws WrongValueException {
		setDynamicProperty("enctype", enctype);
	}
	/**
	 * Returns the {@code method} attribute, how the form is submitted: {@code "get"} or
	 * {@code "post"} (the HTTP method), or {@code "dialog"} to close the enclosing dialog.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code method} attribute, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getMethod() {
		return (String) getDynamicProperty("method");
	}

	/**
	 * Sets the {@code method} attribute.
	 * @param method the value, or {@code null} to remove the attribute
	 * @see #getMethod
	 * @since 8.0.3
	 */
	public void setMethod(String method) throws WrongValueException {
		setDynamicProperty("method", method);
	}
	/**
	 * Returns the {@code name} attribute, the name of the form.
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
	 * Returns whether the form is not validated when it is submitted (the {@code novalidate}
	 * attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the {@code novalidate} attribute is set to {@code true},
	 * otherwise {@code false}
	 * @since 8.0.3
	 */
	public boolean isNovalidate() {
		final Boolean b = (Boolean) getDynamicProperty("novalidate");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether the form is not validated when it is submitted (the {@code novalidate}
	 * attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param novalidate whether to render the attribute; {@code false} removes it
	 * @see #isNovalidate
	 * @since 8.0.3
	 */
	public void setNovalidate(boolean novalidate) throws WrongValueException {
		setDynamicProperty("novalidate", novalidate ? Boolean.valueOf(novalidate) : null);
	}
	/**
	 * Returns the {@code target} attribute, where to display the response of the submitted form:
	 * {@code "_self"}, {@code "_blank"}, {@code "_parent"}, {@code "_top"} or the name of a
	 * browsing context.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code target} attribute, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getTarget() {
		return (String) getDynamicProperty("target");
	}

	/**
	 * Sets the {@code target} attribute.
	 * @param target the value, or {@code null} to remove the attribute
	 * @see #getTarget
	 * @since 8.0.3
	 */
	public void setTarget(String target) throws WrongValueException {
		setDynamicProperty("target", target);
	}

	/**
	 * Returns the {@code rel} attribute, the kinds of links the form creates, as link types
	 * separated by spaces.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code rel} attribute, or {@code null} if it is not set
	 * @see #setRel
	 * @since 10.0.0
	 */
	public String getRel() {
		return (String) getDynamicProperty("rel");
	}

	/**
	 * Sets the {@code rel} attribute.
	 * <p>Accepted link types include {@code external}, {@code nofollow}, {@code opener},
	 * {@code noopener} and {@code noreferrer}.
	 * @param rel the value, or {@code null} to remove the attribute
	 * @see #getRel
	 * @since 10.0.0
	 */
	public void setRel(String rel) throws WrongValueException {
		setDynamicProperty("rel", rel);
	}
}
