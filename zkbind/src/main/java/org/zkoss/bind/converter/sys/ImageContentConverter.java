/* ImageContentConverter.java

	Purpose:
		
	Description:
		
	History:
		Jun 1, 2012, Created by Ian Tsai(Zanyking)

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under ZOL in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.bind.converter.sys;

import java.awt.image.RenderedImage;
import java.io.Serializable;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Converter;
import org.zkoss.image.Images;
import org.zkoss.zk.ui.UiException;

/**
 * Converts the bean value of an image to the content of an {@link org.zkoss.zul.Image}.
 * @author Ian Y.T Tsai(zanyking)
 *
 */
public class ImageContentConverter implements Serializable, Converter<Object, Object, org.zkoss.zul.Image> {

	/**
	 * Converts the value to image content.
	 * A {@link org.zkoss.image.Image} is returned as is, and a
	 * {@link RenderedImage} is encoded as a PNG image. Any other value, null included,
	 * is returned as is.
	 * @param beanProp the bean value
	 * @param imgComp the image component
	 * @param ctx the bind context
	 * @return the image content, or {@code beanProp} itself
	 * @throws UiException if the encoding fails
	 */
	public Object coerceToUi(Object beanProp, org.zkoss.zul.Image imgComp, BindContext ctx) {
		if (beanProp == null) {
			return null;

		} else if (beanProp instanceof org.zkoss.image.Image) {
			return beanProp;

		} else if (beanProp instanceof RenderedImage) {
			RenderedImage awtImg = (RenderedImage) beanProp;
			try {
				return Images.encode("a.png", awtImg);

			} catch (java.io.IOException ex) {
				throw UiException.Aide.wrap(ex);
			}
		}
		return beanProp;
	}

	/**
	 * Returns the value as is.
	 * @param compAttr the value of the component attribute
	 * @param imgComp the image component
	 * @param ctx the bind context
	 * @return {@code compAttr}
	 */
	public Object coerceToBean(Object compAttr, org.zkoss.zul.Image imgComp, BindContext ctx) {
		return compAttr;
	}

}
