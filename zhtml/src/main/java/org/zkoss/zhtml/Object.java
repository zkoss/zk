/* Object.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:03:49     2005, Created by tomyeh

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
 * The {@code <object>} element: an external resource, such as an image, a nested page or content
 * handled by a plug-in.
 *
 * @author tomyeh
 */
public class Object extends AbstractTag {
	/** Constructs a {@code <object>} element. */
	public Object() {
		super("object");
	}
	/**
	 * Returns the {@code data} attribute, the URL of the resource.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getData() {
		return (String) getDynamicProperty("data");
	}

	/**
	 * Sets the {@code data} attribute.
	 * @param data the value, or {@code null} to remove the attribute
	 * @see #getData
	 * @since 8.0.3
	 */
	public void setData(String data) throws WrongValueException {
		setDynamicProperty("data", data);
	}
	/**
	 * Returns the {@code height} attribute, the height of the displayed resource, in CSS pixels.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getHeight() {
		return (String) getDynamicProperty("height");
	}

	/**
	 * Sets the {@code height} attribute.
	 * @param height the value, or {@code null} to remove the attribute
	 * @see #getHeight
	 * @since 8.0.3
	 */
	public void setHeight(String height) throws WrongValueException {
		setDynamicProperty("height", height);
	}
	/**
	 * Returns the {@code name} attribute, the name of the browsing context of the object.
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
	 * Returns the {@code type} attribute, the MIME type of the resource given by the {@code data}
	 * attribute.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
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
	 * Returns whether the resource is used only if its MIME type matches the {@code type} attribute
	 * (the {@code typemustmatch} attribute).
	 * Current HTML no longer defines it, so browsers ignore it.
	 * <p>Default: {@code false}.
	 * @return {@code true} if the attribute is set
	 * @since 8.0.3
	 */
	public boolean isTypemustmatch() {
		final Boolean b = (Boolean) getDynamicProperty("typemustmatch");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether the resource is used only if its MIME type matches the {@code type} attribute
	 * (the {@code typemustmatch} attribute).
	 * Current HTML no longer defines it, so browsers ignore it.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param typemustmatch whether to render the attribute; {@code false} removes it
	 * @see #isTypemustmatch
	 * @since 8.0.3
	 */
	public void setTypemustmatch(boolean typemustmatch) throws WrongValueException {
		setDynamicProperty("typemustmatch", typemustmatch ? Boolean.valueOf(typemustmatch) : null);
	}
	/**
	 * Returns the {@code usemap} attribute, the image map to use, as a hash-name reference such as
	 * {@code "#map1"}.
	 * Current HTML no longer defines it, so browsers ignore it.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getUsemap() {
		return (String) getDynamicProperty("usemap");
	}

	/**
	 * Sets the {@code usemap} attribute.
	 * Current HTML no longer defines it, so browsers ignore it.
	 * @param usemap the value, or {@code null} to remove the attribute
	 * @see #getUsemap
	 * @since 8.0.3
	 */
	public void setUsemap(String usemap) throws WrongValueException {
		setDynamicProperty("usemap", usemap);
	}
	/**
	 * Returns the {@code width} attribute, the width of the displayed resource, in CSS pixels.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getWidth() {
		return (String) getDynamicProperty("width");
	}

	/**
	 * Sets the {@code width} attribute.
	 * @param width the value, or {@code null} to remove the attribute
	 * @see #getWidth
	 * @since 8.0.3
	 */
	public void setWidth(String width) throws WrongValueException {
		setDynamicProperty("width", width);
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
}
