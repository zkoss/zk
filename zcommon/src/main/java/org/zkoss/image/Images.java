/* Images.java

	Purpose:
		
	Description:
		
	History:
		Tue Jun 24 15:10:53     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.image;

import java.io.IOException;
import java.awt.image.RenderedImage;

import org.zkoss.image.encoder.ImageEncoders;
import org.zkoss.image.encoder.ImageEncoder;

/**
 * Utilities to handle images.
 *
 * @author tomyeh
 * @since 3.0.7
 */
public class Images {
	/**
	 * A base64 string to display a spacer image.
	 * @since 9.6.0
	 */
	public static final String BASE64SPACERIMAGE = "data:image/gif;base64,R0lGODlhAQABAIAAAP///////yH5BAUUAAEALAAAAAABAAEAAAICTAEAOw==";
	/** Encodes an AWT image into a ZK image (in PNG, JPEG or other format).
	 *
	 * @param name The name of the image. The extension of the name must
	 * be the format. Supported format: png and jpeg.
	 * For example, foo.png and foo.jpeg.
	 * @param image  The AWT image to be encoded.
     * @param quality  The quality to use for the image encoding.
	 * It is a number between 0 and 1. The higher the value,
	 * the better the output quality.
     * Not applicable to "png".
     * @param encodeAlpha  Whether to encode alpha transparency.
     * Not applicable to "png".
     * @return the encoded image
     * @exception IllegalArgumentException if name doesn't contain an
     * extension with supported format.
     * @exception IOException if failed to encode the image, or the encoded
     * data is not a recognizable image
	 */
	public static Image encode(String name, RenderedImage image,
	float quality, boolean encodeAlpha)
	throws IOException {
		ImageEncoder encoder = ImageEncoders.newInstance(getFormat(name));
		encoder.setQuality(quality);
		encoder.setEncodingAlpha(encodeAlpha);
		return new AImage(name, encoder.encode(image));
	}
	/** Encodes an AWT image into a ZK image.
	 *
	 * @param name The name of the image. The extension of the name must
	 * be the format. For example, foo.png and foo.jpeg.
	 * @param image  The AWT image to be encoded.
     * @return the encoded image
     * @exception IllegalArgumentException if name doesn't contain an
     * extension with supported format.
     * @exception IOException if failed to encode the image, or the encoded
     * data is not a recognizable image
	 */
	public static Image encode(String name, RenderedImage image)
	throws IOException {
		ImageEncoder encoder = ImageEncoders.newInstance(getFormat(name));
		return new AImage(name, encoder.encode(image));
	}
	private static String getFormat(String name) {
		final int j = name.lastIndexOf('.');
		if (j < 0)
			throw new IllegalArgumentException("Illegal name: "+name+"\nIt must contain the extension as the format, such as foo.png");
		return name.substring(j + 1);
	}
}
