/* HeaderElement.java

	Purpose:
		
	Description:
		
	History:
		Wed Jan 11 11:55:13     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.impl;

import org.zkoss.lang.Objects;
import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.HtmlBasedComponent;
import org.zkoss.zk.ui.ext.Blockable;

/**
 * A skeletal implementation of a header that shows a label and an image: a column
 * header ({@link org.zkoss.zul.Column}, {@link org.zkoss.zul.Listheader} or
 * {@link org.zkoss.zul.Treecol}), whose parent is a {@link HeadersElement}, or an
 * {@link org.zkoss.zul.Auxheader}, whose parent is an {@link org.zkoss.zul.Auxhead}.
 *
 * @author tomyeh
 */
public abstract class HeaderElement extends LabelImageElement {
	private String _align, _valign;

	/**
	 * Constructs a header with no label.
	 */
	protected HeaderElement() {
	}

	/** Constructs a header with the given label.
	 * @param label the label; see {@link #setLabel}
	 * @since 5.0.0
	 */
	protected HeaderElement(String label) {
		super(label);
	}

	/** Constructs a header with the given label and image.
	 * @param label the label; see {@link #setLabel}
	 * @param image the URI of the image; see {@link #setImage}
	 * @since 5.0.0
	 */
	protected HeaderElement(String label, String image) {
		super(label, image);
	}

	/** Returns the horizontal alignment of this header. The cells under a
	 * {@link org.zkoss.zul.Column}, {@link org.zkoss.zul.Listheader} or
	 * {@link org.zkoss.zul.Treecol} take it too when they are rendered;
	 * an {@link org.zkoss.zul.Auxheader} applies it only to itself.
	 * <p>Default: null; no alignment is set and CSS (the theme or the browser default)
	 * decides.
	 * @return the horizontal alignment, or null if none is set
	 * @see #setAlign
	 */
	public String getAlign() {
		return _align;
	}

	/** Sets the horizontal alignment of this header and, as {@link #getAlign}
	 * describes, of the cells under it.
	 * @param align a value of the CSS {@code text-align} property, such as
	 * {@code left}, {@code center} or {@code right}; null for the default
	 * @see #getAlign
	 */
	public void setAlign(String align) {
		if (!Objects.equals(_align, align)) {
			_align = align;
			smartUpdate("align", _align);
		}
	}

	/** Returns the vertical alignment of this header. The cells under a
	 * {@link org.zkoss.zul.Column} or {@link org.zkoss.zul.Listheader} take it too
	 * when they are rendered; a {@link org.zkoss.zul.Treecol} or an
	 * {@link org.zkoss.zul.Auxheader} applies it only to itself.
	 * <p>Default: null; no alignment is set and CSS (the theme or the browser default)
	 * decides.
	 * @return the vertical alignment, or null if none is set
	 * @see #setValign
	 */
	public String getValign() {
		return _valign;
	}

	/** Sets the vertical alignment of this header and, as {@link #getValign}
	 * describes, of the cells under it.
	 * @param valign a value of the CSS {@code vertical-align} property, such as
	 * {@code top}, {@code middle} or {@code bottom}; null for the default
	 * @see #getValign
	 */
	public void setValign(String valign) {
		if (!Objects.equals(_valign, valign)) {
			_valign = valign;
			smartUpdate("valign", _valign);
		}
	}

	void setWidthByClient(String width) {
		// reset hflex min first; for Bug ZK-2772 Misaligned Grid columns
		setHflexByClient("false");
		setWidthDirectly(width);
	}

	//feature#3177275: Listheader should override hflex when sized by end user
	void setHflexByClient(String hflex) {
		setHflexDirectly(hflex);
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		render(renderer, "valign", _valign);
		render(renderer, "align", _align);
	}

	/** Returns whether CSS flex is enabled, as the parent component says;
	 * without a parent, as {@link HtmlBasedComponent#evalCSSFlex} does.
	 */
	@Override
	public boolean evalCSSFlex() {
		Component parent = this.getParent(); //head
		if (parent != null)
			return ((HtmlBasedComponent) parent).evalCSSFlex();
		return super.evalCSSFlex();
	}

	@Override
	public Object getExtraCtrl() {
		return new ExtraCtrl();
	}

	/**
	 * A utility class to implement {@link #getExtraCtrl}.
	 * It is used only by component developers.
	 */
	protected class ExtraCtrl extends LabelImageElement.ExtraCtrl implements Blockable {
		public boolean shallBlock(AuRequest request) {
			return false; // ZK-5765: Allow visibility changes to pass through
		}
	}
}
