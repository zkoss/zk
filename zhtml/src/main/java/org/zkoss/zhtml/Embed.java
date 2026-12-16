/* Embed.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:00:58     2005, Created by tomyeh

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
 * The {@code <embed>} element: external content, such as a resource handled by a browser plug-in.
 *
 * @author tomyeh
 */
public class Embed extends AbstractTag {
	/**
	 * Constructs a {@code <embed>} element.
	 */
	public Embed() {
		super("embed");
	}
	/**
	 * Returns the {@code height} attribute, the height of the embedded resource, in CSS pixels.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code height} attribute, or {@code null} if it is not set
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
	 * Returns {@code null} if the {@code src} attribute, the URL of the embedded resource, has
	 * never been set.
	 * <p>Once it is set, by {@link #setSrc} or {@link #setDynamicProperty}, even to {@code null},
	 * this method throws {@link ClassCastException}: the value is held as an internal wrapper that
	 * encodes the URL when the tag is rendered, not as a {@link String}.
	 * @return {@code null} if {@code src} has never been set; once it is set, this method
	 * fails as described above
	 * @see #setSrc
	 * @since 8.0.3
	 */
	public String getSrc() {
		return (String) getDynamicProperty("src");
	}

	/**
	 * Sets the {@code src} attribute.
	 * <p>The URL is encoded by {@link org.zkoss.zk.ui.Execution#encodeURL} when the tag is
	 * rendered; {@code null} does not remove the attribute but sets it to the data URL of a blank
	 * 1x1 GIF image.
	 * @param src the URL
	 * @see #getSrc
	 * @since 8.0.3
	 */
	public void setSrc(String src) throws WrongValueException {
		setDynamicProperty("src", src);
	}
	/**
	 * Returns the {@code type} attribute, the MIME type of the embedded resource.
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
	 * Returns the {@code width} attribute, the width of the embedded resource, in CSS pixels.
	 * <p>Default: {@code null}.
	 * @return the value of the {@code width} attribute, or {@code null} if it is not set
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
}
