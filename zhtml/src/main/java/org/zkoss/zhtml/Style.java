/* Style.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:31:44     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zk.ui.WrongValueException;

/**
 * The {@code <style>} element: CSS style information of the document, given as the content
 * ({@link #setContent}).
 *
 * <p>When the page is rendered as HTML, ZK adds the Content Security Policy nonce of the page, if
 * one is configured, unless the element already has a {@code nonce} attribute.
 *
 * @author tomyeh
 */
public class Style extends org.zkoss.zhtml.impl.ContentTag {
	/**
	 * Creates a {@code <style>} element.
	 */
	public Style() {
		super("style");
	}

	/**
	 * Creates a style element with the given CSS as its content.
	 * @param content the CSS
	 */
	public Style(String content) {
		super("style", content);
	}
	/**
	 * Returns the {@code media} attribute, the media query the styles apply to.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getMedia() {
		return (String) getDynamicProperty("media");
	}

	/**
	 * Sets the {@code media} attribute.
	 * @param media the value, or {@code null} to remove the attribute
	 * @see #getMedia
	 * @since 8.0.3
	 */
	public void setMedia(String media) throws WrongValueException {
		setDynamicProperty("media", media);
	}
	/**
	 * Returns whether the {@code scoped} attribute is rendered. The attribute is obsolete HTML that
	 * current browsers ignore, so the styles apply to the whole document.
	 * <p>Default: {@code false}.
	 * @return {@code true} if the attribute is set to {@code true}
	 * @since 8.0.3
	 */
	public boolean isScoped() {
		final Boolean b = (Boolean) getDynamicProperty("scoped");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether to render the {@code scoped} attribute. The attribute is rendered as is, but
	 * current browsers ignore it: the styles still apply to the whole document.
	 * @param scoped whether to render the attribute; {@code false} removes it
	 * @see #isScoped
	 * @since 8.0.3
	 */
	public void setScoped(boolean scoped) throws WrongValueException {
		setDynamicProperty("scoped", scoped ? Boolean.valueOf(scoped) : null);
	}
}
