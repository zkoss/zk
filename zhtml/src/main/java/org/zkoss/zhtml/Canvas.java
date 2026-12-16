/* Canvas.java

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
 * The {@code <canvas>} element: a surface that scripts draw graphics on.
 *
 * @author jameschu
 */
public class Canvas extends AbstractTag {
	/**
	 * Constructs a {@code <canvas>} element.
	 */
	public Canvas() {
		super("canvas");
	}

	/**
	 * Returns the {@code height} attribute, the height of the coordinate space, in CSS pixels.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code height} attribute, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public String getHeight() {
		return (String) getDynamicProperty("height");
	}

	/**
	 * Sets the {@code height} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param height the value, or {@code null} to remove the attribute
	 * @see #getHeight
	 * @since 8.5.1
	 */
	public void setHeight(String height) throws WrongValueException {
		setDynamicProperty("height", height);
	}

	/**
	 * Returns the {@code width} attribute, the width of the coordinate space, in CSS pixels.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code width} attribute, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public String getWidth() {
		return (String) getDynamicProperty("width");
	}

	/**
	 * Sets the {@code width} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param width the value, or {@code null} to remove the attribute
	 * @see #getWidth
	 * @since 8.5.1
	 */
	public void setWidth(String width) throws WrongValueException {
		setDynamicProperty("width", width);
	}

}
