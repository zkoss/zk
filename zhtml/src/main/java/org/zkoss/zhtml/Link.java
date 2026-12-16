/* Link.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:22:15     2005, Created by tomyeh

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
 * The {@code <link>} element: a relationship between the document and an external resource,
 * typically a style sheet.
 *
 * @author tomyeh
 */
public class Link extends AbstractTag {
	/** Constructs a {@code <link>} element. */
	public Link() {
		super("link");
	}
	/**
	 * Returns the {@code crossorigin} attribute, the CORS mode used to fetch the resource:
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
	 * @param crossorigin the value, or {@code null} to remove the attribute
	 * @see #getCrossorigin
	 * @since 8.0.3
	 */
	public void setCrossorigin(String crossorigin) throws WrongValueException {
		setDynamicProperty("crossorigin", crossorigin);
	}
	/**
	 * Returns the {@code href} attribute, the URL of the linked resource, such as a style sheet.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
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
	 * Returns the {@code hreflang} attribute, the language of the linked resource.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getHreflang() {
		return (String) getDynamicProperty("hreflang");
	}

	/**
	 * Sets the {@code hreflang} attribute.
	 * @param hreflang the value, or {@code null} to remove the attribute
	 * @see #getHreflang
	 * @since 8.0.3
	 */
	public void setHreflang(String hreflang) throws WrongValueException {
		setDynamicProperty("hreflang", hreflang);
	}
	/**
	 * Returns the {@code media} attribute, the media query the linked resource applies to.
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
	 * Returns the {@code rel} attribute, the relationship between the document and the linked
	 * resource, as link types separated by spaces.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getRel() {
		return (String) getDynamicProperty("rel");
	}

	/**
	 * Sets the {@code rel} attribute.
	 * @param rel the value, or {@code null} to remove the attribute
	 * @see #getRel
	 * @since 8.0.3
	 */
	public void setRel(String rel) throws WrongValueException {
		setDynamicProperty("rel", rel);
	}
	/**
	 * Returns the {@code sizes} attribute, the sizes of the icon, for {@code rel="icon"}.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getSizes() {
		return (String) getDynamicProperty("sizes");
	}

	/**
	 * Sets the {@code sizes} attribute.
	 * @param sizes the value, or {@code null} to remove the attribute
	 * @see #getSizes
	 * @since 8.0.3
	 */
	public void setSizes(String sizes) throws WrongValueException {
		setDynamicProperty("sizes", sizes);
	}
	/**
	 * Returns the {@code type} attribute, the MIME type of the linked resource, such as
	 * {@code "text/css"}.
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
	 * Returns the {@code imagesizes} attribute, the image sizes of the preloaded image, used with
	 * the {@code imagesrcset} attribute.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public String getImagesizes() {
		return (String) getDynamicProperty("imagesizes");
	}

	/**
	 * Sets the {@code imagesizes} attribute.
	 * @param imagesizes the value, or {@code null} to remove the attribute
	 * @see #getImagesizes
	 * @since 10.0.0
	 */
	public void setImagesizes(String imagesizes) throws WrongValueException {
		setDynamicProperty("imagesizes", imagesizes);
	}

	/**
	 * Returns the {@code imagesrcset} attribute, the candidate images to preload, in the same
	 * format as the {@code srcset} attribute of {@code <img>}.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public String getImagesrcset() {
		return (String) getDynamicProperty("imagesrcset");
	}

	/**
	 * Sets the {@code imagesrcset} attribute.
	 * @param imagesrcset the value, or {@code null} to remove the attribute
	 * @see #getImagesrcset
	 * @since 10.0.0
	 */
	public void setImagesrcset(String imagesrcset) throws WrongValueException {
		setDynamicProperty("imagesrcset", imagesrcset);
	}

	/**
	 * Returns the {@code integrity} attribute, the integrity metadata (such as a hash) the browser
	 * uses to verify the fetched resource.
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
}
