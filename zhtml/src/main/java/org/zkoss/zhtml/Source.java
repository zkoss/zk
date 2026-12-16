/* Source.java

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
 * The {@code <source>} element: one of several alternative resources of a {@link Picture}, an
 * {@link Audio} or a {@link Video}.
 *
 * @author jameschu
 */
public class Source extends AbstractTag {
	/**
	 * Creates a {@code <source>} element.
	 */
	public Source() {
		super("source");
	}

	/**
	 * Returns {@code null} if the {@code src} attribute, the URL of the media resource (for
	 * {@code <audio>} and {@code <video>}), has never been set.
	 * <p>Once it is set, by {@link #setSrc} or {@link #setDynamicProperty}, even to {@code null},
	 * this method throws {@link ClassCastException}: the value is held as an internal wrapper that
	 * encodes the URL when the tag is rendered, not as a {@link String}.
	 * @return {@code null} if {@code src} has never been set; once it is set, this method
	 * fails as described above
	 * @see #setSrc
	 * @since 8.5.1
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
	 * @since 8.5.1
	 */
	public void setSrc(String src) throws WrongValueException {
		setDynamicProperty("src", src);
	}

	/**
	 * Returns the {@code srcset} attribute, the candidate images (for {@code <picture>}), with
	 * their widths or pixel densities.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public String getSrcset() {
		return (String) getDynamicProperty("srcset");
	}

	/**
	 * Sets the {@code srcset} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param srcset the value, or {@code null} to remove the attribute
	 * @see #getSrcset
	 * @since 8.5.1
	 */
	public void setSrcset(String srcset) throws WrongValueException {
		setDynamicProperty("srcset", srcset);
	}

	/**
	 * Returns the {@code media} attribute, the media query that decides whether the browser uses
	 * this source.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public String getMedia() {
		return (String) getDynamicProperty("media");
	}

	/**
	 * Sets the {@code media} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param media the value, or {@code null} to remove the attribute
	 * @see #getMedia
	 * @since 8.5.1
	 */
	public void setMedia(String media) throws WrongValueException {
		setDynamicProperty("media", media);
	}

	/**
	 * Returns the {@code sizes} attribute, the image sizes for the different page layouts, used
	 * with the {@code srcset} attribute.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public String getSizes() {
		return (String) getDynamicProperty("sizes");
	}

	/**
	 * Sets the {@code sizes} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param sizes the value, or {@code null} to remove the attribute
	 * @see #getSizes
	 * @since 8.5.1
	 */
	public void setSizes(String sizes) throws WrongValueException {
		setDynamicProperty("sizes", sizes);
	}

	/**
	 * Returns the {@code type} attribute, the MIME type of the resource.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public String getType() {
		return (String) getDynamicProperty("type");
	}

	/**
	 * Sets the {@code type} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param type the value, or {@code null} to remove the attribute
	 * @see #getType
	 * @since 8.5.1
	 */
	public void setType(String type) throws WrongValueException {
		setDynamicProperty("type", type);
	}

	/**
	 * Returns the {@code height} attribute, the intrinsic height of the image, in CSS pixels.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public String getHeight() {
		return (String) getDynamicProperty("height");
	}

	/**
	 * Sets the {@code height} attribute.
	 * @param height the value, or {@code null} to remove the attribute
	 * @see #getHeight
	 * @since 10.0.0
	 */
	public void setHeight(String height) throws WrongValueException {
		setDynamicProperty("height", height);
	}

	/**
	 * Returns the {@code width} attribute, the intrinsic width of the image, in CSS pixels.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public String getWidth() {
		return (String) getDynamicProperty("width");
	}

	/**
	 * Sets the {@code width} attribute.
	 * @param width the value, or {@code null} to remove the attribute
	 * @see #getWidth
	 * @since 10.0.0
	 */
	public void setWidth(String width) throws WrongValueException {
		setDynamicProperty("width", width);
	}
}
