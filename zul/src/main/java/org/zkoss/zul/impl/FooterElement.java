/* FooterElement.java

	Purpose:
		
	Description:
		
	History:
		Tue Jul 27 09:18:22 TST 2010, Created by jimmy

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.zul.impl;

import org.zkoss.lang.Objects;

/**
 * A skeletal implementation of a footer cell, such as {@link org.zkoss.zul.Footer},
 * {@link org.zkoss.zul.Listfooter} and {@link org.zkoss.zul.Treefooter}, which shows
 * a label and an image at the bottom of a column.
 * @author jimmy
 * @since 5.0.4
 */
public abstract class FooterElement extends LabelImageElement {
	private int _span = 1;
	private String _align, _valign;

	/**
	 * Constructs a footer with no label.
	 */
	protected FooterElement() {
	}

	/** Constructs a footer with the given label.
	 * @param label the label; see {@link #setLabel}
	 */
	protected FooterElement(String label) {
		super(label);
	}

	/** Constructs a footer with the given label and image.
	 * @param label the label; see {@link #setLabel}
	 * @param image the URI of the image; see {@link #setImage}
	 */
	protected FooterElement(String label, String image) {
		super(label, image);
	}

	/** Returns the horizontal alignment of this footer.
	 * <p>Default: null, which takes the horizontal alignment of the column header
	 * above this footer ({@link HeaderElement#getAlign}); if that header has none
	 * either, none is set on the footer and CSS (the theme or the browser default)
	 * decides.
	 * @return the horizontal alignment, or null to take the header's
	 * @see #setAlign
	 */
	public String getAlign() {
		return _align;
	}

	/** Sets the horizontal alignment of this footer.
	 * @param align the horizontal alignment of the footer's content, a CSS
	 * {@code text-align} value such as {@code left}, {@code center} or {@code right};
	 * null for the default
	 * @see #getAlign
	 */
	public void setAlign(String align) {
		if (!Objects.equals(_align, align)) {
			_align = align;
			smartUpdate("align", _align);
		}
	}

	/** Returns the vertical alignment of this footer.
	 * <p>Default: null, which takes the vertical alignment of the column header
	 * above this footer ({@link HeaderElement#getValign}); if that header has none
	 * either, none is set on the footer and CSS (the theme or the browser default)
	 * decides.
	 * @return the vertical alignment, or null to take the header's
	 * @see #setValign
	 */
	public String getValign() {
		return _valign;
	}

	/** Sets the vertical alignment of this footer.
	 * @param valign the vertical alignment of the footer's content, a CSS
	 * {@code vertical-align} value such as {@code top}, {@code middle} or
	 * {@code bottom}; null for the default
	 * @see #getValign
	 */
	public void setValign(String valign) {
		if (!Objects.equals(_valign, valign)) {
			_valign = valign;
			smartUpdate("valign", _valign);
		}
	}

	/** Returns the number of columns this footer spans.
	 * <p>Default: 1.
	 * @return the number of columns
	 * @see #setSpan
	 */
	public int getSpan() {
		return _span;
	}

	/** Sets the number of columns this footer spans,
	 * as the {@code colspan} attribute of an HTML {@code td} does.
	 * @param span the number of columns
	 * @see #getSpan
	 */
	public void setSpan(int span) {
		if (_span != span) {
			_span = span;
			smartUpdate("span", _span);
		}
	}

	void setWidthByClient(String width) {
		setWidthDirectly(width);
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		render(renderer, "valign", _valign);
		render(renderer, "align", _align);
		if (_span > 1)
			renderer.render("span", _span);
	}
}
