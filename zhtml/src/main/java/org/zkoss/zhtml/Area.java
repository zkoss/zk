/* Area.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 14:58:16     2005, Created by tomyeh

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
 * The {@code <area>} element: a clickable region of an image map; use it inside {@link Map}.
 *
 * @author tomyeh
 */
public class Area extends AbstractTag {
	/**
	 * Creates a component for the HTML {@code <area>} element.
	 */
	public Area() {
		super("area");
	}
	/**
	 * Returns the {@code alt} attribute, the alternative text of the area, shown when the image is
	 * not available.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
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
	 * Returns the {@code coords} attribute, the coordinates of the area, interpreted according to
	 * the {@code shape} attribute.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
	 * @since 8.0.3
	 */
	public String getCoords() {
		return (String) getDynamicProperty("coords");
	}

	/**
	 * Sets the {@code coords} attribute.
	 * @param coords the value, or {@code null} to remove the attribute
	 * @see #getCoords
	 * @since 8.0.3
	 */
	public void setCoords(String coords) throws WrongValueException {
		setDynamicProperty("coords", coords);
	}
	/**
	 * Returns the {@code download} attribute, the suggested file name when the linked resource is
	 * downloaded instead of opened; an empty value lets the browser choose the name.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
	 * @since 8.0.3
	 */
	public String getDownload() {
		return (String) getDynamicProperty("download");
	}

	/**
	 * Sets the {@code download} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param download the value, or {@code null} to remove the attribute
	 * @see #getDownload
	 * @since 8.0.3
	 */
	public void setDownload(String download) throws WrongValueException {
		setDynamicProperty("download", download);
	}
	/**
	 * Returns the {@code href} attribute, the URL the area links to.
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
	 * Returns the {@code media} attribute, the media query the linked resource is designed for, as
	 * a hint.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
	 * @since 8.0.3
	 */
	public String getMedia() {
		return (String) getDynamicProperty("media");
	}

	/**
	 * Sets the {@code media} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param media the value, or {@code null} to remove the attribute
	 * @see #getMedia
	 * @since 8.0.3
	 */
	public void setMedia(String media) throws WrongValueException {
		setDynamicProperty("media", media);
	}
	/**
	 * Returns the {@code rel} attribute, the relationship between the document and the linked
	 * resource, as link types separated by spaces.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
	 * @since 8.0.3
	 */
	public String getRel() {
		return (String) getDynamicProperty("rel");
	}

	/**
	 * Sets the {@code rel} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param rel the value, or {@code null} to remove the attribute
	 * @see #getRel
	 * @since 8.0.3
	 */
	public void setRel(String rel) throws WrongValueException {
		setDynamicProperty("rel", rel);
	}
	/**
	 * Returns the {@code shape} attribute, the shape of the area: {@code "rect"}, {@code "circle"},
	 * {@code "poly"} or {@code "default"}.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
	 * @since 8.0.3
	 */
	public String getShape() {
		return (String) getDynamicProperty("shape");
	}

	/**
	 * Sets the {@code shape} attribute.
	 * @param shape the value, or {@code null} to remove the attribute
	 * @see #getShape
	 * @since 8.0.3
	 */
	public void setShape(String shape) throws WrongValueException {
		setDynamicProperty("shape", shape);
	}
	/**
	 * Returns the {@code target} attribute, where to display the linked resource: {@code "_self"},
	 * {@code "_blank"}, {@code "_parent"}, {@code "_top"} or the name of a browsing context.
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

	/**
	 * Returns the {@code ping} attribute, the URLs to notify when the link is followed, separated
	 * by spaces.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
	 * @see #setPing
	 * @since 10.0.0
	 */
	public String getPing() {
		return (String) getDynamicProperty("ping");
	}

	/**
	 * Sets the {@code ping} attribute.
	 * <p>When the link is followed, the browser sends {@code POST} requests with the body
	 * {@code PING} to these URLs, typically for tracking.
	 * @param ping the value, or {@code null} to remove the attribute
	 * @see #getPing
	 * @since 10.0.0
	 */
	public void setPing(String ping) throws WrongValueException {
		setDynamicProperty("ping", ping);
	}

	/**
	 * Returns the {@code referrerpolicy} attribute, the referrer policy, which decides how much
	 * referrer information is sent when the link is followed.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
	 * @see #setReferrerpolicy
	 * @since 10.0.0
	 */
	public String getReferrerpolicy() {
		return (String) getDynamicProperty("referrerpolicy");
	}

	/**
	 * Sets the {@code referrerpolicy} attribute.
	 * <p>Accepted values:
	 * <ul>
	 * <li>{@code no-referrer}: The Referer header will not be sent.</li>
	 * <li>{@code no-referrer-when-downgrade}: The Referer header will not be sent to origins without TLS (HTTPS).</li>
	 * <li>{@code origin}: The sent referrer will be limited to the origin of the referring page: its scheme, host, and port.</li>
	 * <li>{@code origin-when-cross-origin}: The referrer sent to other origins will be limited to the scheme, the host, and the port. Navigations on the same origin will still include the path.</li>
	 * <li>{@code same-origin}: A referrer will be sent for same origin, but cross-origin requests will contain no referrer information.</li>
	 * <li>{@code strict-origin}: Only send the origin of the document as the referrer when the protocol security level stays the same (HTTPS→HTTPS), but don't send it to a less secure destination (HTTPS→HTTP).</li>
	 * <li>{@code strict-origin-when-cross-origin} (the browser default when the attribute is not set): Send a full URL when performing a same-origin request, only send the origin when the protocol security level stays the same (HTTPS→HTTPS), and send no header to a less secure destination (HTTPS→HTTP).</li>
	 * <li>{@code unsafe-url}: The referrer will include the origin and the path (but not the fragment, password, or username). This value is unsafe, because it leaks origins and paths from TLS-protected resources to insecure origins.</li>
	 * </ul>
	 * @param referrerpolicy the value, or {@code null} to remove the attribute
	 * @see #getReferrerpolicy
	 * @since 10.0.0
	 */
	public void setReferrerpolicy(String referrerpolicy) throws WrongValueException {
		setDynamicProperty("referrerpolicy", referrerpolicy);
	}
}
