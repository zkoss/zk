/* Script.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:04:35     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zk.ui.WrongValueException;

/**
 * The {@code <script>} element: a script, given as the content ({@link #setContent}) or loaded
 * from the URL of the {@code src} attribute.
 *
 * <p>When the page is rendered as HTML, ZK adds the Content Security Policy nonce of the page, if
 * one is configured, unless the element already has a {@code nonce} attribute.
 *
 * @author tomyeh
 */
public class Script extends org.zkoss.zhtml.impl.ContentTag {
	/**
	 * Creates a {@code <script>} element.
	 */
	public Script() {
		super("script");
	}

	/**
	 * Creates a script element with the given script as its content.
	 * @param content the script
	 */
	public Script(String content) {
		super("script", content);
	}
	/**
	 * Returns whether the external script is fetched in parallel and run as soon as it is available
	 * (the {@code async} attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the attribute is set to {@code true}
	 * @since 8.0.3
	 */
	public boolean isAsync() {
		final Boolean b = (Boolean) getDynamicProperty("async");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether the external script is fetched in parallel and run as soon as it is available
	 * (the {@code async} attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param async whether to render the attribute; {@code false} removes it
	 * @see #isAsync
	 * @since 8.0.3
	 */
	public void setAsync(boolean async) throws WrongValueException {
		setDynamicProperty("async", async ? Boolean.valueOf(async) : null);
	}
	/**
	 * Returns the {@code charset} attribute, the character encoding of the external script.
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
	 * Returns whether the external script runs after the document has been parsed (the
	 * {@code defer} attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the attribute is set to {@code true}
	 * @since 8.0.3
	 */
	public boolean isDefer() {
		final Boolean b = (Boolean) getDynamicProperty("defer");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether the external script runs after the document has been parsed (the {@code defer}
	 * attribute).
	 * @param defer whether to render the attribute; {@code false} removes it
	 * @see #isDefer
	 * @since 8.0.3
	 */
	public void setDefer(boolean defer) throws WrongValueException {
		setDynamicProperty("defer", defer ? Boolean.valueOf(defer) : null);
	}
	/**
	 * Returns {@code null} if the {@code src} attribute, the URL of an external script, has never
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
	 * Returns the {@code type} attribute, the type of the script, such as {@code "module"} or a
	 * JavaScript MIME type.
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
	 * Returns the {@code crossorigin} attribute, the CORS mode used to fetch the script:
	 * {@code "anonymous"} or {@code "use-credentials"}.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public String getCrossorigin() {
		return (String) getDynamicProperty("crossorigin");
	}

	/**
	 * Sets the {@code crossorigin} attribute.
	 * @param crossorigin the value, or {@code null} to remove the attribute
	 * @see #getCrossorigin
	 * @since 10.0.0
	 */
	public void setCrossorigin(String crossorigin) throws WrongValueException {
		setDynamicProperty("crossorigin", crossorigin);
	}

	/**
	 * Returns the {@code integrity} attribute, the integrity metadata (such as a hash) the browser
	 * uses to verify the fetched script.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public String getIntegrity() {
		return (String) getDynamicProperty("integrity");
	}

	/**
	 * Sets the {@code integrity} attribute.
	 * @param integrity the value, or {@code null} to remove the attribute
	 * @see #getIntegrity
	 * @since 10.0.0
	 */
	public void setIntegrity(String integrity) throws WrongValueException {
		setDynamicProperty("integrity", integrity);
	}

	/**
	 * Returns whether the {@code nomodule} attribute is set to {@code true}, the value last set by
	 * {@link #setNomodule}; browsers that support ES modules skip a script with this attribute.
	 * After {@code setNomodule(false)} it returns {@code false}, but browsers still treat the
	 * attribute as on.
	 * <p>Default: {@code false}.
	 * @return {@code true} if {@link #setNomodule} last set it to {@code true}
	 * @since 10.0.0
	 */
	public boolean isNomodule() {
		Boolean nomodule = (Boolean) getDynamicProperty("nomodule");
		return nomodule != null && nomodule;
	}

	/**
	 * Sets whether browsers that support ES modules skip this script (the {@code nomodule}
	 * attribute).
	 * @param nomodule the value, or {@code null} to remove the attribute; {@code false} is
	 * rendered as {@code nomodule="false"}, which browsers still treat as on
	 * @see #isNomodule
	 * @since 10.0.0
	 */
	public void setNomodule(Boolean nomodule) throws WrongValueException {
		setDynamicProperty("nomodule", nomodule);
	}

	/**
	 * Returns the {@code referrerpolicy} attribute, the referrer policy used to fetch the script.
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
	 * Returns the {@code nonce} attribute, the cryptographic nonce a Content Security Policy uses
	 * to allow this script.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public String getNonce() {
		return (String) getDynamicProperty("nonce");
	}

	/**
	 * Sets the {@code nonce} attribute.
	 * @param nonce the value, or {@code null} to remove the attribute
	 * @see #getNonce
	 * @since 10.0.0
	 */
	public void setNonce(String nonce) throws WrongValueException {
		setDynamicProperty("nonce", nonce);
	}
}
