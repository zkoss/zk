/* Iframe.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:02:12     2005, Created by tomyeh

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
 * The {@code <iframe>} element: another page embedded in this one.
 *
 * @author tomyeh
 */
public class Iframe extends AbstractTag {
	/**
	 * Constructs the {@code <iframe>} element.
	 */
	public Iframe() {
		super("iframe");
	}
	/**
	 * Returns the {@code height} attribute, the height of the frame, in CSS pixels.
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
	 * Returns the {@code name} attribute, the name of the browsing context of the embedded page,
	 * usable as a link or form target.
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
	 * Returns the {@code sandbox} attribute, which restricts the embedded page; its value lists,
	 * separated by spaces, the restrictions to lift, such as {@code allow-scripts},
	 * and an empty value applies them all.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getSandbox() {
		return (String) getDynamicProperty("sandbox");
	}

	/**
	 * Sets the {@code sandbox} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param sandbox the value, or {@code null} to remove the attribute
	 * @see #getSandbox
	 * @since 8.0.3
	 */
	public void setSandbox(String sandbox) throws WrongValueException {
		setDynamicProperty("sandbox", sandbox);
	}
	/**
	 * Returns {@code null} if the {@code src} attribute, the URL of the page to embed, has never
	 * been set.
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
	 * Returns the {@code srcdoc} attribute, the HTML content of the embedded page; it overrides the
	 * {@code src} attribute.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getSrcdoc() {
		return (String) getDynamicProperty("srcdoc");
	}

	/**
	 * Sets the {@code srcdoc} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param srcdoc the value, or {@code null} to remove the attribute
	 * @see #getSrcdoc
	 * @since 8.0.3
	 */
	public void setSrcdoc(String srcdoc) throws WrongValueException {
		setDynamicProperty("srcdoc", srcdoc);
	}
	/**
	 * Returns the {@code width} attribute, the width of the frame, in CSS pixels.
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
	 * Returns the {@code allow} attribute, the permissions policy of the embedded page, such as
	 * {@code "fullscreen"}.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public String getAllow() {
		return (String) getDynamicProperty("allow");
	}

	/**
	 * Sets the {@code allow} attribute.
	 * @param allow the value, or {@code null} to remove the attribute
	 * @see #getAllow
	 * @since 10.0.0
	 */
	public void setAllow(String allow) throws WrongValueException {
		setDynamicProperty("allow", allow);
	}

	/**
	 * Returns the {@code allowfullscreen} attribute, which, when present, lets the embedded page
	 * switch to full screen.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public String getAllowfullscreen() {
		return (String) getDynamicProperty("allowfullscreen");
	}

	/**
	 * Sets the {@code allowfullscreen} attribute.
	 * @param allowfullscreen the value, or {@code null} to remove the attribute
	 * @see #getAllowfullscreen
	 * @since 10.0.0
	 */
	public void setAllowfullscreen(String allowfullscreen) throws WrongValueException {
		setDynamicProperty("allowfullscreen", allowfullscreen);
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
	 * Returns the {@code referrerpolicy} attribute, the referrer policy used to fetch the embedded
	 * page.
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
}
