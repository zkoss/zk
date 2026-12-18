/* Img.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:02:25     2005, Created by tomyeh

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
 * The {@code <img>} element: an image.
 *
 * @author tomyeh
 */
public class Img extends AbstractTag {
	/**
	 * Constructs the {@code <img>} element.
	 */
	public Img() {
		super("img");
	}
	/**
	 * Returns the {@code alt} attribute, the alternative text shown when the image is not
	 * available.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getAlt() {
		return (String) getDynamicProperty("alt");
	}

	/**
	 * Sets the {@code alt} attribute.
	 * @param alt the value, or {@code null} to remove the attribute
	 * @see #getAlt
	 * @since 8.0.3
	 */
	public void setAlt(String alt) throws WrongValueException {
		setDynamicProperty("alt", alt);
	}
	/**
	 * Returns the {@code crossorigin} attribute, the CORS mode used to fetch the image:
	 * {@code "anonymous"} or {@code "use-credentials"}.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getCrossorigin() {
		return (String) getDynamicProperty("crossorigin");
	}

	/**
	 * Sets the {@code crossorigin} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param crossorigin the value, or {@code null} to remove the attribute
	 * @see #getCrossorigin
	 * @since 8.0.3
	 */
	public void setCrossorigin(String crossorigin) throws WrongValueException {
		setDynamicProperty("crossorigin", crossorigin);
	}
	/**
	 * Returns the {@code height} attribute, the height of the image, in CSS pixels.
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
	 * Returns whether the image is part of a server-side image map (the {@code ismap} attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the {@code ismap} attribute is on
	 * @since 8.0.3
	 */
	public boolean isIsmap() {
		final Boolean b = (Boolean) getDynamicProperty("ismap");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether the image is part of a server-side image map (the {@code ismap} attribute).
	 * @param ismap whether to render the attribute; {@code false} removes it
	 * @see #isIsmap
	 * @since 8.0.3
	 */
	public void setIsmap(boolean ismap) throws WrongValueException {
		setDynamicProperty("ismap", ismap ? Boolean.valueOf(ismap) : null);
	}

	/**
	 * Returns {@code null} if the {@code src} attribute, the URL of the image, has never been set.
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
	 * rendered; {@code null} renders a blank placeholder image instead of removing the attribute.
	 * @param src the URL
	 * @see #getSrc
	 * @since 8.0.3
	 */
	public void setSrc(String src) throws WrongValueException {
		setDynamicProperty("src", src);
	}
	/**
	 * Returns the {@code usemap} attribute, the image map to use, as a hash-name reference such as
	 * {@code "#map1"}.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getUsemap() {
		return (String) getDynamicProperty("usemap");
	}

	/**
	 * Sets the {@code usemap} attribute.
	 * @param usemap the value, or {@code null} to remove the attribute
	 * @see #getUsemap
	 * @since 8.0.3
	 */
	public void setUsemap(String usemap) throws WrongValueException {
		setDynamicProperty("usemap", usemap);
	}
	/**
	 * Returns the {@code width} attribute, the width of the image, in CSS pixels.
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
	 * Returns the {@code decoding} attribute, a hint of how the browser decodes the image:
	 * {@code "sync"}, {@code "async"} or {@code "auto"}.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public String getDecoding() {
		return (String) getDynamicProperty("decoding");
	}

	/**
	 * Sets the {@code decoding} attribute.
	 * @param decoding the value, or {@code null} to remove the attribute
	 * @see #getDecoding
	 * @since 10.0.0
	 */
	public void setDecoding(String decoding) throws WrongValueException {
		setDynamicProperty("decoding", decoding);
	}

	/**
	 * Returns the {@code loading} attribute, the loading strategy of the resource:
	 * {@code "eager"} or {@code "lazy"}.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public String getLoading() {
		return (String) getDynamicProperty("loading");
	}

	/**
	 * Sets the {@code loading} attribute.
	 * @param loading the value, or {@code null} to remove the attribute
	 * @see #getLoading
	 * @since 10.0.0
	 */
	public void setLoading(String loading) throws WrongValueException {
		setDynamicProperty("loading", loading);
	}

	/**
	 * Returns the {@code referrerpolicy} attribute, the referrer policy used to fetch the image.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public String getReferrerpolicy() {
		return (String) getDynamicProperty("referrerpolicy");
	}

	/**
	 * Sets the {@code referrerpolicy} attribute.
	 * @param referrerpolicy the value, or {@code null} to remove the attribute
	 * @see #getReferrerpolicy
	 * @since 10.0.0
	 */
	public void setReferrerpolicy(String referrerpolicy) throws WrongValueException {
		setDynamicProperty("referrerpolicy", referrerpolicy);
	}

	/**
	 * Returns the {@code sizes} attribute, the image sizes for the different page layouts, used
	 * with the {@code srcset} attribute.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public String getSizes() {
		return (String) getDynamicProperty("sizes");
	}

	/**
	 * Sets the {@code sizes} attribute.
	 * @param sizes the value, or {@code null} to remove the attribute
	 * @see #getSizes
	 * @since 10.0.0
	 */
	public void setSizes(String sizes) throws WrongValueException {
		setDynamicProperty("sizes", sizes);
	}

	/**
	 * Returns the {@code srcset} attribute, the candidate images the browser chooses from, with
	 * their widths or pixel densities.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public String getSrcset() {
		return (String) getDynamicProperty("srcset");
	}

	/**
	 * Sets the {@code srcset} attribute.
	 * @param srcset the value, or {@code null} to remove the attribute
	 * @see #getSrcset
	 * @since 10.0.0
	 */
	public void setSrcset(String srcset) throws WrongValueException {
		setDynamicProperty("srcset", srcset);
	}
}
