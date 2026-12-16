/* Base.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:19:08     2005, Created by tomyeh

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
 * The {@code <base>} element: the base URL of the relative URLs and the default target of the links and forms in the document;
 * use at most one, inside {@link Head}.
 *
 * @author tomyeh
 */
public class Base extends AbstractTag {
	/**
	 * Creates a component for the HTML {@code <base>} element.
	 */
	public Base() {
		super("base");
	}
	/**
	 * Returns the {@code href} attribute, the base URL used to resolve the relative URLs of the
	 * document.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
	 * @since 8.0.3
	 */
	public String getHref() {
		return (String) getDynamicProperty("href");
	}

	/**
	 * Sets the {@code href} attribute.
	 * @param href the value, or {@code null} to remove the attribute
	 * @see #getHref
	 * @since 8.0.3
	 */
	public void setHref(String href) throws WrongValueException {
		setDynamicProperty("href", href);
	}
	/**
	 * Returns the {@code target} attribute, the default browsing context of the links and forms
	 * that specify none: {@code "_self"}, {@code "_blank"}, {@code "_parent"}, {@code "_top"} or
	 * the name of a browsing context.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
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
}
