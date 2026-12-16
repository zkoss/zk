/* Meta.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:22:59     2005, Created by tomyeh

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
 * The {@code <meta>} element: metadata that the other head elements cannot represent, such as the
 * character encoding or the viewport.
 *
 * @author tomyeh
 */
public class Meta extends AbstractTag {
	/** Constructs a {@code <meta>} element. */
	public Meta() {
		super("meta");
	}

	/**
	 * Returns the {@code charset} attribute, the character encoding of the document, such as
	 * {@code "UTF-8"}.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getCharset() {
		return (String) getDynamicProperty("charset");
	}

	/**
	 * Sets the {@code charset} attribute.
	 * @param charset the value, or {@code null} to remove the attribute
	 * @see #getCharset
	 * @since 8.0.3
	 */
	public void setCharset(String charset) throws WrongValueException {
		setDynamicProperty("charset", charset);
	}
	/**
	 * Returns the {@code content} attribute, the value of the metadata named by the {@code name} or
	 * {@code http-equiv} attribute.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getContent() {
		return (String) getDynamicProperty("content");
	}

	/**
	 * Sets the {@code content} attribute.
	 * @param content the value, or {@code null} to remove the attribute
	 * @see #getContent
	 * @since 8.0.3
	 */
	public void setContent(String content) throws WrongValueException {
		setDynamicProperty("content", content);
	}
	/**
	 * Returns the {@code http-equiv} attribute, the pragma directive, such as {@code "refresh"} or
	 * {@code "content-security-policy"}.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getHttpequiv() {
		return (String) getDynamicProperty("http-equiv");
	}

	/**
	 * Sets the {@code http-equiv} attribute.
	 * @param httpequiv the value, or {@code null} to remove the attribute
	 * @see #getHttpequiv
	 * @since 8.0.3
	 */
	public void setHttpequiv(String httpequiv) throws WrongValueException {
		setDynamicProperty("http-equiv", httpequiv);
	}
	/**
	 * Returns the {@code name} attribute, the name of the metadata, such as {@code "viewport"} or
	 * {@code "description"}.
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
}
